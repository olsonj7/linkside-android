package com.linkside.app.ui.swing

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.SavedSwingAnalysis
import com.linkside.app.data.model.SwingAnalysisResult
import com.linkside.app.data.model.swingConfidenceLabel
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.theme.LinksideColors
import java.text.DateFormat
import java.util.Date

@Composable
fun SwingAnalysisResultView(
    result: SwingAnalysisResult,
    modifier: Modifier = Modifier,
) {
    val confidenceColor = when (result.confidence.lowercase()) {
        "high" -> LinksideColors.Success
        "medium" -> LinksideColors.AccentLabel
        else -> LinksideColors.Danger
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
            Text(
                swingConfidenceLabel(result.confidence),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = confidenceColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(confidenceColor.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            if (!result.cameraNotes.isNullOrBlank()) {
                Text(
                    result.cameraNotes,
                    style = MaterialTheme.typography.bodySmall,
                    color = LinksideColors.TextSecondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Text(result.summary, style = MaterialTheme.typography.bodyMedium, color = LinksideColors.TextPrimary)
        HorizontalDivider(color = LinksideColors.Muted)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = LinksideColors.Success)
                Text("Strengths", fontWeight = FontWeight.SemiBold, color = LinksideColors.Success)
            }
            result.strengths.forEach { strength ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LinksideColors.Success)
                    Text(strength, style = MaterialTheme.typography.bodyMedium, color = LinksideColors.TextPrimary)
                }
            }
        }
        HorizontalDivider(color = LinksideColors.Muted)
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Priority Fixes", fontWeight = FontWeight.SemiBold, color = LinksideColors.Danger)
            result.priorityFixes.forEachIndexed { index, fix ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(LinksideColors.Danger),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = LinksideColors.OnGold,
                            )
                        }
                        Text(fix.issue, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                    }
                    Text(fix.whyItMatters, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(LinksideColors.Accent.copy(alpha = 0.08f))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.DirectionsWalk, contentDescription = null, tint = LinksideColors.AccentLabel, modifier = Modifier.size(16.dp))
                        Text("Drill: ${fix.drill}", style = MaterialTheme.typography.bodySmall, color = LinksideColors.AccentLabel)
                    }
                }
            }
        }
    }
}

@Composable
fun SavedSwingDetailScreen(
    saved: SavedSwingAnalysis,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val date = remember(saved.date) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(saved.date))
    }
    val thumb: Bitmap? = remember(saved.thumbnailBase64) { decodeThumb(saved.thumbnailBase64) }
    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Saved Swing", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (thumb != null) {
                Image(
                    bitmap = thumb.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
            Text(date, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
            SwingAnalysisResultView(result = saved.result)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onDelete)
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = LinksideColors.Danger)
                Text(
                    "Delete Saved Swing",
                    fontWeight = FontWeight.SemiBold,
                    color = LinksideColors.Danger,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}
