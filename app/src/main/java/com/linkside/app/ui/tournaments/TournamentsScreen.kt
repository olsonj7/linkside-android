package com.linkside.app.ui.tournaments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.linkside.app.data.api.PhoneUtils
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.SKINS_SIDE_GAME_FORMATS
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentAnnouncement
import com.linkside.app.data.model.TournamentParticipant
import com.linkside.app.data.model.TournamentPrizeHole
import com.linkside.app.data.model.TournamentProduct
import com.linkside.app.data.model.TournamentSponsor
import com.linkside.app.data.model.filledTournamentSpots
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentsScreen(
    upcoming: List<Tournament>,
    recent: List<Tournament>,
    isLoading: Boolean,
    onBack: (() -> Unit)? = null,
    onCreate: (() -> Unit)? = null,
    onTournamentClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tournaments = upcoming + recent
    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = "Tournaments",
                onBack = onBack,
                actions = {
                    if (onCreate != null) {
                        androidx.compose.material3.IconButton(onClick = onCreate) {
                            Icon(Icons.Default.Add, contentDescription = "New tournament", tint = LinksideColors.AccentLabel)
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (tournaments.isEmpty() && !isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = LinksideColors.AccentLabel)
                Text(
                    "No open tournaments",
                    fontWeight = FontWeight.SemiBold,
                    color = LinksideColors.TextPrimary,
                    modifier = Modifier.padding(top = 12.dp),
                )
                Text(
                    "When a tournament opens for registration, it’ll show up here.",
                    color = LinksideColors.TextSecondary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (upcoming.isNotEmpty()) {
                    item {
                        Text("Upcoming", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextSecondary)
                    }
                    items(upcoming, key = { it.id }) { tournament ->
                        TournamentListRow(tournament, onTournamentClick)
                    }
                }
                if (recent.isNotEmpty()) {
                    item {
                        Text(
                            "Recent",
                            fontWeight = FontWeight.SemiBold,
                            color = LinksideColors.TextSecondary,
                            modifier = Modifier.padding(top = if (upcoming.isEmpty()) 0.dp else 8.dp),
                        )
                    }
                    items(recent, key = { "r_${it.id}" }) { tournament ->
                        TournamentListRow(tournament, onTournamentClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun TournamentListRow(tournament: Tournament, onTournamentClick: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .clickable { onTournamentClick(tournament.id) }
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = LinksideColors.AccentLabel)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(tournament.name, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            Text(tournament.courseName, color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
            Text(tournament.formattedDate(), color = LinksideColors.TextTertiary, style = MaterialTheme.typography.labelSmall)
            val extra = listOfNotNull(
                tournament.status.takeIf { it == "draft" }?.let { "Draft" },
                tournament.myParticipantStatusLabel,
            ).joinToString(" · ")
            if (extra.isNotBlank()) {
                Text(extra, color = LinksideColors.AccentLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = LinksideColors.TextSecondary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentDetailScreen(
    tournament: Tournament,
    participants: List<TournamentParticipant>,
    products: List<TournamentProduct> = emptyList(),
    sponsors: List<TournamentSponsor> = emptyList(),
    prizeHoles: List<TournamentPrizeHole> = emptyList(),
    announcements: List<TournamentAnnouncement> = emptyList(),
    currentUserId: String,
    user: com.linkside.app.data.model.User,
    savedGolfers: List<Friend> = emptyList(),
    isLoading: Boolean,
    isWithdrawing: Boolean,
    onBack: () -> Unit,
    onJoin: () -> Unit,
    onMyTeam: () -> Unit,
    onWithdraw: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onManageProducts: (() -> Unit)? = null,
    onManageParticipants: (() -> Unit)? = null,
    onPlayerTracking: (() -> Unit)? = null,
    onCheckIn: (() -> Unit)? = null,
    onManageSponsors: (() -> Unit)? = null,
    onManagePrizeHoles: (() -> Unit)? = null,
    onManageGroups: (() -> Unit)? = null,
    onCartSigns: (() -> Unit)? = null,
    onSkins: (() -> Unit)? = null,
    onPostAnnouncement: (() -> Unit)? = null,
    onConnectStripe: (() -> Unit)? = null,
    onCancelTournament: (() -> Unit)? = null,
    stripeConnected: Boolean? = null,
    isOnboarding: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val me = participants.firstOrNull { it.userId == currentUserId }
    val myStatus = me?.status ?: tournament.myParticipantStatus
    val isRegistered = myStatus in setOf("registered", "checked_in", "waitlist")
    val isWithdrawn = myStatus == "withdrawn"
    val canRegister = tournament.isOpen && !isRegistered
    val filled = filledTournamentSpots(participants, products)
    val golferPhones = remember(savedGolfers) {
        savedGolfers.map { PhoneUtils.normalizePhone(it.phone) }.filter { it.isNotBlank() }.toSet()
    }
    val knownGolfers = participants.filter { p ->
        (p.status == "registered" || p.status == "checked_in") &&
            p.userId != currentUserId &&
            !p.phone.isNullOrBlank() &&
            PhoneUtils.normalizePhone(p.phone) in golferPhones
    }
    var showWithdrawConfirm by remember { mutableStateOf(false) }
    var showCancelConfirm by remember { mutableStateOf(false) }
    val isCreator = tournament.isCreator(currentUserId)

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = tournament.name,
                onBack = onBack,
                actions = {
                    if (isCreator && onEdit != null) {
                        androidx.compose.material3.IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = LinksideColors.AccentLabel)
                        }
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(LinksideColors.Card)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(tournament.courseName, color = LinksideColors.TextSecondary)
                    Text(tournament.formattedDate(), fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                    tournament.formatLabel?.let { format ->
                        Text(text = "Format: $format", color = LinksideColors.TextSecondary)
                    }
                    tournament.handicapLabel?.let { handicap ->
                        Text(text = handicap, color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    tournament.entryFee?.let {
                        Text("Entry $${it.toInt()}", color = LinksideColors.AccentLabel)
                    }
                    tournament.notes?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item { TournamentWeatherCard(tournament = tournament, isSilver = user.isSilver) }
            if (onSkins != null && (tournament.hasSkins || (isCreator && tournament.format in SKINS_SIDE_GAME_FORMATS))) {
                item {
                    HostNavRow(
                        icon = Icons.Default.EmojiEvents,
                        title = "Skins",
                        subtitle = when {
                            tournament.hasSkins && (tournament.skinsBuyInCents ?: 0) > 0 ->
                                "Buy-in $${"%.2f".format((tournament.skinsBuyInCents ?: 0) / 100.0)}"
                            tournament.hasSkins -> "Gross skins · join & results"
                            else -> "Optional side game for this event"
                        },
                        onClick = onSkins,
                    )
                }
            }
            if (isCreator) {
                if (onManageProducts != null) {
                    item {
                        HostNavRow(
                            icon = Icons.Default.ConfirmationNumber,
                            title = "Manage Ticket Types & Prices",
                            subtitle = "Set entry fees, add-ons, and team options",
                            onClick = onManageProducts,
                        )
                    }
                }
                if (onManageParticipants != null) {
                    item {
                        val invitedCount = participants.count { it.status == "invited" }
                        val maxStr = tournament.maxPlayers?.let { " / $it" }.orEmpty()
                        HostNavRow(
                            icon = Icons.Default.Groups,
                            title = "Manage Golfers",
                            subtitle = "$filled$maxStr registered · $invitedCount invited",
                            onClick = onManageParticipants,
                        )
                    }
                }
                if (onPlayerTracking != null) {
                    item {
                        HostNavRow(
                            icon = Icons.Default.ListAlt,
                            title = "Player Tracking",
                            subtitle = "Filter by payment, teams & open slots",
                            onClick = onPlayerTracking,
                        )
                    }
                }
                if (onCheckIn != null) {
                    item {
                        val checkedIn = participants.count { it.status == "checked_in" }
                        val registered = participants.count { it.status == "registered" || it.status == "checked_in" }
                        HostNavRow(
                            icon = Icons.Default.CheckCircle,
                            title = "Check In Golfers",
                            subtitle = "$checkedIn of $registered checked in",
                            onClick = onCheckIn,
                        )
                    }
                }
                if (onManageSponsors != null) {
                    item {
                        HostNavRow(
                            icon = Icons.Default.Star,
                            title = "Manage Sponsors",
                            subtitle = if (sponsors.isEmpty()) "No sponsors yet" else "${sponsors.size} sponsor${if (sponsors.size == 1) "" else "s"}",
                            onClick = onManageSponsors,
                        )
                    }
                }
                if (onManagePrizeHoles != null) {
                    item {
                        HostNavRow(
                            icon = Icons.Default.CardGiftcard,
                            title = "Prize Holes",
                            subtitle = if (prizeHoles.isEmpty()) "No prize holes set" else "${prizeHoles.size} prize hole${if (prizeHoles.size == 1) "" else "s"}",
                            onClick = onManagePrizeHoles,
                        )
                    }
                }
                if (onManageGroups != null) {
                    item {
                        val assigned = participants.filter { it.status == "registered" || it.status == "checked_in" }
                        val withTeam = assigned.count { !it.teamId.isNullOrBlank() }
                        HostNavRow(
                            icon = Icons.Default.Groups,
                            title = "Teams & Carts",
                            subtitle = when {
                                assigned.isEmpty() -> "No registered players yet"
                                withTeam == 0 -> "Not yet assigned"
                                else -> "$withTeam/${assigned.size} on teams"
                            },
                            onClick = onManageGroups,
                        )
                    }
                }
                if (onCartSigns != null) {
                    item {
                        HostNavRow(
                            icon = Icons.Default.Print,
                            title = "Cart Signs",
                            subtitle = "Printable name signs for each cart",
                            onClick = onCartSigns,
                        )
                    }
                }
                if (tournament.paymentMode != "external" && onConnectStripe != null) {
                    item {
                        if (stripeConnected == true) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(LinksideColors.Success.copy(alpha = 0.12f))
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LinksideColors.Success)
                                Column {
                                    Text("Stripe Payments Active", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                                    Text("Golfers can pay to register for this tournament.", style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                                }
                            }
                        } else if (stripeConnected == false) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(androidx.compose.ui.graphics.Color(0xFF5C47D9))
                                    .clickable(onClick = onConnectStripe)
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.CreditCard, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Connect Stripe to Accept Payments", fontWeight = FontWeight.SemiBold, color = androidx.compose.ui.graphics.Color.White)
                                    Text(
                                        if (isOnboarding) "Opening…" else "Required before golfers can pay to register.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(LinksideColors.Card)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Groups, contentDescription = null, tint = LinksideColors.AccentLabel)
                    val maxStr = tournament.maxPlayers?.let { " / $it" }.orEmpty()
                    Text("$filled$maxStr registered", color = LinksideColors.TextSecondary)
                }
            }
            if (sponsors.isNotEmpty()) {
                item { TournamentSponsorStrip(sponsors) }
            }
            if (prizeHoles.isNotEmpty()) {
                item { TournamentPrizeHolesCard(prizeHoles) }
            }
            if (isRegistered) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(LinksideColors.AccentLabel.copy(alpha = 0.15f))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LinksideColors.AccentLabel)
                        Text(registeredLabel(myStatus), fontWeight = FontWeight.SemiBold, color = LinksideColors.AccentLabel)
                    }
                }
                if (me != null && me.hasAssignment) {
                    item { AssignmentCard(me) }
                }
                if (knownGolfers.isNotEmpty()) {
                    item { KnownGolfersCard(knownGolfers) }
                }
                if (me?.teamId != null) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(LinksideColors.Card)
                                .clickable { onMyTeam() }
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Groups, contentDescription = null, tint = LinksideColors.AccentLabel)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("My Team", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                                Text(
                                    me.teamName?.takeIf { it.isNotBlank() } ?: "View members & add teammates",
                                    color = LinksideColors.TextSecondary,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = LinksideColors.TextSecondary)
                        }
                    }
                }
                if (tournament.isOpen) {
                    item {
                        OutlinedButton(
                            onClick = { showWithdrawConfirm = true },
                            enabled = !isLoading && !isWithdrawing,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = LinksideColors.Danger),
                        ) {
                            Text(if (isWithdrawing) "Withdrawing…" else "Withdraw")
                        }
                    }
                }
            } else if (isWithdrawn) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("You’ve withdrawn from this tournament.", color = LinksideColors.TextSecondary)
                        if (tournament.isOpen) {
                            PrimaryButton(
                                title = "Register again",
                                onClick = onJoin,
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            } else if (canRegister) {
                item {
                    PrimaryButton(
                        title = "Register",
                        onClick = onJoin,
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (announcements.isNotEmpty() || (isCreator && onPostAnnouncement != null)) {
                item {
                    TournamentAnnouncementsCard(
                        announcements = announcements,
                        onPost = if (isCreator) onPostAnnouncement else null,
                    )
                }
            }
            val start = tournament.parsedInstant()
            if (start != null && start.isAfter(java.time.Instant.now())) {
                item {
                    com.linkside.app.ui.components.CalendarAndDirectionsButtons(
                        user = user,
                        title = "🏆 ${tournament.name}",
                        startMillis = start.toEpochMilli(),
                        location = tournament.courseName,
                        notes = tournament.notes?.takeIf { it.isNotBlank() },
                        showDirections = false,
                    )
                }
            }
            if (isCreator && onCancelTournament != null) {
                item {
                    TextButton(onClick = { showCancelConfirm = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancel Tournament", color = LinksideColors.Danger)
                    }
                }
            }
        }
    }

    if (showWithdrawConfirm) {
        AlertDialog(
            onDismissRequest = { showWithdrawConfirm = false },
            title = { Text("Are you sure you want to withdraw?") },
            text = {
                Text(
                    if (tournament.isOpen) {
                        "You can re-register later while the tournament is still open."
                    } else {
                        "You’ll be removed from this tournament."
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = { showWithdrawConfirm = false; onWithdraw() }) {
                    Text("Withdraw", color = LinksideColors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawConfirm = false }) { Text("Cancel") }
            },
        )
    }
    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            title = { Text("Cancel Tournament") },
            text = { Text("This will permanently delete the tournament and notify participants.") },
            confirmButton = {
                TextButton(onClick = { showCancelConfirm = false; onCancelTournament?.invoke() }) {
                    Text("Cancel Tournament", color = LinksideColors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirm = false }) { Text("Keep") }
            },
        )
    }
}

@Composable
private fun HostNavRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = LinksideColors.AccentLabel)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            Text(subtitle, color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = LinksideColors.TextSecondary)
    }
}

@Composable
private fun KnownGolfersCard(golfers: List<TournamentParticipant>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            "YOUR GOLFERS PLAYING",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = LinksideColors.TextSecondary,
        )
        golfers.forEach { player ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(LinksideColors.Accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        player.name.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = LinksideColors.AccentLabel,
                    )
                }
                Text(player.name, modifier = Modifier.weight(1f), color = LinksideColors.TextPrimary)
                Text(
                    if (player.status == "checked_in") "Checked In" else "Registered",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = LinksideColors.AccentLabel,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssignmentCard(me: TournamentParticipant) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            "YOUR ASSIGNMENT",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = LinksideColors.TextSecondary,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            me.teamName?.takeIf { it.isNotBlank() }?.let { AssignmentPill("Team", it) }
            me.groupName?.takeIf { it.isNotBlank() }?.let { AssignmentPill("Group", it) }
            me.startingHole?.let { AssignmentPill("Starting hole", "Hole $it") }
            me.cartNumber?.let { AssignmentPill("Cart", "Cart $it") }
            me.tee?.takeIf { it.isNotBlank() }?.let { AssignmentPill("Tee", it) }
        }
    }
}

@Composable
private fun AssignmentPill(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(LinksideColors.AccentLabel.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
        Text(value, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
    }
}

/** Consumed by tournament join when a `?group=` deep link opened the tournament. */
object TournamentJoinPrefill {
    var groupName: String? = null
}

private fun registeredLabel(status: String?): String = when (status) {
    "waitlist" -> "You’re on the waitlist"
    "checked_in" -> "You’re checked in"
    else -> "You’re registered"
}
