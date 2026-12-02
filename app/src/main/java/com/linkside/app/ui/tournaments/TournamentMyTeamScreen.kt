package com.linkside.app.ui.tournaments

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.FriendGroup
import com.linkside.app.data.model.MyTeamResponse
import com.linkside.app.data.model.TeamInvitePayload
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentParticipant
import com.linkside.app.data.model.User
import com.linkside.app.data.model.participantStatusLabel
import com.linkside.app.data.model.teamInviteSmsBody
import com.linkside.app.data.model.tournamentJoinUrl
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.teetimes.InviteGolfersSheet
import com.linkside.app.ui.theme.LinksideColors
import com.linkside.app.BuildConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentMyTeamScreen(
    tournament: Tournament,
    user: User,
    myTeam: MyTeamResponse?,
    isLoading: Boolean,
    isInviting: Boolean,
    errorMessage: String?,
    savedGolfers: List<Friend>,
    friendGroups: List<FriendGroup>,
    onBack: () -> Unit,
    onLoad: () -> Unit,
    onInvite: (teamId: String, teammates: List<TeamInvitePayload>) -> Unit,
    onOpenSms: (phones: List<String>, body: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(tournament.id) { onLoad() }
    var showAdd by remember { mutableStateOf(false) }
    var textedPhones by remember { mutableStateOf(setOf<String>()) }
    val members = myTeam?.members.orEmpty()

    fun inviteSms(phones: List<String>) {
        val group = members.mapNotNull { it.groupName?.takeIf { name -> name.isNotBlank() } }.firstOrNull()
        val url = tournamentJoinUrl(BuildConfig.API_BASE_URL, tournament.id, group)
        val body = teamInviteSmsBody(
            captainName = user.displayName.ifBlank { "Your teammate" },
            tournamentName = tournament.name,
            dateLabel = tournament.formattedDate(),
            courseName = tournament.courseName,
            joinUrl = url,
        )
        textedPhones = textedPhones + phones.map { PhoneUtils.normalizePhone(it) }
        onOpenSms(phones, body)
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "My Team", onBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Groups, contentDescription = null, tint = LinksideColors.AccentLabel, modifier = Modifier.size(44.dp))
                    Text("My Team", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary)
                    Text(tournament.name, color = LinksideColors.TextSecondary)
                }
            }
            if (!errorMessage.isNullOrBlank() && myTeam == null) {
                item { Text(errorMessage, color = LinksideColors.TextSecondary) }
            } else {
                item {
                    Text(
                        "TEAM MEMBERS (${members.size})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = LinksideColors.TextSecondary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LinksideColors.Card),
                    ) {
                        members.forEachIndexed { idx, member ->
                            MemberRow(member)
                            if (idx < members.lastIndex) HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
                        }
                        if (members.isEmpty() && !isLoading) {
                            Text(
                                "No teammates yet.",
                                color = LinksideColors.TextSecondary,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                }
                item {
                    androidx.compose.material3.TextButton(
                        onClick = { showAdd = true },
                        enabled = !isInviting && myTeam?.teamId != null,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                        Text(
                            if (isInviting) "Adding…" else "Add Teammates",
                            modifier = Modifier.padding(start = 8.dp),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                val inviteTargets = members
                    .filter { it.userId == null }
                    .mapNotNull { it.phone?.takeIf { phone -> phone.isNotBlank() } }
                    .filter { PhoneUtils.normalizePhone(it) !in textedPhones }
                if (inviteTargets.isNotEmpty()) {
                    item {
                        PrimaryButton(
                            title = if (inviteTargets.size == 1) "Text Teammate" else "Text ${inviteTargets.size} Teammates",
                            onClick = { inviteSms(inviteTargets) },
                            icon = Icons.Default.Sms,
                        )
                    }
                }
            }
        }
    }

    if (showAdd) {
        val existing = members.mapNotNull { it.phone?.let { phone -> PhoneUtils.normalizePhone(phone) } }.toSet()
        var selectedPhones by remember { mutableStateOf(emptySet<String>()) }
        InviteGolfersSheet(
            groups = friendGroups,
            savedGolfers = savedGolfers.filter { PhoneUtils.normalizePhone(it.phone) !in existing },
            selectedPhones = selectedPhones,
            onSelectionChange = { selectedPhones = it },
            onDismiss = {
                showAdd = false
                val teamId = myTeam?.teamId ?: return@InviteGolfersSheet
                val picked = savedGolfers.filter { it.phone in selectedPhones }.map {
                    TeamInvitePayload(name = it.fullName, phone = it.phone)
                }
                if (picked.isNotEmpty()) onInvite(teamId, picked)
            },
        )
    }
}

@Composable
private fun MemberRow(member: TournamentParticipant) {
    val registered = member.status == "registered" || member.status == "checked_in"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(LinksideColors.Accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                initials(member.name),
                fontWeight = FontWeight.Bold,
                color = LinksideColors.AccentLabel,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Text(member.name, fontWeight = FontWeight.Medium, color = LinksideColors.TextPrimary, modifier = Modifier.weight(1f))
        Text(
            if (registered) "Registered" else participantStatusLabel(member.status) ?: member.status,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (registered) LinksideColors.AccentLabel else LinksideColors.TextSecondary,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (registered) LinksideColors.Accent.copy(alpha = 0.15f)
                    else LinksideColors.Muted.copy(alpha = 0.5f),
                )
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

private fun initials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val first = parts.firstOrNull()?.take(1).orEmpty()
    val last = parts.drop(1).lastOrNull()?.take(1).orEmpty()
    return (first + last).uppercase().ifEmpty { "?" }
}
