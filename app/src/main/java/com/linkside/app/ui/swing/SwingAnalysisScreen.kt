package com.linkside.app.ui.swing

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.SportsGolf
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.linkside.app.data.model.SavedSwingAnalysis
import com.linkside.app.data.model.User
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.components.Tier
import com.linkside.app.ui.components.hasTier
import com.linkside.app.ui.theme.LinksideColors
import com.linkside.app.viewmodel.SwingAnalysisState
import com.linkside.app.viewmodel.SwingAnalysisViewModel
import java.io.File
import java.text.DateFormat
import java.util.Date

@Composable
fun SwingAnalysisScreen(
    user: User,
    viewModel: SwingAnalysisViewModel,
    onBack: () -> Unit,
    onOpenSaved: (SavedSwingAnalysis) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isSilver = user.hasTier(Tier.Silver)
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }

    val captureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CaptureVideo(),
    ) { saved ->
        val uri = pendingCaptureUri
        pendingCaptureUri = null
        if (saved && uri != null) viewModel.analyze(uri)
    }

    val libraryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) viewModel.analyze(uri)
    }

    fun launchCamera() {
        val file = File(File(context.cacheDir, "videos").apply { mkdirs() }, "swing-${System.currentTimeMillis()}.mp4")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pendingCaptureUri = uri
        captureLauncher.launch(uri)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { granted ->
        if (granted[Manifest.permission.CAMERA] == true) launchCamera()
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "AI Swing Check", onBack = onBack) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (val analysis = state.analysisState) {
                SwingAnalysisState.Idle -> IdleSwingView(
                    isSilver = isSilver,
                    saved = state.savedAnalyses,
                    onRecord = {
                        val cam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                            PackageManager.PERMISSION_GRANTED
                        if (cam) launchCamera() else {
                            permissionLauncher.launch(
                                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO),
                            )
                        }
                    },
                    onLibrary = { libraryLauncher.launch("video/*") },
                    onOpenSaved = onOpenSaved,
                )
                is SwingAnalysisState.Extracting -> ProgressSwingView(
                    title = "Extracting frames…",
                    progress = analysis.progress,
                    thumbnails = state.thumbnails,
                    subtitle = null,
                )
                SwingAnalysisState.Analyzing -> ProgressSwingView(
                    title = "Analyzing your swing…",
                    progress = null,
                    thumbnails = state.thumbnails,
                    subtitle = "Claude is reviewing frame positions\nand pose measurements.",
                )
                is SwingAnalysisState.Done -> ResultsSwingView(
                    result = analysis.result,
                    thumbnails = state.thumbnails,
                    didSave = state.didSaveCurrent,
                    onSave = { viewModel.saveCurrent() },
                    onAnother = { viewModel.reset() },
                )
                is SwingAnalysisState.Error -> ErrorSwingView(
                    message = analysis.message,
                    onRetry = { viewModel.reset() },
                )
            }
        }
    }
}

@Composable
private fun IdleSwingView(
    isSilver: Boolean,
    saved: List<SavedSwingAnalysis>,
    onRecord: () -> Unit,
    onLibrary: () -> Unit,
    onOpenSaved: (SavedSwingAnalysis) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(32.dp))
        Icon(Icons.Default.SportsGolf, contentDescription = null, tint = LinksideColors.AccentLabel, modifier = Modifier.size(52.dp))
        Text(
            "AI Swing Check",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = LinksideColors.TextPrimary,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            "Record or upload a 3–10 second swing video. We'll extract 8 key frames and give you personalized coaching feedback.",
            style = MaterialTheme.typography.bodyMedium,
            color = LinksideColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(Modifier.height(24.dp))
        if (!isSilver) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(LinksideColors.Card)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Linkside Plus Feature", fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary)
                Text(
                    "AI Swing Check is available on the Linkside Plus tier.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LinksideColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        } else {
            SourceButton(
                icon = Icons.Default.Videocam,
                title = "Record Swing",
                subtitle = "Use camera — down-the-line or face-on works best",
                onClick = onRecord,
            )
            Spacer(Modifier.height(14.dp))
            SourceButton(
                icon = Icons.Default.PhotoLibrary,
                title = "Choose from Library",
                subtitle = "Pick an existing swing video",
                onClick = onLibrary,
            )
            Spacer(Modifier.height(20.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(LinksideColors.Accent.copy(alpha = 0.08f))
                    .padding(16.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = LinksideColors.AccentLabel)
                    Text("Tips for best results", fontWeight = FontWeight.SemiBold, color = LinksideColors.AccentLabel)
                }
                Spacer(Modifier.height(8.dp))
                TipRow("Film from down-the-line or face-on — avoid behind")
                TipRow("Keep the full body in frame from feet to hands")
                TipRow("3–8 seconds captures the full swing")
                TipRow("Good lighting makes pose detection more accurate")
            }
            if (saved.isNotEmpty()) {
                Text(
                    "SAVED SWINGS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = LinksideColors.AccentLabel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 10.dp),
                )
                saved.forEach { entry ->
                    SavedSwingRow(entry, onClick = { onOpenSaved(entry) })
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun SourceButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(LinksideColors.Card)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(LinksideColors.Accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = LinksideColors.AccentLabel)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = LinksideColors.Muted)
    }
}

@Composable
private fun TipRow(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("•", color = LinksideColors.AccentLabel, style = MaterialTheme.typography.bodySmall)
        Text(text, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
    }
}

@Composable
private fun SavedSwingRow(saved: SavedSwingAnalysis, onClick: () -> Unit) {
    val date = remember(saved.date) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(saved.date))
    }
    val thumb = remember(saved.thumbnailBase64) { decodeThumb(saved.thumbnailBase64) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (thumb != null) {
            Image(
                bitmap = thumb.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LinksideColors.Accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.SportsGolf, contentDescription = null, tint = LinksideColors.AccentLabel)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(date, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
            Text(
                saved.result.summary,
                style = MaterialTheme.typography.bodySmall,
                color = LinksideColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = LinksideColors.Muted)
    }
}

@Composable
private fun ProgressSwingView(
    title: String,
    progress: Double?,
    thumbnails: List<Bitmap>,
    subtitle: String?,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (progress == null) {
            CircularProgressIndicator(color = LinksideColors.Accent)
        }
        Text(title, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary, modifier = Modifier.padding(top = 20.dp))
        if (progress != null) {
            LinearProgressIndicator(
                progress = { progress.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp, vertical = 16.dp),
                color = LinksideColors.Accent,
            )
        }
        if (subtitle != null) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = LinksideColors.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        ThumbnailStrip(thumbnails, size = if (progress == null) 60 else 72)
    }
}

@Composable
private fun ResultsSwingView(
    result: com.linkside.app.data.model.SwingAnalysisResult,
    thumbnails: List<Bitmap>,
    didSave: Boolean,
    onSave: () -> Unit,
    onAnother: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp),
    ) {
        ThumbnailStrip(thumbnails, size = 70)
        Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            SwingAnalysisResultView(result)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background((if (didSave) LinksideColors.Success else LinksideColors.Accent).copy(alpha = 0.10f))
                    .clickable(enabled = !didSave, onClick = onSave)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (didSave) LinksideColors.Success else LinksideColors.AccentLabel,
                )
                Text(
                    if (didSave) "Saved to My Swings" else "Save Result",
                    fontWeight = FontWeight.SemiBold,
                    color = if (didSave) LinksideColors.Success else LinksideColors.AccentLabel,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            PrimaryButton(title = "Analyze Another Swing", onClick = onAnother)
        }
    }
}

@Composable
private fun ErrorSwingView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Default.Warning, contentDescription = null, tint = LinksideColors.Danger, modifier = Modifier.size(44.dp))
        Text("Analysis Failed", fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary, modifier = Modifier.padding(top = 16.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = LinksideColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
        )
        PrimaryButton(title = "Try Again", onClick = onRetry)
    }
}

@Composable
private fun ThumbnailStrip(thumbnails: List<Bitmap>, size: Int) {
    if (thumbnails.isEmpty()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        thumbnails.forEach { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .size(size.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

internal fun decodeThumb(base64: String?): Bitmap? {
    if (base64.isNullOrBlank()) return null
    return runCatching {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()
}
