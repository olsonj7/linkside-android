package com.linkside.app.ui.teetimes

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.ScorecardHole
import com.linkside.app.data.model.ScorecardPlayerDraft
import com.linkside.app.data.model.TeeTimeScorecard
import com.linkside.app.data.model.User
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.components.SecondaryButton
import com.linkside.app.ui.components.Tier
import com.linkside.app.ui.components.TierUpsellSheet
import com.linkside.app.ui.components.hasTier
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScorecardViewerScreen(
    courseName: String,
    scorecards: List<TeeTimeScorecard>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onShareRound: (() -> Unit)? = null,
    onPlayerOfTheDay: (() -> Unit)? = null,
    onEnterScores: (() -> Unit)? = null,
    onScanImage: ((ByteArray, String) -> Unit)? = null,
    onDeleteScorecard: ((TeeTimeScorecard) -> Unit)? = null,
    onSaveScanDrafts: ((List<ScorecardPlayerDraft>) -> Unit)? = null,
    onDismissScanDrafts: () -> Unit = {},
    scanDrafts: List<ScorecardPlayerDraft> = emptyList(),
    currentUserId: String? = null,
    user: User? = null,
    isScanning: Boolean = false,
    isSaving: Boolean = false,
) {
    val context = LocalContext.current
    var showUpsell by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null || onScanImage == null) return@rememberLauncherForActivityResult
        context.contentResolver.openInputStream(uri)?.use { stream ->
            onScanImage(stream.readBytes(), context.contentResolver.getType(uri) ?: "image/jpeg")
        }
    }
    val onScanScorecard: (() -> Unit)? = onScanImage?.let {
        {
            if (user.hasTier(Tier.Silver)) picker.launch("image/*") else showUpsell = true
        }
    }
    if (showUpsell) TierUpsellSheet(Tier.Silver) { showUpsell = false }
    val playable = remember(scorecards) {
        scorecards.filter { it.playerName != "_specs_" }
            .filter { card ->
                (card.total ?: 0) > 0 || card.holes.orEmpty().any { (it.score ?: 0) > 0 }
            }
    }
    var expandedId by remember { mutableStateOf<String?>(playable.firstOrNull()?.id) }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(title = "Scorecards", onBack = onBack)
        },
    ) { padding ->
        if (playable.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("No scorecards yet", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                Text(
                    "When the host or teammates enter scores, they’ll show up here.",
                    color = LinksideColors.TextSecondary,
                    modifier = Modifier.padding(top = 8.dp),
                )
                if (onEnterScores != null) {
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton(title = "Enter Scores", onClick = onEnterScores)
                }
                if (onScanScorecard != null) {
                    Spacer(Modifier.height(10.dp))
                    SecondaryButton(
                        title = if (isScanning) "Scanning…" else "Scan Scorecard",
                        onClick = onScanScorecard,
                        enabled = !isScanning,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        courseName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = LinksideColors.TextPrimary,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (onEnterScores != null) {
                            PrimaryButton(title = "Enter Scores", onClick = onEnterScores)
                        }
                        if (onScanScorecard != null) {
                            SecondaryButton(
                                title = if (isScanning) "Scanning…" else "Scan Scorecard",
                                onClick = onScanScorecard,
                                enabled = !isScanning,
                            )
                        }
                        if (onShareRound != null) {
                            PrimaryButton(title = "Share Round", onClick = onShareRound)
                        }
                        if (onPlayerOfTheDay != null) {
                            SecondaryButton(title = "Player of the Day", onClick = onPlayerOfTheDay)
                        }
                    }
                }
                items(playable, key = { it.id }) { card ->
                    val expanded = expandedId == card.id
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LinksideColors.Card)
                            .clickable { expandedId = if (expanded) null else card.id }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                card.playerName ?: "Player",
                                fontWeight = FontWeight.SemiBold,
                                color = LinksideColors.TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                "Total ${cardTotal(card)}",
                                fontWeight = FontWeight.Bold,
                                color = LinksideColors.AccentLabel,
                            )
                        }
                        if (onDeleteScorecard != null && (currentUserId == null || card.uploadedBy == currentUserId)) {
                            Text(
                                "Delete",
                                color = LinksideColors.Danger,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.clickable { onDeleteScorecard(card) },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ScoreChip("F9", card.front9 ?: front9(card))
                            ScoreChip("B9", card.back9 ?: back9(card))
                            ScoreChip("Tot", cardTotal(card))
                        }
                        if (expanded) {
                            HoleGrid(holes = card.holes.orEmpty().sortedBy { it.hole })
                        } else {
                            Text(
                                "Tap to expand hole-by-hole",
                                style = MaterialTheme.typography.labelSmall,
                                color = LinksideColors.TextTertiary,
                            )
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (scanDrafts.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = onDismissScanDrafts,
            title = { Text("Review scanned scores") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    scanDrafts.forEach { draft ->
                        Text(
                            "${draft.playerName.ifBlank { "Player" }} — ${draft.total ?: "?"} (${draft.illegibleHoles.size} unclear holes)",
                            color = LinksideColors.TextPrimary,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onSaveScanDrafts?.invoke(scanDrafts) },
                    enabled = !isSaving && onSaveScanDrafts != null,
                ) { Text(if (isSaving) "Saving…" else "Save", color = LinksideColors.AccentLabel) }
            },
            dismissButton = {
                TextButton(onClick = onDismissScanDrafts) { Text("Cancel", color = LinksideColors.TextSecondary) }
            },
        )
    }
}

@Composable
private fun ScoreChip(label: String, value: Int) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(LinksideColors.Muted.copy(alpha = 0.35f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
        Text("$value", fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary)
    }
}

@Composable
private fun HoleGrid(holes: List<ScorecardHole>) {
    if (holes.isEmpty()) {
        Text("No hole details", color = LinksideColors.TextSecondary)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        holes.chunked(9).forEach { nine ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                nine.forEach { hole ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${hole.hole}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LinksideColors.TextTertiary,
                        )
                        Text(
                            "${hole.score ?: "-"}",
                            fontWeight = FontWeight.SemiBold,
                            color = scoreColor(hole),
                        )
                        hole.par?.let {
                            Text("p$it", style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextTertiary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun scoreColor(hole: ScorecardHole): androidx.compose.ui.graphics.Color {
    val score = hole.score ?: return LinksideColors.TextPrimary
    val par = hole.par ?: return LinksideColors.TextPrimary
    return when {
        score < par -> LinksideColors.AccentLabel
        score > par -> LinksideColors.Danger
        else -> LinksideColors.TextPrimary
    }
}

private fun cardTotal(card: TeeTimeScorecard): Int {
    val holeSum = card.holes?.mapNotNull { it.score }?.sum() ?: 0
    return card.total ?: holeSum
}

private fun front9(card: TeeTimeScorecard): Int =
    card.holes.orEmpty().filter { it.hole <= 9 }.mapNotNull { it.score }.sum()

private fun back9(card: TeeTimeScorecard): Int =
    card.holes.orEmpty().filter { it.hole > 9 }.mapNotNull { it.score }.sum()
