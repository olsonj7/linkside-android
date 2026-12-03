package com.linkside.app.ui.tournaments

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.GroupPending
import com.linkside.app.data.model.LocalTeam
import com.linkside.app.data.model.TeamBoard
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentGrouping
import com.linkside.app.data.model.TournamentParticipant
import com.linkside.app.data.model.effectiveAssignment
import com.linkside.app.data.model.playersOnTeam
import com.linkside.app.data.model.registeredTournamentPlayers
import com.linkside.app.data.model.teamBoards
import com.linkside.app.data.model.teamsOnHole
import com.linkside.app.data.model.teamsWithoutHole
import com.linkside.app.data.model.unassignedPlayers
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TournamentGroupsScreen(
    tournament: Tournament,
    participants: List<TournamentParticipant>,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSave: (Map<String, GroupPending>) -> Unit,
    onAutoAssign: () -> Unit,
) {
    val holes = TournamentGrouping.resolvedStartingHoles(tournament.startingHoles)
    var pending by remember { mutableStateOf(emptyMap<String, GroupPending>()) }
    var extraTeams by remember { mutableStateOf(emptyList<LocalTeam>()) }
    var hasUnsaved by remember { mutableStateOf(false) }
    var showAutoConfirm by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }
    var assignPlayer by remember { mutableStateOf<TournamentParticipant?>(null) }
    var renameTeam by remember { mutableStateOf<TeamBoard?>(null) }
    var groupTeam by remember { mutableStateOf<TeamBoard?>(null) }
    var holeTeam by remember { mutableStateOf<TeamBoard?>(null) }

    val boards = remember(participants, pending, extraTeams) {
        teamBoards(participants, pending, extraTeams)
    }
    val unassigned = remember(participants, pending) { unassignedPlayers(participants, pending) }
    val assignedCount = registeredTournamentPlayers(participants).size - unassigned.size
    val noHole = teamsWithoutHole(boards)

    fun mark(map: Map<String, GroupPending>) {
        pending = map
        hasUnsaved = true
    }

    fun setPending(participantId: String, value: GroupPending) {
        mark(pending + (participantId to value))
    }

    fun applyToTeam(teamId: String, transform: (GroupPending) -> GroupPending) {
        val players = playersOnTeam(teamId, participants, pending)
        val next = pending.toMutableMap()
        players.forEach { p ->
            val current = effectiveAssignment(p, pending)
            next[p.id] = transform(current.copy(teamId = teamId))
        }
        mark(next)
    }

    fun placeOnHole(player: TournamentParticipant, hole: Int) {
        val current = boards
        val withSpace = teamsOnHole(current, hole).firstOrNull { it.players.size < TournamentGrouping.PLAYERS_PER_TEAM }
        val teamId = withSpace?.id ?: UUID.randomUUID().toString()
        if (withSpace == null) {
            extraTeams = extraTeams + LocalTeam(teamId, "Team ${current.size + 1}")
        }
        val teamPlayers = withSpace?.players.orEmpty()
        val carts = teamPlayers.map { effectiveAssignment(it, pending).cartNumber }
        val cart = TournamentGrouping.nextCartNumber(carts) ?: 1
        val teamName = withSpace?.name
        val groupName = withSpace?.groupName
        setPending(
            player.id,
            GroupPending(
                teamId = teamId,
                teamName = teamName,
                groupName = groupName,
                cartNumber = cart,
                startingHole = hole,
            ),
        )
    }

    fun leave() {
        if (hasUnsaved) showDiscard = true else onBack()
    }

    BackHandler { leave() }

    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = "Teams & Carts",
                onBack = { leave() },
                actions = {
                    TextButton(
                        onClick = { onSave(pending) },
                        enabled = !isSaving,
                    ) {
                        Text(if (isSaving) "Saving…" else "Save", color = LinksideColors.AccentLabel, fontWeight = FontWeight.SemiBold)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Text(
                "${boards.size} teams · $assignedCount assigned · ${unassigned.size} unassigned · $holes starting holes",
                style = MaterialTheme.typography.bodySmall,
                color = LinksideColors.TextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            if (hasUnsaved) {
                Text(
                    "Unsaved changes",
                    style = MaterialTheme.typography.labelSmall,
                    color = LinksideColors.Terracotta,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage, color = LinksideColors.Danger, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 16.dp))
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text("UNASSIGNED PLAYERS", style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
                    if (unassigned.isEmpty()) {
                        Text("All registered golfers are on a team.", color = LinksideColors.TextTertiary, style = MaterialTheme.typography.bodySmall)
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            unassigned.forEach { p ->
                                Text(
                                    p.name,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(LinksideColors.Accent.copy(alpha = 0.15f))
                                        .clickable { assignPlayer = p }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    color = LinksideColors.AccentLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
                if (noHole.isNotEmpty()) {
                    item {
                        Text("TEAMS WITHOUT A HOLE", style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
                    }
                    items(noHole, key = { it.id }) { team ->
                        TeamBoardCard(
                            team = team,
                            pending = pending,
                            onPlayerClick = { assignPlayer = it },
                            onRename = { renameTeam = team },
                            onGroup = { groupTeam = team },
                            onAssignHole = { holeTeam = team },
                            onClear = {
                                applyToTeam(team.id) { GroupPending() }
                                extraTeams = extraTeams.filter { it.id != team.id }
                            },
                        )
                    }
                }
                items((1..holes).toList(), key = { "hole-$it" }) { hole ->
                    val holeTeams = teamsOnHole(boards, hole)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LinksideColors.Card)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Hole $hole", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                        if (holeTeams.isEmpty()) {
                            Text("No team on this hole yet.", color = LinksideColors.TextTertiary, style = MaterialTheme.typography.bodySmall)
                        } else {
                            holeTeams.forEach { team ->
                                TeamBoardCard(
                                    team = team,
                                    pending = pending,
                                    onPlayerClick = { assignPlayer = it },
                                    onRename = { renameTeam = team },
                                    onGroup = { groupTeam = team },
                                    onAssignHole = { holeTeam = team },
                                    onClear = {
                                        applyToTeam(team.id) { GroupPending() }
                                        extraTeams = extraTeams.filter { it.id != team.id }
                                    },
                                )
                            }
                        }
                    }
                }
                item {
                    TextButton(onClick = {
                        extraTeams = extraTeams + LocalTeam(UUID.randomUUID().toString(), "Team ${boards.size + 1}")
                        hasUnsaved = true
                    }) { Text("Add Team", color = LinksideColors.AccentLabel) }
                }
            }
            PrimaryButton(
                title = if (isSaving) "Assigning..." else "Auto-Assign All",
                onClick = { showAutoConfirm = true },
                enabled = !isSaving,
                modifier = Modifier.padding(16.dp),
            )
        }
    }

    assignPlayer?.let { player ->
        AlertDialog(
            onDismissRequest = { assignPlayer = null },
            title = { Text("Assign ${player.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Pick a starting hole. They’ll fill the next open cart on that hole.")
                    (1..holes).forEach { hole ->
                        TextButton(onClick = {
                            placeOnHole(player, hole)
                            assignPlayer = null
                        }) { Text("Hole $hole") }
                    }
                    TextButton(onClick = {
                        setPending(player.id, GroupPending())
                        assignPlayer = null
                    }) { Text("Unassign", color = LinksideColors.Danger) }
                }
            },
            confirmButton = { TextButton(onClick = { assignPlayer = null }) { Text("Cancel") } },
        )
    }

    renameTeam?.let { team ->
        var text by remember(team.id) { mutableStateOf(team.name) }
        AlertDialog(
            onDismissRequest = { renameTeam = null },
            title = { Text("Rename Team") },
            text = { OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(onClick = {
                    applyToTeam(team.id) { it.copy(teamName = text.trim().ifEmpty { team.name }) }
                    extraTeams = extraTeams.map { if (it.id == team.id) it.copy(name = text.trim().ifEmpty { team.name }) else it }
                    renameTeam = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { renameTeam = null }) { Text("Cancel") } },
        )
    }

    groupTeam?.let { team ->
        var text by remember(team.id) { mutableStateOf(team.groupName.orEmpty()) }
        AlertDialog(
            onDismissRequest = { groupTeam = null },
            title = { Text(if (team.groupName.isNullOrBlank()) "Add Group Label" else "Edit Group Label") },
            text = { OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(onClick = {
                    applyToTeam(team.id) { it.copy(groupName = text.trim().ifEmpty { null }) }
                    groupTeam = null
                }) { Text("Save") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        applyToTeam(team.id) { it.copy(groupName = null) }
                        groupTeam = null
                    }) { Text("Clear") }
                    TextButton(onClick = { groupTeam = null }) { Text("Cancel") }
                }
            },
        )
    }

    holeTeam?.let { team ->
        AlertDialog(
            onDismissRequest = { holeTeam = null },
            title = { Text("Assign to Hole") },
            text = {
                Column {
                    (1..holes).forEach { hole ->
                        TextButton(onClick = {
                            applyToTeam(team.id) { it.copy(startingHole = hole) }
                            holeTeam = null
                        }) { Text("Hole $hole") }
                    }
                    TextButton(onClick = {
                        applyToTeam(team.id) { it.copy(startingHole = null) }
                        holeTeam = null
                    }) { Text("Remove from Hole") }
                }
            },
            confirmButton = { TextButton(onClick = { holeTeam = null }) { Text("Cancel") } },
        )
    }

    if (showAutoConfirm) {
        AlertDialog(
            onDismissRequest = { showAutoConfirm = false },
            title = { Text("Auto-Assign All") },
            text = { Text("Build teams of ${TournamentGrouping.PLAYERS_PER_TEAM} across $holes starting holes. This saves immediately.") },
            confirmButton = {
                TextButton(onClick = {
                    showAutoConfirm = false
                    hasUnsaved = false
                    pending = emptyMap()
                    extraTeams = emptyList()
                    onAutoAssign()
                }) { Text("Auto-Assign") }
            },
            dismissButton = { TextButton(onClick = { showAutoConfirm = false }) { Text("Cancel") } },
        )
    }

    if (showDiscard) {
        AlertDialog(
            onDismissRequest = { showDiscard = false },
            title = { Text("Discard Changes") },
            text = { Text("You have unsaved team assignments.") },
            confirmButton = {
                TextButton(onClick = { showDiscard = false; onBack() }) { Text("Discard Changes", color = LinksideColors.Danger) }
            },
            dismissButton = { TextButton(onClick = { showDiscard = false }) { Text("Keep Editing") } },
        )
    }
}

@Composable
private fun TeamBoardCard(
    team: TeamBoard,
    pending: Map<String, GroupPending>,
    onPlayerClick: (TournamentParticipant) -> Unit,
    onRename: () -> Unit,
    onGroup: () -> Unit,
    onAssignHole: () -> Unit,
    onClear: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val cart1 = team.players.filter { (effectiveAssignment(it, pending).cartNumber ?: 1) == 1 }
    val cart2 = team.players.filter { effectiveAssignment(it, pending).cartNumber == 2 }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LinksideColors.Muted.copy(alpha = 0.35f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(team.name, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                val meta = listOfNotNull(
                    team.groupName,
                    "${team.players.size}/${TournamentGrouping.PLAYERS_PER_TEAM}",
                    team.startingHole?.let { "Hole $it" },
                ).joinToString(" · ")
                Text(meta, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
            }
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Team menu", tint = LinksideColors.TextSecondary)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text("Rename Team") }, onClick = { menu = false; onRename() })
                DropdownMenuItem(
                    text = { Text(if (team.groupName.isNullOrBlank()) "Add Group Label" else "Edit Group Label") },
                    onClick = { menu = false; onGroup() },
                )
                DropdownMenuItem(text = { Text("Assign to Hole") }, onClick = { menu = false; onAssignHole() })
                DropdownMenuItem(text = { Text("Clear Team") }, onClick = { menu = false; onClear() })
            }
        }
        CartLane("Cart 1", cart1, onPlayerClick)
        CartLane("Cart 2", cart2, onPlayerClick)
    }
}

@Composable
private fun CartLane(title: String, players: List<TournamentParticipant>, onPlayerClick: (TournamentParticipant) -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
        if (players.isEmpty()) {
            Text("Open", style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextTertiary)
        } else {
            players.forEach { p ->
                Text(
                    p.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlayerClick(p) }
                        .padding(vertical = 4.dp),
                    color = LinksideColors.TextPrimary,
                )
            }
        }
    }
}
