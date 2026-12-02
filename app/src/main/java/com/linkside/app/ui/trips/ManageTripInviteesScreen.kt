package com.linkside.app.ui.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.linkside.app.data.api.PhoneUtils
import com.linkside.app.data.model.ContactStatus
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.FriendGroup
import com.linkside.app.data.model.GolfTrip
import com.linkside.app.data.model.Invite
import com.linkside.app.data.model.InviteStatus
import com.linkside.app.data.model.ManualInvite
import com.linkside.app.data.model.User
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.ProfileAvatarView
import com.linkside.app.ui.components.StatusPill
import com.linkside.app.ui.components.inviteStatusColors
import com.linkside.app.ui.teetimes.InviteGolfersSheet
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTripInviteesScreen(
    trip: GolfTrip,
    user: User,
    savedGolfers: List<Friend>,
    friendGroups: List<FriendGroup>,
    contactStatuses: Map<String, ContactStatus>,
    inviteeAvatars: Map<String, String>,
    isSaving: Boolean,
    onBack: () -> Unit,
    onRefreshStatuses: (List<String>) -> Unit,
    onAddInvites: (List<Friend>) -> Unit,
    onRemoveInvite: (Invite) -> Unit,
    onUpdateStatus: (Invite, String) -> Unit,
    onToggleDeposit: (Invite, Boolean) -> Unit,
    onToggleBalance: (Invite, Boolean) -> Unit,
    onSendSms: (List<ManualInvite>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAdd by remember { mutableStateOf(false) }
    var selectedPhones by remember { mutableStateOf(emptySet<String>()) }
    var inviteToRemove by remember { mutableStateOf<Invite?>(null) }

    LaunchedEffect(trip.id, trip.invites.size) {
        onRefreshStatuses(trip.invites.mapNotNull { it.phone })
    }

    val sorted = remember(trip.invites) {
        trip.invites.sortedWith(
            compareByDescending<Invite> { it.isHost == true }
                .thenBy {
                    when (it.inviteStatus) {
                        InviteStatus.YES -> 0
                        InviteStatus.MAYBE -> 1
                        InviteStatus.WAITING -> 2
                        InviteStatus.NO -> 3
                    }
                }
                .thenBy { it.name.lowercase() },
        )
    }
    val pending = sorted.filter { it.isHost != true && !it.phone.isNullOrBlank() }
    val existingPhones = trip.invites.mapNotNull { it.phone?.let(PhoneUtils::normalizePhone) }.toSet()

    if (showAdd) {
        InviteGolfersSheet(
            groups = friendGroups,
            savedGolfers = savedGolfers,
            selectedPhones = selectedPhones,
            onSelectionChange = { selectedPhones = it },
            onDismiss = {
                val chosen = (friendGroups.flatMap { it.members } + savedGolfers)
                    .distinctBy { it.phone }
                    .filter { it.phone in selectedPhones && PhoneUtils.normalizePhone(it.phone) !in existingPhones }
                if (chosen.isNotEmpty()) onAddInvites(chosen)
                selectedPhones = emptySet()
                showAdd = false
            },
            contactStatuses = contactStatuses,
        )
    }

    inviteToRemove?.let { invite ->
        AlertDialog(
            onDismissRequest = { inviteToRemove = null },
            title = { Text("Remove ${invite.name}?") },
            text = { Text("They will be notified that they've been removed from this trip.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val phone = invite.phone
                        if (phone != null) onRemoveInvite(invite)
                        inviteToRemove = null
                    },
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { inviteToRemove = null }) { Text("Keep") }
            },
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Manage Golfers", onBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                ActionCard(
                    icon = Icons.Default.PersonAdd,
                    title = "Add Golfers",
                    onClick = { if (!isSaving) showAdd = true },
                )
            }
            if (pending.isNotEmpty()) {
                item {
                    ActionCard(
                        icon = Icons.AutoMirrored.Filled.Send,
                        title = "Send Invites to All Golfers",
                        onClick = {
                            val start = trip.formattedDateRange()
                            val body = "⛳ ${user.displayName} invited you on a golf trip to ${trip.location} starting $start! Download Linkside to RSVP: https://getlinkside.com/get"
                            onSendSms(
                                pending.mapNotNull { invite ->
                                    val phone = invite.phone ?: return@mapNotNull null
                                    ManualInvite(
                                        phone = PhoneUtils.normalizePhone(phone),
                                        name = invite.name,
                                        message = body,
                                    )
                                },
                            )
                        },
                    )
                }
            }
            item {
                Text(
                    "Tap a status to update · Remove from the row",
                    style = MaterialTheme.typography.bodySmall,
                    color = LinksideColors.TextSecondary,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(sorted, key = { it.userId ?: it.phone ?: it.name }) { invite ->
                ManageInviteRow(
                    trip = trip,
                    invite = invite,
                    user = user,
                    avatarUrl = invite.userId?.let(inviteeAvatars::get),
                    contactStatus = invite.phone?.let { phone ->
                        val normalized = PhoneUtils.normalizePhone(phone)
                        contactStatuses[normalized] ?: contactStatuses[phone]
                    },
                    onStatus = { status -> onUpdateStatus(invite, status) },
                    onRemove = { inviteToRemove = invite },
                    onSend = {
                        val phone = invite.phone ?: return@ManageInviteRow
                        val start = trip.formattedDateRange()
                        val onApp = invite.userId != null ||
                            contactStatuses[PhoneUtils.normalizePhone(phone)]?.registered == true
                        val body = if (onApp) {
                            "⛳ Reminder from ${user.displayName}: You're invited on a golf trip to ${trip.location} starting $start! Open the Linkside app to respond."
                        } else {
                            "⛳ ${user.displayName} invited you on a golf trip to ${trip.location} starting $start!\n\nDownload Linkside to RSVP (free): https://getlinkside.com/get"
                        }
                        onSendSms(
                            listOf(
                                ManualInvite(
                                    phone = PhoneUtils.normalizePhone(phone),
                                    name = invite.name,
                                    message = body,
                                ),
                            ),
                        )
                    },
                    onToggleDeposit = { paid -> onToggleDeposit(invite, paid) },
                    onToggleBalance = { paid -> onToggleBalance(invite, paid) },
                )
            }
            item { Spacer(modifier = Modifier.padding(8.dp)) }
        }
    }
}

@Composable
private fun ActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LinksideColors.Accent.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = LinksideColors.AccentLabel)
        Text(title, fontWeight = FontWeight.SemiBold, color = LinksideColors.AccentLabel)
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun ManageInviteRow(
    trip: GolfTrip,
    invite: Invite,
    user: User,
    avatarUrl: String?,
    contactStatus: ContactStatus?,
    onStatus: (String) -> Unit,
    onRemove: () -> Unit,
    onSend: () -> Unit,
    onToggleDeposit: (Boolean) -> Unit,
    onToggleBalance: (Boolean) -> Unit,
) {
    val isLinksideUser = invite.userId != null || contactStatus?.registered == true
    val isSmsOnly = !isLinksideUser && contactStatus?.optedIn == true
    val canTogglePay = trip.isHost(user) || invite.matchesUser(user)
    val deposit = trip.deposit
    val cost = trip.costPerPerson
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            ProfileAvatarView(
                name = invite.name,
                size = 40.dp,
                remoteUrl = avatarUrl,
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(invite.name, fontWeight = FontWeight.Medium, color = LinksideColors.TextPrimary)
                    if (invite.isHost == true) {
                        Text(
                            "HOST",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = LinksideColors.AccentLabel,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(LinksideColors.Accent.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                if (invite.isHost != true) {
                    Text(
                        when {
                            isLinksideUser -> "Linkside User"
                            isSmsOnly -> "SMS Enabled"
                            else -> "Not on Linkside"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLinksideUser) LinksideColors.AccentLabel else LinksideColors.TextTertiary,
                    )
                }
            }
            val colors = inviteStatusColors(invite.inviteStatus)
            StatusPill(
                text = invite.inviteStatus.raw.uppercase(),
                background = colors.first,
                textColor = colors.second,
            )
        }
        if (invite.isHost != true) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusChip("In", "yes", invite.status, LinksideColors.Success, onStatus)
                StatusChip("Out", "no", invite.status, LinksideColors.Danger, onStatus)
                StatusChip("Maybe", "maybe", invite.status, LinksideColors.GoldenText, onStatus)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (!invite.phone.isNullOrBlank()) {
                    Text(
                        if (isLinksideUser) "Resend" else "Invite",
                        color = LinksideColors.AccentLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onSend),
                    )
                    Text(
                        "Remove",
                        color = LinksideColors.Danger,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onRemove),
                    )
                }
            }
            if (invite.inviteStatus == InviteStatus.YES && deposit != null && deposit > 0) {
                val paid = invite.depositPaid == true
                Text(
                    "$${deposit.toInt()} deposit ${if (paid) "paid" else "unpaid"}",
                    color = if (paid) LinksideColors.Success else LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(enabled = canTogglePay) { onToggleDeposit(!paid) },
                )
                if (cost != null && cost > deposit) {
                    val balance = cost - deposit
                    val balancePaid = invite.balancePaid == true
                    Text(
                        "$${balance.toInt()} balance ${if (balancePaid) "paid" else "due"}",
                        color = if (balancePaid) LinksideColors.Success else LinksideColors.TextSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(enabled = canTogglePay) { onToggleBalance(!balancePaid) },
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    status: String,
    current: String,
    activeColor: androidx.compose.ui.graphics.Color,
    onClick: (String) -> Unit,
) {
    val selected = current == status
    Text(
        label,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) activeColor else LinksideColors.Muted)
            .clickable { onClick(status) }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        color = if (selected) androidx.compose.ui.graphics.Color.White else LinksideColors.TextSecondary,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
    )
}
