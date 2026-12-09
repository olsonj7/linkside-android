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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.FriendGroup
import com.linkside.app.data.model.NEW_CHOOSER
import com.linkside.app.data.model.PendingTournamentPayment
import com.linkside.app.data.model.TeamInvitePayload
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentGrouping
import com.linkside.app.data.model.TournamentParticipant
import com.linkside.app.data.model.TournamentProduct
import com.linkside.app.data.model.TournamentSponsor
import com.linkside.app.data.model.User
import com.linkside.app.data.model.chooserNameCollides
import com.linkside.app.data.model.filledTournamentSpots
import com.linkside.app.data.model.processingFeeCents
import com.linkside.app.data.model.resolvedChooserName
import com.linkside.app.data.model.skinsMoney
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.payments.rememberStripePaymentPresenter
import com.linkside.app.ui.teetimes.InviteGolfersSheet
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentJoinScreen(
    tournament: Tournament,
    user: User,
    products: List<TournamentProduct>,
    sponsors: List<TournamentSponsor>,
    groupParticipants: List<TournamentParticipant>,
    myParticipant: TournamentParticipant?,
    pendingPayment: PendingTournamentPayment?,
    isLoading: Boolean,
    isRegistering: Boolean,
    isWithdrawing: Boolean,
    errorMessage: String?,
    savedGolfers: List<Friend>,
    friendGroups: List<FriendGroup>,
    prefillGroupName: String?,
    onBack: () -> Unit,
    onRegister: (
        productIds: List<String>,
        teammates: List<TeamInvitePayload>,
        groupName: String?,
        teamName: String?,
        joinSkins: Boolean,
    ) -> Unit,
    onStartPayment: (
        productIds: List<String>,
        teammates: List<TeamInvitePayload>,
        groupName: String?,
        teamName: String?,
        joinSkins: Boolean,
    ) -> Unit,
    onPaymentCompleted: () -> Unit,
    onPaymentCanceled: () -> Unit,
    onPaymentFailed: (String) -> Unit,
    onWithdraw: () -> Unit,
    onInviteTeammates: (teamId: String, teammates: List<TeamInvitePayload>) -> Unit,
    onUpdateTeamName: (String) -> Unit,
    onOpenSms: (phones: List<String>, body: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ticketProducts = remember(products) { products.filter { !it.resolvedIsAddon } }
    val addonProducts = remember(products) { products.filter { it.resolvedIsAddon } }
    var selectedTicketId by remember(ticketProducts) {
        mutableStateOf(ticketProducts.firstOrNull()?.id)
    }
    var selectedAddons by remember { mutableStateOf(setOf<String>()) }
    var pendingTeammates by remember { mutableStateOf(listOf<TeamInvitePayload>()) }
    var selectedGroupName by remember { mutableStateOf("") }
    var customGroupName by remember { mutableStateOf("") }
    var selectedTeamName by remember { mutableStateOf("") }
    var customTeamName by remember { mutableStateOf("") }
    var joined by remember { mutableStateOf(false) }
    var showTeammatePicker by remember { mutableStateOf(false) }
    var showManualEntry by remember { mutableStateOf(false) }
    var showWithdrawConfirm by remember { mutableStateOf(false) }
    var editingTeamName by remember { mutableStateOf(false) }
    var teamNameDraft by remember { mutableStateOf("") }
    var joinSkins by remember { mutableStateOf(false) }

    LaunchedEffect(prefillGroupName, myParticipant?.groupName) {
        if (selectedGroupName.isEmpty() && customGroupName.isEmpty()) {
            val prefill = prefillGroupName?.trim()?.takeIf { it.isNotEmpty() }
                ?: myParticipant?.groupName?.trim()?.takeIf { it.isNotEmpty() }
            if (!prefill.isNullOrBlank()) selectedGroupName = prefill
        }
    }

    val presentPayment = rememberStripePaymentPresenter(
        onCompleted = onPaymentCompleted,
        onCanceled = onPaymentCanceled,
        onFailed = onPaymentFailed,
        allowsDelayedPaymentMethods = true,
    )
    LaunchedEffect(pendingPayment) {
        val pending = pendingPayment ?: return@LaunchedEffect
        presentPayment(pending.clientSecret, pending.publishableKey)
    }

    val selectedTicket = ticketProducts.firstOrNull { it.id == selectedTicketId }
    val selectedAddonObjects = addonProducts.filter { it.id in selectedAddons }
    val allSelectedProductIds = listOfNotNull(selectedTicketId) + selectedAddons.toList()
    val totalPriceCents = (selectedTicket?.resolvedPriceCents ?: 0) +
        selectedAddonObjects.sumOf { it.resolvedPriceCents }
    val feeCents = processingFeeCents(totalPriceCents)
    val totalWithFee = totalPriceCents + feeCents
    val allFree = totalPriceCents <= 0
    val hasTeamProduct = selectedTicket?.isTeamProduct == true
    val maxTeamSize = selectedTicket?.resolvedTeamSize ?: 2
    val requiredTeammates = (maxTeamSize - 1).coerceAtLeast(0)
    val isInvitedTeammate = myParticipant?.status == "invited" &&
        !myParticipant.teamId.isNullOrBlank() &&
        !joined
    val isAlreadyParticipating = myParticipant?.status in setOf("registered", "checked_in", "waitlist")
    val filled = filledTournamentSpots(groupParticipants, products)
    val spotsRemaining = tournament.maxPlayers?.let { (it - filled).coerceAtLeast(0) }
    val isFull = spotsRemaining == 0
    val active = groupParticipants.filter { it.status == "registered" || it.status == "checked_in" }
    val grouped = active.filter { !it.groupName.isNullOrBlank() }.groupBy { it.groupName!!.trim() }
    val existingGroups = grouped.map { it.key to it.value.size }
        .filter { it.second < TournamentGrouping.PLAYERS_PER_GROUP }
        .sortedBy { it.first }
    val allGroupNames = grouped.keys.map { it.lowercase() }.toSet()
    val teamed = active.filter { !it.teamName.isNullOrBlank() }.groupBy { it.teamName!!.trim() }
    val existingTeams = teamed.map { it.key to it.value.size }
        .filter { it.second < TournamentGrouping.PLAYERS_PER_TEAM }
        .sortedBy { it.first }
    val allTeamNames = teamed.keys.map { it.lowercase() }.toSet()
    val visibleTeams = if (hasTeamProduct) {
        existingTeams.filter { TournamentGrouping.PLAYERS_PER_TEAM - it.second >= maxTeamSize }
    } else existingTeams
    val groupName = resolvedChooserName(selectedGroupName, customGroupName, allowNew = !hasTeamProduct)
    val teamName = resolvedChooserName(selectedTeamName, customTeamName, allowNew = !hasTeamProduct)
    val groupCollides = chooserNameCollides(selectedGroupName, customGroupName, allGroupNames)
    val teamCollides = chooserNameCollides(selectedTeamName, customTeamName, allTeamNames)
    val hasSelection = ticketProducts.isEmpty() || selectedTicketId != null
    val waitlisted = myParticipant?.status == "waitlist"

    fun submitFree() {
        onRegister(allSelectedProductIds, pendingTeammates, groupName, teamName, joinSkins && tournament.hasSkins)
    }

    fun submitPaidOrFree() {
        if (tournament.paymentMode == "external" || allFree || allSelectedProductIds.isEmpty()) {
            submitFree()
        } else {
            onStartPayment(
                allSelectedProductIds,
                pendingTeammates,
                groupName,
                teamName,
                joinSkins && tournament.hasSkins,
            )
        }
    }

    LaunchedEffect(myParticipant?.status) {
        if (myParticipant?.status == "registered" || myParticipant?.status == "checked_in") {
            joined = true
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Join Tournament", onBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = LinksideColors.Gold)
                    Text(tournament.name, fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
                    Text(tournament.courseName, color = LinksideColors.TextSecondary)
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clipCard()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    InfoRow(Icons.Default.CalendarMonth, "Date", tournament.formattedDate())
                    HorizontalDivider()
                    InfoRow(Icons.Default.Flag, "Format", tournament.formatLabel ?: "Stroke Play")
                    HorizontalDivider()
                    InfoRow(Icons.Default.Person, "Handicap", tournament.handicapLabel ?: "No Handicap")
                    tournament.maxPlayers?.let { max ->
                        HorizontalDivider()
                        val remaining = (max - filled).coerceAtLeast(0)
                        InfoRow(
                            Icons.Default.Groups,
                            "Field",
                            if (remaining == 0) "Full" else "$remaining of $max spots left",
                        )
                    }
                }
            }
            if (sponsors.isNotEmpty()) {
                item { TournamentSponsorStrip(sponsors) }
            }
            tournament.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                item {
                    Text(
                        notes,
                        color = LinksideColors.TextSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clipCard()
                            .padding(16.dp),
                    )
                }
            }

            val canEditJoin = tournament.isOpen && !isInvitedTeammate && !isAlreadyParticipating && !joined
            if (canEditJoin && products.isNotEmpty()) {
                item {
                    ProductSection(
                        ticketProducts = ticketProducts,
                        addonProducts = addonProducts,
                        selectedTicketId = selectedTicketId,
                        selectedAddons = selectedAddons,
                        showTotal = tournament.paymentMode != "external",
                        totalDisplay = if (totalPriceCents <= 0) "Free" else String.format("$%.2f", totalPriceCents / 100.0),
                        onSelectTicket = { selectedTicketId = it },
                        onToggleAddon = { id ->
                            selectedAddons = if (id in selectedAddons) selectedAddons - id else selectedAddons + id
                        },
                    )
                }
            }
            if (canEditJoin) {
                item {
                    NameChooser(
                        title = "PLAYING GROUP",
                        noPrefDetail = "The organizer will assign groups",
                        existing = existingGroups,
                        capacity = TournamentGrouping.PLAYERS_PER_GROUP,
                        selected = selectedGroupName,
                        customText = customGroupName,
                        newLabel = "Create a new group",
                        newPlaceholder = "e.g. Toyota, Bogey Bros…",
                        allowNew = !hasTeamProduct,
                        collides = groupCollides,
                        footer = if (hasTeamProduct) {
                            "Optionally join an existing group to play near other carts. The organizer can always re-assign."
                        } else {
                            "An optional label (often a sponsor) that keeps related teams together on the course. The organizer can always re-assign."
                        },
                        onSelect = { selectedGroupName = it; if (it != NEW_CHOOSER) customGroupName = "" },
                        onCustomChange = { customGroupName = it },
                    )
                }
                item {
                    NameChooser(
                        title = "TEAM",
                        noPrefDetail = if (hasTeamProduct) "Play as your own team" else "The organizer will assign teams",
                        existing = visibleTeams,
                        capacity = TournamentGrouping.PLAYERS_PER_TEAM,
                        selected = selectedTeamName,
                        customText = customTeamName,
                        newLabel = "Create a new team",
                        newPlaceholder = "e.g. The Eagles, Cart 7 Crew…",
                        allowNew = !hasTeamProduct,
                        collides = teamCollides,
                        footer = if (hasTeamProduct) {
                            "Optionally pair your $maxTeamSize-player cart with an existing team that has open seats (a team holds ${TournamentGrouping.PLAYERS_PER_TEAM}). The organizer can always re-assign."
                        } else {
                            "Pick a team to play with (up to ${TournamentGrouping.PLAYERS_PER_TEAM} golfers) or start your own. The organizer can always re-assign."
                        },
                        onSelect = { selectedTeamName = it; if (it != NEW_CHOOSER) customTeamName = "" },
                        onCustomChange = { customTeamName = it },
                    )
                }
            }
            if (canEditJoin && hasTeamProduct) {
                item {
                    TeammateSection(
                        pending = pendingTeammates,
                        required = requiredTeammates,
                        onRemove = { pendingTeammates = pendingTeammates.toMutableList().also { list -> list.removeAt(it) } },
                        onPickGolfers = { showTeammatePicker = true },
                        onAddManual = { showManualEntry = true },
                    )
                }
            }
            if (canEditJoin && tournament.hasSkins) {
                item {
                    SkinsOptInToggle(
                        tournament = tournament,
                        joinSkins = joinSkins,
                        onJoinSkinsChange = { joinSkins = it },
                    )
                }
            }

            item {
                when {
                    joined && !waitlisted -> RegisteredConfirmation(
                        tournament = tournament,
                        participant = myParticipant,
                        joinedSkins = joinSkins && tournament.hasSkins,
                        pendingTeammatesEmpty = pendingTeammates.isEmpty(),
                        editingTeamName = editingTeamName,
                        teamNameDraft = teamNameDraft,
                        onEditTeamName = {
                            teamNameDraft = myParticipant?.teamName.orEmpty()
                            editingTeamName = true
                        },
                        onTeamNameDraftChange = { teamNameDraft = it },
                        onSaveTeamName = {
                            onUpdateTeamName(teamNameDraft.trim())
                            editingTeamName = false
                        },
                        onInviteTeammates = { showTeammatePicker = true },
                        onDone = onBack,
                    )
                    isInvitedTeammate && tournament.isOpen -> InvitedTeammateConfirm(
                        isRegistering = isRegistering,
                        onConfirm = {
                            onRegister(emptyList(), emptyList(), groupName, teamName, joinSkins && tournament.hasSkins)
                        },
                    )
                    isAlreadyParticipating || myParticipant?.status == "withdrawn" -> ExistingParticipantBanner(
                        participant = myParticipant!!,
                        tournamentName = tournament.name,
                        isWithdrawing = isWithdrawing,
                        onWithdraw = { showWithdrawConfirm = true },
                    )
                    tournament.status == "draft" -> StatusMessage("This tournament isn't open for registration yet.")
                    tournament.status == "in_progress" -> StatusMessage("This tournament is already underway.")
                    tournament.status == "complete" -> StatusMessage("This tournament has concluded.")
                    tournament.isOpen && isFull && !isAlreadyParticipating -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatusMessage("All spots are taken. Join the waitlist — you'll be notified if a spot opens up.")
                            PrimaryButton(
                                title = if (isRegistering) "Joining…" else "Join Waitlist",
                                onClick = { submitFree() },
                                enabled = !isLoading && !isRegistering,
                            )
                        }
                    }
                    tournament.isOpen && hasSelection -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (tournament.paymentMode != "external" && !allFree && allSelectedProductIds.isNotEmpty()) {
                                OrderSummary(
                                    ticket = selectedTicket,
                                    addons = selectedAddonObjects,
                                    feeCents = feeCents,
                                    totalWithFee = totalWithFee,
                                )
                            }
                            val title = when {
                                isRegistering -> "Processing…"
                                tournament.paymentMode == "external" || allFree || allSelectedProductIds.isEmpty() -> "Register Now"
                                else -> "Pay ${String.format("$%.2f", totalWithFee / 100.0)} & Register"
                            }
                            PrimaryButton(
                                title = title,
                                onClick = { submitPaidOrFree() },
                                enabled = !isLoading && !isRegistering && !groupCollides && !teamCollides,
                            )
                            if (tournament.paymentMode == "external" && (tournament.entryFee ?: 0.0) > 0) {
                                Text(
                                    "The organizer will collect payment separately (e.g. cash, Venmo).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LinksideColors.TextSecondary,
                                )
                            }
                        }
                    }
                    tournament.isOpen -> {
                        Text(
                            "Select a ticket above to continue.",
                            color = LinksideColors.TextSecondary,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            if (!errorMessage.isNullOrBlank()) {
                item {
                    Text(errorMessage, color = LinksideColors.Danger, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (showTeammatePicker) {
        var selectedPhones by remember {
            mutableStateOf(pendingTeammates.mapNotNull { it.phone }.toSet())
        }
        InviteGolfersSheet(
            groups = friendGroups,
            savedGolfers = savedGolfers,
            selectedPhones = selectedPhones,
            onSelectionChange = { selectedPhones = it },
            onDismiss = {
                pendingTeammates = savedGolfers
                    .filter { it.phone in selectedPhones }
                    .take(requiredTeammates)
                    .map { TeamInvitePayload(name = it.fullName, phone = it.phone) }
                myParticipant?.teamId?.takeIf { joined }?.let { teamId ->
                    onInviteTeammates(teamId, pendingTeammates)
                }
                showTeammatePicker = false
            },
        )
    }

    if (showManualEntry) {
        ManualTeammateDialog(
            onDismiss = { showManualEntry = false },
            onAdd = { payload ->
                if (pendingTeammates.size < requiredTeammates) {
                    pendingTeammates = pendingTeammates + payload
                }
                showManualEntry = false
            },
        )
    }

    if (showWithdrawConfirm) {
        AlertDialog(
            onDismissRequest = { showWithdrawConfirm = false },
            title = {
                Text(if (waitlisted) "Leave the waitlist?" else "Withdraw from tournament?")
            },
            text = {
                Text(
                    if (waitlisted) {
                        "You will be removed from the waitlist."
                    } else {
                        "You will be removed from the participant list. Paid registrations are not automatically refunded — contact the organizer."
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = { showWithdrawConfirm = false; onWithdraw() }) {
                    Text(if (waitlisted) "Leave Waitlist" else "Withdraw", color = LinksideColors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, contentDescription = null, tint = LinksideColors.AccentLabel)
        Text(label, color = LinksideColors.TextSecondary, modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.Medium, color = LinksideColors.TextPrimary)
    }
}

@Composable
private fun ProductSection(
    ticketProducts: List<TournamentProduct>,
    addonProducts: List<TournamentProduct>,
    selectedTicketId: String?,
    selectedAddons: Set<String>,
    showTotal: Boolean,
    totalDisplay: String,
    onSelectTicket: (String) -> Unit,
    onToggleAddon: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (ticketProducts.isNotEmpty()) {
            Text("ENTRY", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextSecondary)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clipCard(),
            ) {
                ticketProducts.forEachIndexed { idx, product ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTicket(product.id) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RadioButton(selected = selectedTicketId == product.id, onClick = { onSelectTicket(product.id) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.Medium, color = LinksideColors.TextPrimary)
                            product.description?.takeIf { it.isNotBlank() }?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                            }
                        }
                        Text(
                            product.priceDisplay,
                            fontWeight = FontWeight.SemiBold,
                            color = if (product.isFree) LinksideColors.AccentLabel else LinksideColors.TextPrimary,
                        )
                    }
                    if (idx < ticketProducts.lastIndex) HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
                }
            }
        }
        if (addonProducts.isNotEmpty()) {
            Text("ADD-ONS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextSecondary)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clipCard(),
            ) {
                addonProducts.forEachIndexed { idx, product ->
                    val selected = product.id in selectedAddons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleAddon(product.id) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(if (selected) "☑" else "☐", color = if (selected) LinksideColors.AccentLabel else LinksideColors.TextSecondary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.Medium, color = LinksideColors.TextPrimary)
                            product.description?.takeIf { it.isNotBlank() }?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                            }
                        }
                        Text(product.priceDisplay, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                    }
                    if (idx < addonProducts.lastIndex) HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
                }
            }
        }
        if (showTotal && (selectedTicketId != null || selectedAddons.isNotEmpty())) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total", color = LinksideColors.TextSecondary)
                Text(totalDisplay, fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NameChooser(
    title: String,
    noPrefDetail: String,
    existing: List<Pair<String, Int>>,
    capacity: Int,
    selected: String,
    customText: String,
    newLabel: String,
    newPlaceholder: String,
    allowNew: Boolean,
    collides: Boolean,
    footer: String,
    onSelect: (String) -> Unit,
    onCustomChange: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val isNew = selected == NEW_CHOOSER
    val currentLabel = when {
        isNew -> newLabel
        selected.isEmpty() -> "No preference"
        else -> selected
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextSecondary)
            Text(
                "OPTIONAL",
                style = MaterialTheme.typography.labelSmall,
                color = LinksideColors.TextSecondary,
                modifier = Modifier
                    .clipCard()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = currentLabel,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                supportingText = { if (selected.isEmpty() && !isNew) Text(noPrefDetail) },
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(text = { Text("No preference") }, onClick = { onSelect(""); expanded = false })
                existing.forEach { (name, count) ->
                    val left = capacity - count
                    DropdownMenuItem(
                        text = { Text("$name — $left spot${if (left == 1) "" else "s"} left") },
                        onClick = { onSelect(name); expanded = false },
                    )
                }
                if (allowNew) {
                    DropdownMenuItem(text = { Text(newLabel) }, onClick = { onSelect(NEW_CHOOSER); expanded = false })
                }
            }
        }
        if (isNew) {
            OutlinedTextField(
                value = customText,
                onValueChange = onCustomChange,
                placeholder = { Text(newPlaceholder) },
                modifier = Modifier.fillMaxWidth(),
                isError = collides,
                supportingText = if (collides) {
                    { Text("“${customText.trim()}” already exists. Pick it from the dropdown above to join, or choose a different name.") }
                } else null,
            )
        }
        Text(footer, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
    }
}

@Composable
private fun TeammateSection(
    pending: List<TeamInvitePayload>,
    required: Int,
    onRemove: (Int) -> Unit,
    onPickGolfers: () -> Unit,
    onAddManual: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "TEAMMATES (${pending.size}/$required)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.TextSecondary,
            )
            if (pending.size < required) {
                val left = required - pending.size
                Text("$left spot${if (left == 1) "" else "s"} left", style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
            }
        }
        if (pending.isNotEmpty()) {
            Column(Modifier.fillMaxWidth().clipCard()) {
                pending.forEachIndexed { idx, tm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = LinksideColors.AccentLabel)
                        Text(tm.name, modifier = Modifier.weight(1f).padding(start = 10.dp), fontWeight = FontWeight.Medium, color = LinksideColors.TextPrimary)
                        IconButton(onClick = { onRemove(idx) }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = LinksideColors.TextSecondary)
                        }
                    }
                    if (idx < pending.lastIndex) HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
                }
            }
        }
        if (pending.size < required) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextButton(onClick = onPickGolfers, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Text("From My Golfers", modifier = Modifier.padding(start = 6.dp))
                }
                TextButton(onClick = onAddManual, modifier = Modifier.weight(1f)) {
                    Text("Add Manually")
                }
            }
        }
    }
}

@Composable
private fun OrderSummary(
    ticket: TournamentProduct?,
    addons: List<TournamentProduct>,
    feeCents: Int,
    totalWithFee: Int,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clipCard()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ticket?.let {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(it.name, color = LinksideColors.TextPrimary)
                Text(String.format("$%.2f", it.resolvedPriceCents / 100.0), color = LinksideColors.TextPrimary)
            }
        }
        addons.forEach { addon ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(addon.name, color = LinksideColors.TextPrimary)
                Text(String.format("$%.2f", addon.resolvedPriceCents / 100.0), color = LinksideColors.TextPrimary)
            }
        }
        HorizontalDivider()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Processing fee", style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
            Text(String.format("$%.2f", feeCents / 100.0), style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Total", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            Text(String.format("$%.2f", totalWithFee / 100.0), fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        }
    }
    Text(
        "A processing fee is added to all online registrations.",
        style = MaterialTheme.typography.labelSmall,
        color = LinksideColors.TextTertiary,
    )
}

@Composable
private fun InvitedTeammateConfirm(isRegistering: Boolean, onConfirm: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clipCard()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("You're on a team", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            Text(
                "Your team captain already covered your entry. Just confirm your spot — no payment needed.",
                style = MaterialTheme.typography.bodySmall,
                color = LinksideColors.TextSecondary,
            )
        }
        PrimaryButton(
            title = if (isRegistering) "Confirming…" else "Confirm My Spot",
            onClick = onConfirm,
            enabled = !isRegistering,
        )
    }
}

@Composable
private fun ExistingParticipantBanner(
    participant: TournamentParticipant,
    tournamentName: String,
    isWithdrawing: Boolean,
    onWithdraw: () -> Unit,
) {
    val title = when (participant.status) {
        "waitlist" -> "You're on the waitlist"
        "checked_in" -> "Checked in"
        "withdrawn" -> "Withdrawn"
        "invited" -> "You've been invited"
        else -> "You're registered!"
    }
    val subtitle = when (participant.status) {
        "waitlist" -> "You'll be notified if a spot opens up."
        "checked_in" -> "See you on the course!"
        "withdrawn" -> "You have withdrawn from this tournament."
        "invited" -> "Register below to confirm your spot at $tournamentName."
        else -> "Your spot at $tournamentName is confirmed."
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clipCard()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(title, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
        }
        if (participant.status in setOf("registered", "waitlist", "invited", "not_invited")) {
            androidx.compose.material3.OutlinedButton(
                onClick = onWithdraw,
                enabled = !isWithdrawing,
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = LinksideColors.Danger),
            ) {
                Text(
                    when {
                        isWithdrawing -> "Withdrawing…"
                        participant.status == "waitlist" -> "Leave Waitlist"
                        else -> "Withdraw"
                    },
                )
            }
        }
    }
}

@Composable
private fun SkinsOptInToggle(
    tournament: Tournament,
    joinSkins: Boolean,
    onJoinSkinsChange: (Boolean) -> Unit,
) {
    val buyIn = tournament.skinsBuyInCents ?: 0
    val unit = if (tournament.format == "scramble") " per team" else ""
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clipCard()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (buyIn > 0) {
                    "Join the skins game (${skinsMoney(buyIn)}$unit)"
                } else {
                    "Join the skins game"
                },
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Switch(checked = joinSkins, onCheckedChange = onJoinSkinsChange)
        }
        Text(
            if (buyIn > 0) {
                "Each hole is worth a skin; ties carry over. The buy-in is paid separately to the organizer (Venmo, cash or card in the app)."
            } else {
                "Each hole is worth a skin; ties carry over. Free to join."
            },
            color = LinksideColors.TextSecondary,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun RegisteredConfirmation(
    tournament: Tournament,
    participant: TournamentParticipant?,
    joinedSkins: Boolean,
    pendingTeammatesEmpty: Boolean,
    editingTeamName: Boolean,
    teamNameDraft: String,
    onEditTeamName: () -> Unit,
    onTeamNameDraftChange: (String) -> Unit,
    onSaveTeamName: () -> Unit,
    onInviteTeammates: () -> Unit,
    onDone: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clipCard()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LinksideColors.AccentLabel)
        Text("You're in!", fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
        Text(
            "You've registered for ${tournament.name}. The organizer will be in touch.",
            color = LinksideColors.TextSecondary,
            style = MaterialTheme.typography.bodyMedium,
        )
        if (joinedSkins && (tournament.skinsBuyInCents ?: 0) > 0) {
            Text(
                "You're signed up for the skins game. Pay the buy-in from Skins on the tournament page; you play once it's paid.",
                color = LinksideColors.TextSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (!participant?.teamId.isNullOrBlank() && !participant?.teamName.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(LinksideColors.Muted.copy(alpha = 0.4f))
                    .padding(12.dp),
            ) {
                if (editingTeamName) {
                    OutlinedTextField(
                        value = teamNameDraft,
                        onValueChange = onTeamNameDraftChange,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            TextButton(onClick = onSaveTeamName) { Text("Save") }
                        },
                    )
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(participant?.teamName.orEmpty(), fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary, modifier = Modifier.weight(1f))
                        TextButton(onClick = onEditTeamName) { Text("Rename") }
                    }
                }
            }
        }
        if (!participant?.teamId.isNullOrBlank() && pendingTeammatesEmpty) {
            PrimaryButton(title = "Invite Teammates", onClick = onInviteTeammates)
        }
        TextButton(onClick = onDone) { Text("Done") }
    }
}

@Composable
private fun StatusMessage(message: String) {
    Text(
        message,
        color = LinksideColors.TextSecondary,
        modifier = Modifier
            .fillMaxWidth()
            .clipCard()
            .padding(16.dp),
    )
}

@Composable
private fun ManualTeammateDialog(
    onDismiss: () -> Unit,
    onAdd: (TeamInvitePayload) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add teammate") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty()) onAdd(TeamInvitePayload(name = trimmed, phone = phone.trim().ifEmpty { null }))
                },
                enabled = name.trim().isNotEmpty(),
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun Modifier.clipCard(): Modifier =
    this
        .clip(RoundedCornerShape(14.dp))
        .background(LinksideColors.Card)
