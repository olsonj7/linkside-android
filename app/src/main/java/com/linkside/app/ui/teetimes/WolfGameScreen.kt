package com.linkside.app.ui.teetimes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.linkside.app.data.model.WolfGame
import com.linkside.app.data.model.WolfHole
import com.linkside.app.data.model.WolfHoleSpan
import com.linkside.app.data.model.WolfPlayer
import com.linkside.app.data.model.wolfChoiceLabel
import com.linkside.app.data.model.wolfPlayerDisplayName
import com.linkside.app.data.model.wolfResultLabel
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors
import com.linkside.app.viewmodel.WolfGameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WolfGameScreen(
    viewModel: WolfGameViewModel,
    holesCount: Int = 18,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var holeSpan by remember {
        mutableStateOf(WolfHoleSpan.defaultForRoundHoles(holesCount))
    }

    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = "Wolf",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { viewModel.load() },
                        enabled = !state.isBusy,
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = LinksideColors.AccentLabel,
                        )
                    }
                },
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isBusy && state.hasLoaded,
            onRefresh = { viewModel.load() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Text("Wolf", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary)
                    Text(
                        "4 golfers · Gross scores from the round scorecard · Points only",
                        color = LinksideColors.TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Fixed rotation repeats every four holes. Partnered best ball: each winner +1. Solo Wolf wins +3; if opponents win, each gets +1. Ties earn nothing. No carryovers or blind bonus.",
                        color = LinksideColors.TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                if (!state.errorMessage.isNullOrBlank()) {
                    item {
                        Text(state.errorMessage!!, color = LinksideColors.Danger)
                    }
                }
                if (state.isBusy && !state.hasLoaded) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            CircularProgressIndicator(color = LinksideColors.AccentLabel)
                        }
                    }
                }
                if (state.game != null) {
                    item {
                        WolfScoreboard(
                            game = state.game!!,
                            canManage = state.canManage,
                            isBusy = state.isBusy,
                            onChoice = { hole, mode, partnerId ->
                                viewModel.setChoice(hole, mode, partnerId)
                            },
                            onLink = { playerId, name -> viewModel.link(playerId, name) },
                        )
                    }
                } else if (state.hasLoaded && state.canManage) {
                    item {
                        WolfSetup(
                            candidates = state.candidates,
                            selectedIds = selectedIds,
                            onSelectedIdsChange = { selectedIds = it },
                            holeSpan = holeSpan,
                            onHoleSpanChange = { holeSpan = it },
                            isBusy = state.isBusy,
                            onStart = {
                                viewModel.create(
                                    playerIds = selectedIds,
                                    holeCount = holeSpan.holeCount,
                                    startHole = holeSpan.startHole,
                                )
                            },
                        )
                    }
                } else if (state.hasLoaded) {
                    item {
                        Text(
                            "The tee time or trip host can start a Wolf game.",
                            color = LinksideColors.TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WolfSetup(
    candidates: List<WolfPlayer>,
    selectedIds: List<String>,
    onSelectedIdsChange: (List<String>) -> Unit,
    holeSpan: WolfHoleSpan,
    onHoleSpanChange: (WolfHoleSpan) -> Unit,
    isBusy: Boolean,
    onStart: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        WolfStepCard(number = 1, title = "Pick 4 golfers") {
            if (candidates.size < 4) {
                Text(
                    "Wolf needs four golfers on this tee time. Add golfers from the tee time's Edit button first.",
                    style = MaterialTheme.typography.bodySmall,
                    color = LinksideColors.TextSecondary,
                )
            }
            candidates.forEach { player ->
                val selected = player.id in selectedIds
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isBusy && (selected || selectedIds.size < 4)) {
                            onSelectedIdsChange(
                                if (selected) selectedIds - player.id
                                else selectedIds + player.id,
                            )
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        if (selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (selected) LinksideColors.AccentLabel else LinksideColors.TextSecondary,
                    )
                    Text(player.name, modifier = Modifier.weight(1f), color = LinksideColors.TextPrimary)
                    if (player.confirmed == false) {
                        Text(
                            "Not confirmed",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = LinksideColors.TextSecondary,
                        )
                    }
                }
            }
            Text(
                "${selectedIds.size} of 4 selected",
                style = MaterialTheme.typography.labelSmall,
                color = LinksideColors.TextSecondary,
            )
        }

        if (selectedIds.isNotEmpty()) {
            WolfStepCard(number = 2, title = "Set the Wolf order") {
                Text(
                    "Golfer 1 is the Wolf on the first hole, then it rotates. This can't change after you start.",
                    style = MaterialTheme.typography.labelSmall,
                    color = LinksideColors.TextSecondary,
                )
                selectedIds.forEachIndexed { index, id ->
                    val name = candidates.firstOrNull { it.id == id }?.name ?: "Golfer"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "${index + 1}. $name",
                            modifier = Modifier.weight(1f),
                            color = LinksideColors.TextPrimary,
                        )
                        IconButton(
                            onClick = {
                                if (index > 0) {
                                    val next = selectedIds.toMutableList()
                                    val tmp = next[index - 1]
                                    next[index - 1] = next[index]
                                    next[index] = tmp
                                    onSelectedIdsChange(next)
                                }
                            },
                            enabled = !isBusy && index > 0,
                        ) {
                            Icon(
                                Icons.Default.ArrowUpward,
                                contentDescription = "Move golfer ${index + 1} earlier in Wolf order",
                                tint = LinksideColors.AccentLabel,
                            )
                        }
                    }
                }
            }
        }

        WolfStepCard(number = 3, title = "Which holes?") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                WolfHoleSpan.entries.forEachIndexed { index, span ->
                    SegmentedButton(
                        selected = holeSpan == span,
                        onClick = { onHoleSpanChange(span) },
                        shape = SegmentedButtonDefaults.itemShape(index, WolfHoleSpan.entries.size),
                        enabled = !isBusy,
                        label = { Text(span.title) },
                    )
                }
            }
            Text(
                holeSpan.holesText,
                style = MaterialTheme.typography.labelSmall,
                color = LinksideColors.TextSecondary,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        PrimaryButton(
            title = "Start Wolf",
            onClick = onStart,
            enabled = !isBusy && selectedIds.size == 4,
        )
    }
}

@Composable
private fun WolfScoreboard(
    game: WolfGame,
    canManage: Boolean,
    isBusy: Boolean,
    onChoice: (hole: Int, mode: String?, partnerId: String?) -> Unit,
    onLink: (playerId: String, scorecardName: String?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            "${WolfHoleSpan.fromGame(game)} · ${game.completedHoles} of ${game.holeCount} holes scored",
            fontWeight = FontWeight.SemiBold,
            color = LinksideColors.TextPrimary,
        )
        game.players.forEachIndexed { index, player ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "${index + 1}. ${player.name}",
                    modifier = Modifier.weight(1f),
                    color = LinksideColors.TextPrimary,
                )
                Text(
                    "${game.totals[player.id] ?: 0} pts",
                    fontWeight = FontWeight.Bold,
                    color = LinksideColors.TextPrimary,
                )
            }
        }

        WolfScorecardLinksCard(
            game = game,
            canManage = canManage,
            isBusy = isBusy,
            onLink = onLink,
        )

        Text(
            "Enter scores in the round's Round Scores (type them in or scan a card); Wolf picks them up automatically. Pull down to refresh. A hole scores once all four golfers have a score and the Wolf's choice is set.",
            style = MaterialTheme.typography.labelSmall,
            color = LinksideColors.TextSecondary,
        )

        game.holes.forEach { hole ->
            WolfHoleCard(
                hole = hole,
                game = game,
                canManage = canManage,
                isBusy = isBusy,
                onChoice = onChoice,
            )
        }
    }
}

@Composable
private fun WolfScorecardLinksCard(
    game: WolfGame,
    canManage: Boolean,
    isBusy: Boolean,
    onLink: (playerId: String, scorecardName: String?) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Scorecards", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        game.players.forEach { player ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    player.name,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                    color = LinksideColors.TextPrimary,
                )
                if (canManage) {
                    var expanded by remember(player.id) { mutableStateOf(false) }
                    val names = game.scorecardNames.orEmpty()
                    Box {
                        Text(
                            text = player.scorecardName ?: "No scorecard yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (player.scorecardName == null) {
                                LinksideColors.Terracotta
                            } else {
                                LinksideColors.AccentLabel
                            },
                            modifier = Modifier.clickable(
                                enabled = !isBusy && (names.isNotEmpty() || player.linkedManually == true),
                            ) { expanded = true },
                        )
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            names.forEach { cardName ->
                                DropdownMenuItem(
                                    text = { Text(cardName) },
                                    onClick = {
                                        expanded = false
                                        onLink(player.id, cardName)
                                    },
                                )
                            }
                            if (player.linkedManually == true) {
                                DropdownMenuItem(
                                    text = { Text("Match by name automatically") },
                                    onClick = {
                                        expanded = false
                                        onLink(player.id, null)
                                    },
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        player.scorecardName ?: "No scorecard yet",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (player.scorecardName == null) {
                            LinksideColors.Terracotta
                        } else {
                            LinksideColors.AccentLabel
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun WolfHoleCard(
    hole: WolfHole,
    game: WolfGame,
    canManage: Boolean,
    isBusy: Boolean,
    onChoice: (hole: Int, mode: String?, partnerId: String?) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            "Hole ${hole.number} · Wolf: ${wolfPlayerDisplayName(hole.wolfId, game)}",
            fontWeight = FontWeight.SemiBold,
            color = LinksideColors.TextPrimary,
        )
        if (canManage) {
            var expanded by remember(hole.number, hole.mode, hole.partnerId) { mutableStateOf(false) }
            Box {
                Row(
                    modifier = Modifier.clickable(enabled = !isBusy) { expanded = true },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(wolfChoiceLabel(hole, game), color = LinksideColors.AccentLabel)
                    Text("▾", color = LinksideColors.AccentLabel, style = MaterialTheme.typography.labelSmall)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    game.players.filter { it.id != hole.wolfId }.forEach { player ->
                        DropdownMenuItem(
                            text = { Text("Partner: ${wolfPlayerDisplayName(player.id, game)}") },
                            onClick = {
                                expanded = false
                                onChoice(hole.number, "partner", player.id)
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Solo Wolf") },
                        onClick = {
                            expanded = false
                            onChoice(hole.number, "solo", null)
                        },
                    )
                    if (hole.mode != null) {
                        DropdownMenuItem(
                            text = { Text("Clear choice") },
                            onClick = {
                                expanded = false
                                onChoice(hole.number, null, null)
                            },
                        )
                    }
                }
            }
        } else {
            Text(wolfChoiceLabel(hole, game), color = LinksideColors.TextSecondary)
        }
        Text(wolfResultLabel(hole, game), color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
        game.players.forEach { player ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    wolfPlayerDisplayName(player.id, game),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = LinksideColors.TextPrimary,
                )
                Text(
                    hole.scores[player.id]?.toString() ?: "—",
                    style = MaterialTheme.typography.labelSmall,
                    color = LinksideColors.TextPrimary,
                    modifier = Modifier.padding(end = 12.dp),
                )
                Text(
                    "+${hole.points[player.id] ?: 0} pts",
                    style = MaterialTheme.typography.labelSmall,
                    color = LinksideColors.TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun WolfStepCard(
    number: Int,
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(LinksideColors.Accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$number",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = LinksideColors.AccentLabel,
                )
            }
            Text(title, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        }
        content()
    }
}
