package com.linkside.app.data.model

val SWING_FRAME_LABELS = listOf(
    "Address",
    "Takeaway",
    "Backswing",
    "Top",
    "Transition",
    "Impact",
    "Follow-through",
    "Finish",
)

data class SwingFrame(
    val base64: String,
    val label: String,
    val poseData: Map<String, Map<String, Double>>? = null,
)

data class SwingAnalyzeRequest(
    val frames: List<SwingFrame>,
)

data class SwingPriorityFix(
    val issue: String = "",
    val whyItMatters: String = "",
    val drill: String = "",
)

data class SwingAnalysisResult(
    val summary: String = "",
    val strengths: List<String> = emptyList(),
    val priorityFixes: List<SwingPriorityFix> = emptyList(),
    val confidence: String = "low",
    val cameraNotes: String? = null,
)

data class SwingAnalyzeResponse(
    val ok: Boolean = true,
    val analysis: SwingAnalysisResult? = null,
    val error: String? = null,
)

data class SavedSwingAnalysis(
    val id: String,
    val date: Long,
    val result: SwingAnalysisResult,
    val thumbnailBase64: String? = null,
)

fun swingConfidenceLabel(confidence: String): String = when (confidence.lowercase()) {
    "high" -> "High Confidence"
    "medium" -> "Medium Confidence"
    else -> "Low Confidence"
}

/**
 * Convert ML Kit (top-left pixel) coordinates to iOS Vision-style
 * normalized 0–1 with origin at the bottom-left.
 */
fun normalizePosePoint(
    x: Float,
    y: Float,
    width: Int,
    height: Int,
    confidence: Float,
): Map<String, Double>? {
    if (confidence <= 0.3f || width <= 0 || height <= 0) return null
    return mapOf(
        "x" to (x / width).toDouble(),
        "y" to (1.0 - y / height).toDouble(),
        "confidence" to confidence.toDouble(),
    )
}

fun synthesizeNeck(
    leftShoulder: Map<String, Double>?,
    rightShoulder: Map<String, Double>?,
): Map<String, Double>? {
    if (leftShoulder == null || rightShoulder == null) return null
    val lx = leftShoulder["x"] ?: return null
    val ly = leftShoulder["y"] ?: return null
    val rx = rightShoulder["x"] ?: return null
    val ry = rightShoulder["y"] ?: return null
    val lc = leftShoulder["confidence"] ?: 0.0
    val rc = rightShoulder["confidence"] ?: 0.0
    return mapOf(
        "x" to (lx + rx) / 2.0,
        "y" to (ly + ry) / 2.0,
        "confidence" to minOf(lc, rc),
    )
}

fun canSubmitDeliveryHandoff(
    conditionConfirmed: Boolean,
    signerName: String,
    strokeCount: Int,
    submitting: Boolean,
): Boolean = conditionConfirmed &&
    signerName.trim().isNotEmpty() &&
    strokeCount > 0 &&
    !submitting
