package com.linkside.app.ui.tournaments

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.PlayerTrackingFilter
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentParticipant
import com.linkside.app.data.model.TournamentProduct
import com.linkside.app.data.model.filledTournamentSpots
import com.linkside.app.data.model.matchesPlayerFilter
import com.linkside.app.data.model.trackingIsPaid
import com.linkside.app.data.model.trackingTeams
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentPlayerTrackingScreen(
    tournament: Tournament,
    participants: List<TournamentParticipant>,
    products: List<TournamentProduct>,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSetPaid: (TournamentParticipant, Boolean) -> Unit,
    onRefund: (TournamentParticipant) -> Unit,
) {
    var filter by remember { mutableStateOf(PlayerTrackingFilter.All) }
    var refundTarget by remember { mutableStateOf<TournamentParticipant?>(null) }
    val teams = remember(participants, products) { trackingTeams(participants, products) }
    val hasPaidProducts = products.any { it.resolvedPriceCents > 0 }
    val hasAddons = products.any { it.resolvedIsAddon }
    val visibleFilters = PlayerTrackingFilter.entries.filter { f ->
        when (f) {
            PlayerTrackingFilter.Paid, PlayerTrackingFilter.Unpaid, PlayerTrackingFilter.SinglesUnpaid -> hasPaidProducts
            PlayerTrackingFilter.AddOns -> hasAddons
            else -> true
        }
    }
    val filtered = remember(participants, filter, teams) {
        participants.filter { matchesPlayerFilter(it, filter, teams) }.sortedBy { it.name.lowercase() }
    }
    val registered = participants.count { it.status == "registered" || it.status == "checked_in" }
    val paidCount = participants.count { trackingIsPaid(it, teams) && (it.status == "registered" || it.status == "checked_in") }
    val filled = filledTournamentSpots(participants, products)
    val openSlots = (tournament.maxPlayers ?: 0) - filled

    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Player Tracking", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SummaryChip("Registered", registered.toString())
                if (hasPaidProducts) {
                    SummaryChip("Paid", paidCount.toString())
                    SummaryChip("Unpaid", (registered - paidCount).coerceAtLeast(0).toString())
                }
                if (tournament.maxPlayers != null) SummaryChip("Open Slots", openSlots.coerceAtLeast(0).toString())
                SummaryChip("Invited", participants.count { it.status == "invited" }.toString())
            }
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                visibleFilters.forEach { f ->
                    val count = participants.count { matchesPlayerFilter(it, f, teams) }
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text("${f.title} $count") },
                    )
                }
            }
            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage, color = LinksideColors.Danger, modifier = Modifier.padding(16.dp))
            }
            if (filtered.isEmpty()) {
                Text("No players in \"${filter.title}\"", color = LinksideColors.TextSecondary, modifier = Modifier.padding(24.dp))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered, key = { it.id }) { p ->
                        val paid = trackingIsPaid(p, teams)
                        val team = p.teamId?.let { teams[it] }
                        val addons = p.addonProductIds.orEmpty().mapNotNull { id -> products.firstOrNull { it.id == id }?.name }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(LinksideColors.Card)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(p.name, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                            Text(
                                listOfNotNull(
                                    p.status.replace('_', ' ').replaceFirstChar { it.uppercase() },
                                    team?.let { t -> "${t.members.size}/${t.targetSize}" },
                                    p.cartNumber?.let { "Cart $it" },
                                    when {
                                        p.isRefunded -> "Refunded"
                                        paid -> "Paid"
                                        else -> "Unpaid"
                                    },
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = LinksideColors.TextSecondary,
                            )
                            if (addons.isNotEmpty()) {
                                Text(addons.joinToString(", "), style = MaterialTheme.typography.bodySmall, color = LinksideColors.AccentLabel)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { onSetPaid(p, !paid) }, enabled = !isSaving) {
                                    Text(if (paid) "Mark unpaid" else "Mark paid")
                                }
                                if (p.canRefund) {
                                    TextButton(onClick = { refundTarget = p }, enabled = !isSaving) {
                                        Text("Refund", color = LinksideColors.Danger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    refundTarget?.let { p ->
        AlertDialog(
            onDismissRequest = { refundTarget = null },
            title = { Text("Refund ${p.name}?") },
            text = { Text("This issues a full Stripe refund and removes them from the tournament. It can’t be undone.") },
            confirmButton = {
                TextButton(onClick = { onRefund(p); refundTarget = null }) {
                    Text("Refund", color = LinksideColors.Danger)
                }
            },
            dismissButton = { TextButton(onClick = { refundTarget = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun SummaryChip(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(LinksideColors.Card)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
        Text(value, fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary)
    }
}
