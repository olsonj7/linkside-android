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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.PRIZE_HOLE_TYPES
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentGrouping
import com.linkside.app.data.model.TournamentPrizeHole
import com.linkside.app.data.model.UpsertTournamentPrizeHoleRequest
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentPrizeHolesScreen(
    tournament: Tournament,
    prizeHoles: List<TournamentPrizeHole>,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onCreate: (UpsertTournamentPrizeHoleRequest) -> Unit,
    onUpdate: (prizeHoleId: String, UpsertTournamentPrizeHoleRequest) -> Unit,
    onDelete: (TournamentPrizeHole) -> Unit,
) {
    var editing by remember { mutableStateOf<TournamentPrizeHole?>(null) }
    var adding by remember { mutableStateOf(false) }
    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = "Prize Holes",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { adding = true; editing = null }) {
                        Icon(Icons.Default.Add, contentDescription = "Add prize hole", tint = LinksideColors.AccentLabel)
                    }
                },
            )
        },
    ) { padding ->
        if (adding || editing != null) {
            PrizeHoleEditor(
                tournament = tournament,
                prizeHole = editing,
                isSaving = isSaving,
                errorMessage = errorMessage,
                modifier = Modifier.padding(padding),
                onCancel = { adding = false; editing = null },
                onSave = { body ->
                    val existing = editing
                    if (existing == null) onCreate(body) else onUpdate(existing.id, body)
                    adding = false
                    editing = null
                },
            )
        } else if (prizeHoles.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = LinksideColors.TextSecondary)
                Text("No Prize Holes Yet", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary, modifier = Modifier.padding(top = 12.dp))
                TextButton(onClick = { adding = true }) { Text("Add First Prize Hole") }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!errorMessage.isNullOrBlank()) item { Text(errorMessage, color = LinksideColors.Danger) }
                items(prizeHoles.sortedBy { it.holeNumber }, key = { it.id }) { hole ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LinksideColors.Card)
                            .clickable { editing = hole; adding = false }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Hole ${hole.holeNumber}", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                            Text(hole.prizeType, color = LinksideColors.TextSecondary)
                            hole.prizeDescription?.takeIf { it.isNotBlank() }?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextTertiary)
                            }
                            hole.winnerName?.takeIf { it.isNotBlank() }?.let {
                                Text("Winner: $it", style = MaterialTheme.typography.bodySmall, color = LinksideColors.AccentLabel)
                            }
                        }
                        IconButton(onClick = { onDelete(hole) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = LinksideColors.Danger)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrizeHoleEditor(
    tournament: Tournament,
    prizeHole: TournamentPrizeHole?,
    isSaving: Boolean,
    errorMessage: String?,
    modifier: Modifier = Modifier,
    onCancel: () -> Unit,
    onSave: (UpsertTournamentPrizeHoleRequest) -> Unit,
) {
    val holes = TournamentGrouping.resolvedStartingHoles(tournament.startingHoles)
    var holeNumber by remember(prizeHole?.id) { mutableIntStateOf(prizeHole?.holeNumber ?: 1) }
    var prizeType by remember(prizeHole?.id) { mutableStateOf(prizeHole?.prizeType ?: PRIZE_HOLE_TYPES.first()) }
    var customType by remember { mutableStateOf("") }
    var description by remember(prizeHole?.id) { mutableStateOf(prizeHole?.prizeDescription.orEmpty()) }
    var link by remember(prizeHole?.id) { mutableStateOf(prizeHole?.prizeLink.orEmpty()) }
    var winner by remember(prizeHole?.id) { mutableStateOf(prizeHole?.winnerName.orEmpty()) }
    val resolvedType = if (prizeType == "Custom…") customType.trim() else prizeType
    val canSave = resolvedType.isNotEmpty() && !isSaving

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(if (prizeHole == null) "Add Prize Hole" else "Edit Prize Hole", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        Text("Hole", style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(holeNumber - 1, holeNumber, holeNumber + 1).filter { it in 1..holes }.distinct().forEach { n ->
                TextButton(onClick = { holeNumber = n }) {
                    Text("Hole $n", color = if (n == holeNumber) LinksideColors.AccentLabel else LinksideColors.TextSecondary)
                }
            }
        }
        Text("Contest Type", style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
        (PRIZE_HOLE_TYPES + "Custom…").forEach { type ->
            Text(
                type,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (prizeType == type) LinksideColors.Accent.copy(alpha = 0.15f) else LinksideColors.Card)
                    .clickable { prizeType = type }
                    .padding(12.dp),
                color = LinksideColors.TextPrimary,
            )
        }
        if (prizeType == "Custom…") {
            OutlinedTextField(value = customType, onValueChange = { customType = it }, label = { Text("Contest name") }, modifier = Modifier.fillMaxWidth())
        }
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Prize description (optional)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = link, onValueChange = { link = it }, label = { Text("Link to prize (optional)") }, modifier = Modifier.fillMaxWidth())
        if (prizeHole != null) {
            OutlinedTextField(value = winner, onValueChange = { winner = it }, label = { Text("Winner name (optional)") }, modifier = Modifier.fillMaxWidth())
        }
        if (!errorMessage.isNullOrBlank()) Text(errorMessage, color = LinksideColors.Danger)
        PrimaryButton(
            title = if (isSaving) "Saving…" else "Save",
            onClick = {
                onSave(
                    UpsertTournamentPrizeHoleRequest(
                        holeNumber = holeNumber,
                        prizeType = resolvedType,
                        prizeDescription = description.trim().ifEmpty { null },
                        prizeLink = link.trim().ifEmpty { null },
                        winnerName = winner.trim().ifEmpty { null },
                    ),
                )
            },
            enabled = canSave,
        )
        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
    }
}
