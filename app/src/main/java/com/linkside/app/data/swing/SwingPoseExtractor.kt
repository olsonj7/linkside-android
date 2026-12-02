package com.linkside.app.data.swing

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Base64
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import com.linkside.app.data.model.SWING_FRAME_LABELS
import com.linkside.app.data.model.SwingFrame
import com.linkside.app.data.model.normalizePosePoint
import com.linkside.app.data.model.synthesizeNeck
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

class SwingTooShortException : Exception("Video is too short. Please record a full swing.")

class SwingPoseExtractor(
    private val context: Context,
) {
    suspend fun extract(
        videoUri: Uri,
        onProgress: (progress: Double, thumbnails: List<Bitmap>) -> Unit,
    ): Pair<List<SwingFrame>, List<Bitmap>> = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        val detector = poseDetector()
        try {
            retriever.setDataSource(context, videoUri)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?: 0L
            if (durationMs <= 0L) throw SwingTooShortException()

            val labels = SWING_FRAME_LABELS
            val frames = mutableListOf<SwingFrame>()
            val thumbs = mutableListOf<Bitmap>()
            for (i in labels.indices) {
                val fraction = i.toDouble() / (labels.size - 1).coerceAtLeast(1)
                val timeMs = (fraction * durationMs).coerceAtMost((durationMs - 10).toDouble())
                val raw = retriever.getFrameAtTime(
                    (timeMs * 1000).toLong(),
                    MediaMetadataRetriever.OPTION_CLOSEST,
                ) ?: continue
                val bitmap = scaleToMax(raw, 768)
                if (raw !== bitmap) raw.recycle()
                thumbs.add(bitmap)
                val pose = detectPose(detector, bitmap)
                frames.add(
                    SwingFrame(
                        base64 = jpegBase64(bitmap, quality = 78),
                        label = labels[i],
                        poseData = pose,
                    ),
                )
                val progress = (i + 1).toDouble() / labels.size
                val snapshot = thumbs.toList()
                withContext(Dispatchers.Main) { onProgress(progress, snapshot) }
            }
            if (frames.size < 3) throw SwingTooShortException()
            frames to thumbs
        } finally {
            retriever.release()
            detector.close()
        }
    }

    private fun poseDetector(): PoseDetector {
        val options = PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.SINGLE_IMAGE_MODE)
            .build()
        return PoseDetection.getClient(options)
    }

    private suspend fun detectPose(detector: PoseDetector, bitmap: Bitmap): Map<String, Map<String, Double>>? {
        return try {
            val pose = detector.process(InputImage.fromBitmap(bitmap, 0)).await()
            val w = bitmap.width
            val h = bitmap.height
            fun landmark(type: Int, key: String): Pair<String, Map<String, Double>>? {
                val point = pose.getPoseLandmark(type) ?: return null
                val mapped = normalizePosePoint(
                    x = point.position.x,
                    y = point.position.y,
                    width = w,
                    height = h,
                    confidence = point.inFrameLikelihood,
                ) ?: return null
                return key to mapped
            }
            val joints = listOfNotNull(
                landmark(PoseLandmark.LEFT_SHOULDER, "left_shoulder"),
                landmark(PoseLandmark.RIGHT_SHOULDER, "right_shoulder"),
                landmark(PoseLandmark.LEFT_ELBOW, "left_elbow"),
                landmark(PoseLandmark.RIGHT_ELBOW, "right_elbow"),
                landmark(PoseLandmark.LEFT_WRIST, "left_wrist"),
                landmark(PoseLandmark.RIGHT_WRIST, "right_wrist"),
                landmark(PoseLandmark.LEFT_HIP, "left_hip"),
                landmark(PoseLandmark.RIGHT_HIP, "right_hip"),
                landmark(PoseLandmark.LEFT_KNEE, "left_knee"),
                landmark(PoseLandmark.RIGHT_KNEE, "right_knee"),
                landmark(PoseLandmark.LEFT_ANKLE, "left_ankle"),
                landmark(PoseLandmark.RIGHT_ANKLE, "right_ankle"),
            ).toMap().toMutableMap()
            synthesizeNeck(joints["left_shoulder"], joints["right_shoulder"])?.let { joints["neck"] = it }
            joints.takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        fun scaleToMax(bitmap: Bitmap, max: Int): Bitmap {
            val largest = max(bitmap.width, bitmap.height)
            if (largest <= max) return bitmap
            val scale = max.toFloat() / largest
            return Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).roundToInt().coerceAtLeast(1),
                (bitmap.height * scale).roundToInt().coerceAtLeast(1),
                true,
            )
        }

        fun jpegBase64(bitmap: Bitmap, quality: Int): String {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }
    }
}
