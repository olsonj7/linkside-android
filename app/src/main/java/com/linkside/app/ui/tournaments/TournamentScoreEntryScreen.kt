package com.linkside.app.ui.tournaments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.ScorecardHole
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentParticipant
import com.linkside.app.data.model.TournamentScoreEntryRow
import com.linkside.app.data.model.TournamentScorecard
import com.linkside.app.data.model.findTournamentScorecard
import com.linkside.app.data.model.tournamentScoreEntryRows
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentScoreEntryScreen(
    tournament: Tournament,
    participants: List<TournamentParticipant>,
    scorecards: List<TournamentScorecard>,
    isLoading: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSave: (participantId: String, holes: List<ScorecardHole>, onDone: () -> Unit) -> Unit,
) {
    var editing by remember { mutableStateOf<TournamentScoreEntryRow?>(null) }
    LaunchedEffect(tournament.id) { onRefresh() }

    val editRow = editing
    if (editRow != null) {
        TournamentScorecardEditor(
            label = editRow.label,
            card = findTournamentScorecard(tournament.format, editRow.participant, scorecards),
            isSaving = isSaving,
            errorMessage = errorMessage,
            onBack = { editing = null },
            onSave = { holes ->
                onSave(editRow.participant.id, holes) { editing = null }
            },
        )
        return
    }

    val rows = remember(tournament.format, participants) {
        tournamentScoreEntryRows(tournament.format, participants)
    }

    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Enter Scores", onBack = onBack) },
    ) { padding ->
        when {
            isLoading && scorecards.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator(color = LinksideColors.AccentLabel)
                    Text(
                        "Loading scores…",
                        color = LinksideColors.TextSecondary,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
            !errorMessage.isNullOrBlank() && scorecards.isEmpty() && rows.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(errorMessage, color = LinksideColors.TextSecondary, textAlign = TextAlign.Center)
                    TextButton(onClick = onRefresh) { Text("Try again", color = LinksideColors.AccentLabel) }
                }
            }
            rows.isEmpty() -> {
                Text(
                    "No registered or checked-in golfers yet.",
                    color = LinksideColors.TextSecondary,
                    modifier = Modifier
                        .padding(padding)
                        .padding(24.dp),
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when (tournament.format) {
                        "scramble" -> item {
                            Text(
                                "Enter one scorecard per team. Golfers without a team are listed individually.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LinksideColors.TextSecondary,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                        }
                        "best_ball" -> item {
                            Text(
                                "Enter each golfer’s scores. The leaderboard calculates each team’s best ball.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LinksideColors.TextSecondary,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                        }
                    }
                    if (!errorMessage.isNullOrBlank()) {
                        item {
                            Text(errorMessage, color = LinksideColors.Danger, modifier = Modifier.padding(bottom = 4.dp))
                        }
                    }
                    items(rows, key = { it.participant.id }) { row ->
                        val card = findTournamentScorecard(tournament.format, row.participant, scorecards)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(LinksideColors.Card)
                                .clickable { editing = row }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(row.label, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                                Text(
                                    card?.let { "${it.total} · ${it.holes.size} holes" } ?: "No score",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LinksideColors.TextSecondary,
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = LinksideColors.TextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TournamentScorecardEditor(
    label: String,
    card: TournamentScorecard?,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSave: (List<ScorecardHole>) -> Unit,
) {
    var scores by remember(card) {
        val values = MutableList(18) { "" }
        card?.holes.orEmpty().forEach { hole ->
            if (hole.hole in 1..18 && hole.score != null) {
                values[hole.hole - 1] = hole.score.toString()
            }
        }
        mutableStateOf(values.toList())
    }
    var localError by remember { mutableStateOf<String?>(null) }
    val displayError = localError ?: errorMessage

    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = label, onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                "Enter scores for the holes played. Leave unplayed holes blank.",
                style = MaterialTheme.typography.bodySmall,
                color = LinksideColors.TextSecondary,
            )
            scores.forEachIndexed { index, value ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LinksideColors.Card)
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Hole ${index + 1}", color = LinksideColors.TextPrimary)
                    OutlinedTextField(
                        value = value,
                        onValueChange = { next ->
                            if (next.isEmpty() || next.all { it.isDigit() }) {
                                scores = scores.toMutableList().also { it[index] = next.take(2) }
                                localError = null
                            }
                        },
                        placeholder = { Text("—") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(88.dp),
                    )
                }
            }
            if (!displayError.isNullOrBlank()) {
                Text(displayError, color = LinksideColors.Danger)
            }
            PrimaryButton(
                title = if (isSaving) "Saving…" else "Save Scores",
                enabled = !isSaving,
                onClick = {
                    val holes = mutableListOf<ScorecardHole>()
                    for ((index, text) in scores.withIndex()) {
                        val trimmed = text.trim()
                        if (trimmed.isEmpty()) continue
                        val score = trimmed.toIntOrNull()
                        if (score == null || score !in 1..99) {
                            localError = "Enter a score from 1 to 99 for hole ${index + 1}."
                            return@PrimaryButton
                        }
                        holes += ScorecardHole(hole = index + 1, score = score)
                    }
                    if (holes.isEmpty()) {
                        localError = "Enter at least one hole score."
                        return@PrimaryButton
                    }
                    localError = null
                    onSave(holes)
                },
            )
        }
    }
}
