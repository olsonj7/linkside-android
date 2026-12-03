package com.linkside.app.ui.tournaments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.linkside.app.data.api.PhoneUtils
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.FriendGroup
import com.linkside.app.data.model.SendTournamentInvitesResponse
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentInvitePayload
import com.linkside.app.data.model.TournamentParticipant
import com.linkside.app.data.model.User
import com.linkside.app.data.model.participantStatusLabel
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.teetimes.InviteGolfersSheet
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTournamentParticipantsScreen(
    tournament: Tournament,
    user: User,
    participants: List<TournamentParticipant>,
    savedGolfers: List<Friend>,
    friendGroups: List<FriendGroup>,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onAdd: (List<TournamentInvitePayload>) -> Unit,
    onRemove: (TournamentParticipant) -> Unit,
    onHostRegister: (TournamentParticipant) -> Unit,
    onSetPaid: (TournamentParticipant, Boolean) -> Unit,
    onRefund: (TournamentParticipant) -> Unit,
    onSendInvites: (List<String>, (SendTournamentInvitesResponse) -> Unit) -> Unit,
    onOpenSms: (phones: List<String>, body: String) -> Unit,
) {
    var showPicker by remember { mutableStateOf(false) }
    var showManual by remember { mutableStateOf(false) }
    var removeTarget by remember { mutableStateOf<TournamentParticipant?>(null) }
    val existingPhones = remember(participants) {
        participants.mapNotNull { it.phone?.let { phone -> PhoneUtils.normalizePhone(phone) } }.toSet()
    }
    val availableGolfers = savedGolfers.filter { PhoneUtils.normalizePhone(it.phone) !in existingPhones }
    val isHostParticipant = participants.any { it.userId == user.id }
    val pending = participants.filter { it.status in setOf("invited", "not_invited") && !it.phone.isNullOrBlank() }

    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Manage Golfers", onBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(tournament.name, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            }
            item {
                HostAction("Add from Golfers", Icons.Default.PersonAdd) { showPicker = true }
            }
            item {
                HostAction("Enter Manually", Icons.Default.Edit) { showManual = true }
            }
            if (!isHostParticipant) {
                item {
                    HostAction(if (isSaving) "Adding…" else "Add Myself as a Golfer", Icons.Default.PersonAdd) {
                        val phone = user.phone ?: return@HostAction
                        onAdd(listOf(TournamentInvitePayload(phone = phone, name = user.displayName, email = user.email)))
                    }
                }
            }
            if (pending.isNotEmpty()) {
                item {
                    HostAction(if (isSaving) "Sending…" else "Send Invites to All", Icons.Default.Send) {
                        onSendInvites(pending.mapNotNull { it.phone }) { result ->
                            val skipped = result.skipped
                            if (skipped.isNotEmpty() && !result.message.isNullOrBlank()) {
                                onOpenSms(skipped, result.message)
                            }
                        }
                    }
                }
            }
            if (!errorMessage.isNullOrBlank()) {
                item { Text(errorMessage, color = LinksideColors.Danger, style = MaterialTheme.typography.bodySmall) }
            }
            if (participants.isEmpty()) {
                item {
                    Text(
                        "No participants yet. Add golfers to invite them.",
                        color = LinksideColors.TextSecondary,
                        modifier = Modifier.padding(vertical = 20.dp),
                    )
                }
            } else {
                items(participants, key = { it.id }) { p ->
                    ParticipantManageRow(
                        participant = p,
                        onRegister = { onHostRegister(p) },
                        onResend = {
                            p.phone?.let { phone ->
                                onSendInvites(listOf(phone)) { result ->
                                    if (result.skipped.isNotEmpty() && !result.message.isNullOrBlank()) {
                                        onOpenSms(result.skipped, result.message)
                                    }
                                }
                            }
                        },
                        onTogglePaid = { onSetPaid(p, !p.isPaid) },
                        onRefund = { onRefund(p) },
                        onRemove = { removeTarget = p },
                    )
                }
            }
        }
    }

    if (showPicker) {
        var selected by remember { mutableStateOf(emptySet<String>()) }
        InviteGolfersSheet(
            groups = friendGroups,
            savedGolfers = availableGolfers,
            selectedPhones = selected,
            onSelectionChange = { selected = it },
            onDismiss = {
                showPicker = false
                val invites = (friendGroups.flatMap { it.members } + savedGolfers)
                    .distinctBy { it.phone }
                    .filter { it.phone in selected }
                    .map { TournamentInvitePayload(phone = it.phone, name = it.fullName) }
                if (invites.isNotEmpty()) onAdd(invites)
            },
        )
    }
    if (showManual) {
        ManualParticipantDialog(
            onDismiss = { showManual = false },
            onAdd = { first, last, phone, email ->
                showManual = false
                onAdd(
                    listOf(
                        TournamentInvitePayload(
                            phone = PhoneUtils.normalizePhone(phone),
                            name = "$first $last".trim(),
                            email = email.trim().ifEmpty { null },
                        ),
                    ),
                )
            },
        )
    }
    removeTarget?.let { p ->
        AlertDialog(
            onDismissRequest = { removeTarget = null },
            title = { Text("Remove ${p.name}?") },
            text = { Text("They will be removed from the tournament.") },
            confirmButton = {
                TextButton(onClick = { onRemove(p); removeTarget = null }) {
                    Text("Remove", color = LinksideColors.Danger)
                }
            },
            dismissButton = { TextButton(onClick = { removeTarget = null }) { Text("Keep") } },
        )
    }
}

@Composable
private fun HostAction(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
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
    }
}

@Composable
private fun ParticipantManageRow(
    participant: TournamentParticipant,
    onRegister: () -> Unit,
    onResend: () -> Unit,
    onTogglePaid: () -> Unit,
    onRefund: () -> Unit,
    onRemove: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(participant.name, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                Text(
                    listOfNotNull(
                        participantStatusLabel(participant.status),
                        participant.paymentStatus?.replaceFirstChar { it.uppercase() },
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = LinksideColors.TextSecondary,
                )
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = LinksideColors.Danger)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (participant.status in setOf("invited", "withdrawn")) {
                TextButton(onClick = onRegister) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Text("Register", modifier = Modifier.padding(start = 4.dp))
                }
                if (!participant.phone.isNullOrBlank()) {
                    TextButton(onClick = onResend) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Text("Resend", modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
            TextButton(onClick = onTogglePaid) {
                Text(if (participant.isPaid) "Mark unpaid" else "Mark paid")
            }
            if (participant.canRefund) {
                TextButton(onClick = onRefund) { Text("Refund", color = LinksideColors.Danger) }
            }
        }
    }
}

@Composable
private fun ManualParticipantDialog(
    onDismiss: () -> Unit,
    onAdd: (first: String, last: String, phone: String, email: String) -> Unit,
) {
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    val canAdd = first.trim().isNotEmpty() && last.trim().isNotEmpty() && phone.trim().isNotEmpty()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enter golfer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("First") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = last, onValueChange = { last = it }, label = { Text("Last") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(enabled = canAdd, onClick = { onAdd(first.trim(), last.trim(), phone.trim(), email) }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
