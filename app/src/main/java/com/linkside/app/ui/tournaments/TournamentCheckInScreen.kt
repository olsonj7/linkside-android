package com.linkside.app.ui.tournaments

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator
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
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentParticipant
import com.linkside.app.data.model.registeredTournamentPlayers
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentCheckInScreen(
    tournament: Tournament,
    participants: List<TournamentParticipant>,
    errorMessage: String?,
    onBack: () -> Unit,
    onCheckIn: (TournamentParticipant) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<TournamentParticipant?>(null) }
    val eligible = remember(participants) { registeredTournamentPlayers(participants) }
    val checkedIn = eligible.count { it.status == "checked_in" }
    val filtered = remember(eligible, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) eligible else eligible.filter { it.name.lowercase().contains(q) }
    }
    val fraction = if (eligible.isEmpty()) 0f else checkedIn.toFloat() / eligible.size

    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Check In — ${tournament.name}", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(LinksideColors.Card)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Checked In", style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
                    Text("$checkedIn of ${eligible.size}", fontWeight = FontWeight.Bold, color = LinksideColors.AccentLabel, style = MaterialTheme.typography.titleLarge)
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
                    CircularProgressIndicator(progress = { fraction }, modifier = Modifier.size(52.dp))
                    Text("${(fraction * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = LinksideColors.AccentLabel)
                }
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search by name…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage, color = LinksideColors.Danger, modifier = Modifier.padding(16.dp))
            }
            if (filtered.isEmpty()) {
                Text(
                    if (query.isBlank()) "No registered participants yet." else "No match for \"$query\"",
                    color = LinksideColors.TextSecondary,
                    modifier = Modifier.padding(24.dp),
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered, key = { it.id }) { p ->
                        val done = p.status == "checked_in"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(LinksideColors.Card)
                                .clickable(enabled = !done) { pending = p }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (done) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LinksideColors.Success)
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(LinksideColors.Muted),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.name, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                                p.handicap?.let {
                                    Text("HCP ${if (it % 1.0 == 0.0) it.toInt() else it}", style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                                }
                            }
                            if (done) {
                                Text("Checked In", color = LinksideColors.Success, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    pending?.let { p ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("Check in ${p.name}?") },
            text = { Text("Mark ${p.name} as checked in for ${tournament.name}?") },
            confirmButton = {
                TextButton(onClick = { onCheckIn(p); pending = null }) { Text("Check In") }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancel") } },
        )
    }
}
