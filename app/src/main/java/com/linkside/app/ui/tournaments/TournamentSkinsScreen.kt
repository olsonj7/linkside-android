package com.linkside.app.ui.tournaments

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.linkside.app.LinksideApplication
import com.linkside.app.data.model.SKINS_SIDE_GAME_FORMATS
import com.linkside.app.data.model.SkinsEntrant
import com.linkside.app.data.model.SkinsEntry
import com.linkside.app.data.model.SkinsGame
import com.linkside.app.data.model.SkinsPaymentFilter
import com.linkside.app.data.model.SkinsPayments
import com.linkside.app.data.model.TournamentSkins
import com.linkside.app.data.model.skinsEntrantClaimed
import com.linkside.app.data.model.skinsEntrantStatusLabel
import com.linkside.app.data.model.skinsFilteredEntrants
import com.linkside.app.data.model.skinsMethodWord
import com.linkside.app.data.model.skinsMoney
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.payments.rememberStripePaymentPresenter
import com.linkside.app.ui.theme.LinksideColors
import com.linkside.app.viewmodel.TournamentSkinsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentSkinsScreen(
    tournamentId: String,
    canManage: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TournamentSkinsViewModel = viewModel(
        key = tournamentId,
        factory = TournamentSkinsViewModel.Factory(
            (LocalContext.current.applicationContext as LinksideApplication).linksideRepository,
            tournamentId,
        ),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var entryToRemove by remember { mutableStateOf<SkinsEntry?>(null) }
    var paymentFilter by remember { mutableStateOf(SkinsPaymentFilter.ALL) }

    LaunchedEffect(tournamentId) { viewModel.load() }

    val presentPayment = rememberStripePaymentPresenter(
        onCompleted = { viewModel.confirmPayment() },
        onCanceled = { viewModel.clearPendingPayment() },
        onFailed = { viewModel.paymentFailed(it) },
    )
    LaunchedEffect(state.pendingPayment) {
        val pending = state.pendingPayment ?: return@LaunchedEffect
        presentPayment(pending.clientSecret, pending.publishableKey)
    }

    val tournament = state.tournament
    val isScramble = tournament?.format == "scramble"
    val unitWord = if (isScramble) "team" else "golfer"
    val buyInCents = state.game?.settings?.buyInCents
        ?: tournament?.skinsBuyInCents
        ?: 0
    val canToggle = tournament?.format != null && tournament.format in SKINS_SIDE_GAME_FORMATS

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Skins", onBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                SkinsCard {
                    Text("Gross Skins", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                    Text(
                        "Each hole is worth 1 skin. The outright lowest ${if (isScramble) "team scramble score" else "score"} wins it; ties carry forward. Final-hole carryovers stay unawarded.",
                        color = LinksideColors.TextPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Only ${unitWord}s who join take part${if (buyInCents > 0) ", and only once their buy-in is paid" else ""}. A hole is decided once every entrant has a score, in order from hole 1.",
                        color = LinksideColors.TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (buyInCents > 0) {
                        Text(
                            "Payouts shown are estimates (pot ÷ skins won). The organizer pays out winners; Linkside doesn't.",
                            color = LinksideColors.TextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            if (tournament != null && canManage) {
                item {
                    SkinsSettingsCard(
                        canToggle = canToggle,
                        enabled = state.enabled,
                        holes = state.holes,
                        buyInDollars = state.buyInDollars,
                        venmoHandle = state.venmoHandle,
                        unitWord = unitWord,
                        isBusy = state.isBusy,
                        onEnabled = viewModel::setEnabled,
                        onHoles = viewModel::setHoles,
                        onBuyIn = viewModel::setBuyInDollars,
                        onVenmo = viewModel::setVenmoHandle,
                        onSave = { viewModel.saveSettings(canToggle) },
                    )
                }
            }

            val game = state.game
            when {
                tournament == null && state.hasLoaded && state.errorMessage != null -> Unit
                game != null && !game.isHost -> {
                    item {
                        MyEntryCard(
                            game = game,
                            unitWord = unitWord,
                            tournamentName = tournament?.name.orEmpty(),
                            isBusy = state.isBusy,
                            onJoin = { viewModel.join() },
                            onLeave = { entry -> entryToRemove = entry },
                            onPayCard = { viewModel.startPayment(it) },
                            onPayVenmo = { url ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            },
                            onClaimPaid = { entryId, claimed, method ->
                                viewModel.claimPaid(entryId, claimed, method)
                            },
                            venmoUrl = { note -> viewModel.venmoUrl(note) },
                        )
                    }
                }
                game != null && game.isHost -> {
                    game.payments?.takeIf { it.joinedCount > 0 && game.settings.buyInCents > 0 }?.let { payments ->
                        item {
                            HostPaymentsCard(
                                payments = payments,
                                filter = paymentFilter,
                                isBusy = state.isBusy,
                                onFilter = { paymentFilter = it },
                                onRemind = { viewModel.remindUnpaid() },
                            )
                        }
                    }
                    item {
                        HostEntrantsCard(
                            game = game,
                            unitWord = unitWord,
                            filter = paymentFilter,
                            isBusy = state.isBusy,
                            onAdd = { viewModel.join(it) },
                            onMarkPaid = { entryId, paid, method -> viewModel.markPaid(entryId, paid, method) },
                            onRemove = { entryToRemove = it },
                        )
                    }
                }
                tournament != null && state.hasLoaded && game == null -> {
                    item {
                        Text(
                            if (canManage) {
                                "Turn on the side game to run Skins alongside ${tournament.formatLabel ?: "this format"}."
                            } else {
                                "This tournament isn't running a skins game."
                            },
                            color = LinksideColors.TextSecondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(LinksideColors.Card)
                                .padding(16.dp),
                        )
                    }
                }
            }

            game?.skins?.let { skins ->
                item { SkinsResultsCard(skins) }
            }

            if (state.isBusy) {
                item {
                    Text("Working…", color = LinksideColors.TextSecondary)
                }
            }
            state.notice?.let { notice ->
                item {
                    Text(notice, color = LinksideColors.SuccessLabel)
                }
            }
            state.errorMessage?.let { error ->
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LinksideColors.Card)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(error, color = LinksideColors.Danger)
                        TextButton(onClick = { viewModel.load() }, enabled = !state.isBusy) {
                            Text("Try Again")
                        }
                    }
                }
            }
        }
    }

    entryToRemove?.let { entry ->
        AlertDialog(
            onDismissRequest = { entryToRemove = null },
            title = { Text("Remove this skins entry?") },
            text = {
                Text(
                    if (entry.paymentMethod == "stripe") {
                        "Their in-app buy-in will be refunded to their card."
                    } else {
                        "They'll be taken out of the skins game."
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.remove(entry.id)
                        entryToRemove = null
                    },
                ) { Text("Remove", color = LinksideColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { entryToRemove = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SkinsCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = { content() },
    )
}

@Composable
private fun SkinsSettingsCard(
    canToggle: Boolean,
    enabled: Boolean,
    holes: Int,
    buyInDollars: String,
    venmoHandle: String,
    unitWord: String,
    isBusy: Boolean,
    onEnabled: (Boolean) -> Unit,
    onHoles: (Int) -> Unit,
    onBuyIn: (String) -> Unit,
    onVenmo: (String) -> Unit,
    onSave: () -> Unit,
) {
    SkinsCard {
        Text("Game settings", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        if (canToggle) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Skins side game", color = LinksideColors.TextPrimary)
                Switch(checked = enabled, onCheckedChange = onEnabled, enabled = !isBusy)
            }
        }
        Text("Holes", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(LinksideColors.Muted.copy(alpha = 0.35f)),
        ) {
            listOf(9, 18).forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isBusy) { onHoles(option) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        if (option == holes) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (option == holes) LinksideColors.AccentLabel else LinksideColors.TextSecondary,
                    )
                    Text("$option", color = LinksideColors.TextPrimary)
                }
            }
        }
        Text("Buy-in per $unitWord", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        OutlinedTextField(
            value = buyInDollars,
            onValueChange = { onBuyIn(it.filter { ch -> ch.isDigit() || ch == '.' }) },
            prefix = { Text("$") },
            placeholder = { Text("0") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth(),
        )
        Text("Venmo", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        OutlinedTextField(
            value = venmoHandle,
            onValueChange = onVenmo,
            prefix = { Text("@") },
            placeholder = { Text("handle (optional)") },
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "9 holes uses holes 1–9, separate from shotgun starts. Leave the buy-in at 0 for a free game. Golfers pay you on Venmo/cash (you mark them paid) or by card in the app when you've connected Stripe.",
            color = LinksideColors.TextSecondary,
            style = MaterialTheme.typography.bodySmall,
        )
        PrimaryButton(
            title = if (isBusy) "Saving…" else "Save Settings",
            onClick = onSave,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MyEntryCard(
    game: SkinsGame,
    unitWord: String,
    tournamentName: String,
    isBusy: Boolean,
    onJoin: () -> Unit,
    onLeave: (SkinsEntry) -> Unit,
    onPayCard: (String) -> Unit,
    onPayVenmo: (String) -> Unit,
    onClaimPaid: (entryId: String, claimed: Boolean, method: String) -> Unit,
    venmoUrl: (String) -> String?,
) {
    SkinsCard {
        Text("Your $unitWord", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        val mine = game.myEntrant
        if (mine == null) {
            Text(
                "Register for the tournament to join the skins game.",
                color = LinksideColors.TextSecondary,
            )
            return@SkinsCard
        }
        Text(mine.name, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        val entry = mine.entries.firstOrNull()
        if (entry != null) {
            EntrantStatusText(mine, game.settings.buyInCents)
            if (game.settings.buyInCents > 0 && !mine.paid) {
                if (game.settings.payInApp) {
                    PrimaryButton(
                        title = "Pay ${skinsMoney(game.settings.buyInCents)} buy-in by card",
                        onClick = { onPayCard(entry.id) },
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                val url = venmoUrl("$tournamentName skins – ${mine.name}")
                if (url != null) {
                    TextButton(
                        onClick = { onPayVenmo(url) },
                        enabled = !isBusy,
                    ) {
                        Text("Pay on Venmo (@${game.settings.venmoHandle.orEmpty()})")
                    }
                }
                if (entry.claimedPaid == true) {
                    Text(
                        "You told the organizer you paid (${skinsMethodWord(entry.claimedMethod)}). Waiting for them to confirm.",
                        color = LinksideColors.Terracotta,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    TextButton(
                        onClick = { onClaimPaid(entry.id, false, "venmo") },
                        enabled = !isBusy,
                    ) {
                        Text("I haven't paid after all")
                    }
                } else {
                    if (!game.settings.venmoHandle.isNullOrBlank()) {
                        TextButton(
                            onClick = { onClaimPaid(entry.id, true, "venmo") },
                            enabled = !isBusy,
                        ) {
                            Text("I paid on Venmo")
                        }
                    }
                    TextButton(
                        onClick = { onClaimPaid(entry.id, true, "cash") },
                        enabled = !isBusy,
                    ) {
                        Text("I paid cash")
                    }
                }
                Text(
                    if (game.settings.payInApp) {
                        "Paying by card adds a small processing fee. Venmo or cash payments are marked paid by the organizer. Tap \"I paid\" after you send it so they know to check."
                    } else {
                        "Pay the organizer directly, then tap \"I paid\" so they know to check. They'll mark you paid."
                    },
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (!mine.paid && game.joinOpen) {
                TextButton(
                    onClick = { onLeave(entry) },
                    enabled = !isBusy,
                ) {
                    Text("Leave skins game", color = LinksideColors.Danger)
                }
            }
        } else if (game.joinOpen) {
            PrimaryButton(
                title = if (game.settings.buyInCents > 0) {
                    "Join skins game (${skinsMoney(game.settings.buyInCents)} buy-in)"
                } else {
                    "Join skins game"
                },
                onClick = onJoin,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                "Joining closed when scoring started. Ask the organizer to add you.",
                color = LinksideColors.TextSecondary,
            )
        }
    }
}

@Composable
private fun HostPaymentsCard(
    payments: SkinsPayments,
    filter: SkinsPaymentFilter,
    isBusy: Boolean,
    onFilter: (SkinsPaymentFilter) -> Unit,
    onRemind: () -> Unit,
) {
    SkinsCard {
        Text("Buy-ins", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        ResultRow("Paid", "${payments.paidCount} of ${payments.joinedCount}")
        ResultRow("Collected", skinsMoney(payments.collectedCents))
        if (payments.outstandingCents > 0) {
            ResultRow("Still out", skinsMoney(payments.outstandingCents))
        }
        if (payments.claimedCount > 0) {
            Text(
                "${payments.claimedCount} ${if (payments.claimedCount == 1) "says" else "say"} they paid. Confirm them in the list below.",
                color = LinksideColors.Terracotta,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                SkinsPaymentFilter.ALL to "All",
                SkinsPaymentFilter.UNPAID to "Unpaid",
                SkinsPaymentFilter.CLAIMED to "Says paid",
                SkinsPaymentFilter.PAID to "Paid",
            ).forEach { (option, label) ->
                FilterChip(
                    selected = option == filter,
                    onClick = { onFilter(option) },
                    enabled = !isBusy,
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LinksideColors.Accent,
                        selectedLabelColor = LinksideColors.OnGold,
                    ),
                )
            }
        }
        if (payments.unpaidCount > 0) {
            PrimaryButton(
                title = "Remind ${payments.unpaidCount} unpaid",
                onClick = onRemind,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun HostEntrantsCard(
    game: SkinsGame,
    unitWord: String,
    filter: SkinsPaymentFilter,
    isBusy: Boolean,
    onAdd: (String) -> Unit,
    onMarkPaid: (entryId: String, paid: Boolean, method: String) -> Unit,
    onRemove: (SkinsEntry) -> Unit,
) {
    SkinsCard {
        val playing = game.entrants.count { it.competing }
        val shown = skinsFilteredEntrants(game.entrants, game.settings.buyInCents, filter)
        Text(
            "Entries · $playing playing",
            fontWeight = FontWeight.SemiBold,
            color = LinksideColors.TextPrimary,
        )
        if (shown.isEmpty()) {
            Text("No one in this group.", color = LinksideColors.TextSecondary)
        }
        shown.forEach { entrant ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(entrant.name, color = LinksideColors.TextPrimary)
                    if (entrant.isTeam && entrant.memberNames.isNotEmpty()) {
                        Text(
                            entrant.memberNames.joinToString(", "),
                            color = LinksideColors.TextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    EntrantStatusText(entrant, game.settings.buyInCents)
                }
                EntrantActions(
                    entrant = entrant,
                    buyIn = game.settings.buyInCents,
                    isBusy = isBusy,
                    onAdd = { onAdd(entrant.entrantId) },
                    onMarkPaid = onMarkPaid,
                    onRemove = onRemove,
                )
            }
        }
        game.orphanEntries.forEach { entry ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Entry no longer matches a registered $unitWord", color = LinksideColors.TextPrimary)
                    Text(
                        if (entry.paid) "Paid (${entry.paymentMethod ?: "other"})" else "Unpaid",
                        color = LinksideColors.TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                TextButton(onClick = { onRemove(entry) }, enabled = !isBusy) {
                    Text("Remove", color = LinksideColors.Danger)
                }
            }
        }
        Text(
            if (game.joinOpen) {
                "Golfers can join or leave from this screen until scoring starts."
            } else {
                "Scoring has started, so only you can add or remove entries now."
            },
            color = LinksideColors.TextSecondary,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun EntrantActions(
    entrant: SkinsEntrant,
    buyIn: Int,
    isBusy: Boolean,
    onAdd: () -> Unit,
    onMarkPaid: (entryId: String, paid: Boolean, method: String) -> Unit,
    onRemove: (SkinsEntry) -> Unit,
) {
    val entry = entrant.entries.firstOrNull()
    if (entry == null) {
        TextButton(onClick = onAdd, enabled = !isBusy) { Text("Add") }
        return
    }
    var expanded by remember { mutableStateOf(false) }
    Column {
        IconButton(onClick = { expanded = true }, enabled = !isBusy) {
            Icon(Icons.Default.MoreVert, contentDescription = "Actions", tint = LinksideColors.AccentLabel)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (buyIn > 0 && entry.paymentMethod != "stripe") {
                if (entry.paid) {
                    DropdownMenuItem(
                        text = { Text("Mark unpaid") },
                        onClick = {
                            expanded = false
                            onMarkPaid(entry.id, false, "venmo")
                        },
                    )
                } else {
                    if (skinsEntrantClaimed(entrant) || entry.claimedPaid == true) {
                        val claimedMethod = entry.claimedMethod ?: "venmo"
                        val claimedWord = skinsMethodWord(claimedMethod).replaceFirstChar { it.uppercase() }
                        DropdownMenuItem(
                            text = { Text("Confirm paid · $claimedWord") },
                            onClick = {
                                expanded = false
                                onMarkPaid(entry.id, true, claimedMethod)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Didn't get it") },
                            onClick = {
                                expanded = false
                                onMarkPaid(entry.id, false, "venmo")
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Mark paid · Venmo") },
                        onClick = {
                            expanded = false
                            onMarkPaid(entry.id, true, "venmo")
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Mark paid · Cash") },
                        onClick = {
                            expanded = false
                            onMarkPaid(entry.id, true, "cash")
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Mark paid · Other") },
                        onClick = {
                            expanded = false
                            onMarkPaid(entry.id, true, "other")
                        },
                    )
                }
            }
            entrant.entries.forEach { e ->
                DropdownMenuItem(
                    text = {
                        Text(
                            if (entrant.entries.size > 1) {
                                "Remove entry (${if (e.paid) "paid" else "unpaid"})"
                            } else {
                                "Remove from skins"
                            },
                        )
                    },
                    onClick = {
                        expanded = false
                        onRemove(e)
                    },
                )
            }
        }
    }
}

@Composable
private fun EntrantStatusText(entrant: SkinsEntrant, buyInCents: Int) {
    val (label, warning) = skinsEntrantStatusLabel(entrant, buyInCents)
    val color = when {
        entrant.entries.isEmpty() -> LinksideColors.TextSecondary
        warning -> LinksideColors.Terracotta
        else -> LinksideColors.SuccessLabel
    }
    Text(label, color = color, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun SkinsResultsCard(skins: TournamentSkins) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if ((skins.buyInCents ?: 0) > 0) {
            SkinsCard {
                Text("Pot", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                ResultRow("Pot", skinsMoney(skins.potCents ?: 0))
                ResultRow("Skins won so far", "${skins.skinsAwarded ?: 0}")
                ResultRow("Value per skin", skins.skinValueCents?.let { skinsMoney(it) } ?: "—")
            }
        }
        val entrantCount = skins.entrantCount ?: skins.players.size
        if (entrantCount == 0) {
            SkinsCard {
                Text("No one is in the skins game yet.", color = LinksideColors.TextSecondary)
            }
        } else {
            SkinsCard {
                Text("Skins won", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                skins.players.forEach { player ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(player.name, color = LinksideColors.TextPrimary, modifier = Modifier.weight(1f))
                        if ((player.payoutCents ?: 0) > 0) {
                            Text(
                                skinsMoney(player.payoutCents!!),
                                color = LinksideColors.TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp),
                            )
                        }
                        Text("${player.skinsWon}", color = LinksideColors.TextPrimary)
                    }
                }
                Text(
                    "${skins.completedHoles} of ${skins.holesCount} holes decided",
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    "${skins.carryover} ${if (skins.complete) "skins unawarded" else "skins carried forward"}",
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            SkinsCard {
                Text("Hole results", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                skins.holes.forEach { hole ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Hole ${hole.hole}", color = LinksideColors.TextPrimary)
                        when (hole.status) {
                            "won" -> Text(
                                "${hole.winnerName.orEmpty()} · ${hole.skinValue ?: 0} skins",
                                color = LinksideColors.TextPrimary,
                            )
                            "carryover" -> Text(
                                "Tie · ${hole.skinValue ?: 0} carried",
                                color = LinksideColors.TextPrimary,
                            )
                            else -> Text("Pending scores", color = LinksideColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = LinksideColors.TextSecondary)
        Text(value, color = LinksideColors.TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}
