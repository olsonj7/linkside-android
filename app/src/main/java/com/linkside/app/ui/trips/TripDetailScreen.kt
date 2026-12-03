package com.linkside.app.ui.trips

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.linkside.app.data.api.CoursePhotoUtils
import com.linkside.app.data.model.GolfTrip
import com.linkside.app.data.model.Invite
import com.linkside.app.data.model.InviteStatus
import com.linkside.app.data.model.Photo
import com.linkside.app.data.model.TeeTime
import com.linkside.app.data.model.TripAnnouncement
import com.linkside.app.data.model.TripChatMessage
import com.linkside.app.data.model.User
import com.linkside.app.data.prefs.ChatReadStore
import com.linkside.app.ui.components.ActionRow
import com.linkside.app.ui.components.CourseHeroPhoto
import com.linkside.app.ui.components.HostingBadge
import com.linkside.app.ui.components.LinkButton
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.ProfileAvatarView
import com.linkside.app.ui.components.RsvpButtonRow
import com.linkside.app.ui.components.RsvpNoteSheet
import com.linkside.app.ui.components.CalendarAndDirectionsButtons
import com.linkside.app.ui.components.SectionHeader
import com.linkside.app.ui.components.StatusPill
import com.linkside.app.ui.teetimes.TeeTimeCard
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TripDetailScreen(
    trip: GolfTrip,
    user: User,
    teeTimes: List<TeeTime>,
    photos: List<Photo>,
    announcements: List<TripAnnouncement>,
    isLoading: Boolean,
    isUploadingPhoto: Boolean,
    isPostingAnnouncement: Boolean,
    onBack: () -> Unit,
    onRsvp: (status: InviteStatus, note: String?) -> Unit,
    onToggleDeposit: (invite: Invite, paid: Boolean) -> Unit,
    onToggleBalance: (invite: Invite, paid: Boolean) -> Unit = { _, _ -> },
    onNotifyOnYes: (Boolean) -> Unit = {},
    onToggleInviteAccess: (Invite) -> Unit = {},
    onOpenChat: () -> Unit,
    onTeeTimeClick: (String) -> Unit,
    onUploadPhoto: (ByteArray, String) -> Unit,
    onDeletePhoto: (Photo) -> Unit = {},
    onPostAnnouncement: (String) -> Unit,
    onUpdateAnnouncement: (TripAnnouncement, String) -> Unit = { _, _ -> },
    onDeleteAnnouncement: (TripAnnouncement) -> Unit = {},
    chatMessages: List<TripChatMessage> = emptyList(),
    onLoadMessages: () -> Unit = {},
    modifier: Modifier = Modifier,
    inviteeAvatars: Map<String, String> = emptyMap(),
) {
    val context = LocalContext.current
    LaunchedEffect(trip.id) { onLoadMessages() }
    val unreadChatCount = ChatReadStore.unreadCount(
        lastRead = ChatReadStore.lastReadTrip(context, trip.id),
        messageTimes = chatMessages.map { it.createdAt to it.senderId },
        myId = user.id,
    )
    val myInvite = trip.myInvite(user)
    val isHost = trip.isHost(user)
    var showPostAnnouncement by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<TripAnnouncement?>(null) }
    var announcementToDelete by remember { mutableStateOf<TripAnnouncement?>(null) }
    var inviteAccessTarget by remember { mutableStateOf<Invite?>(null) }
    var showAllGolfers by remember { mutableStateOf(false) }
    var rsvpNoteStatus by remember { mutableStateOf<InviteStatus?>(null) }
    val photoUrl = CoursePhotoUtils.photoUrl(trip.resortPlaceId, trip.location)

    rsvpNoteStatus?.let { status ->
        RsvpNoteSheet(
            status = status,
            eventKind = "trip",
            onDismiss = { rsvpNoteStatus = null },
            onSend = { note, _ ->
                rsvpNoteStatus = null
                onRsvp(status, note)
            },
        )
    }
    val progress = if (trip.golfersNeeded > 0) trip.yesCount.toFloat() / trip.golfersNeeded else 0f

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        context.contentResolver.openInputStream(uri)?.use { stream ->
            onUploadPhoto(stream.readBytes(), context.contentResolver.getType(uri) ?: "image/jpeg")
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(title = "Trip Details", onBack = onBack)
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                CourseHeroPhoto(url = photoUrl, height = 200.dp)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = trip.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = LinksideColors.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        if (isHost) HostingBadge()
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = LinksideColors.TextSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(trip.location, color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(trip.formattedDateRange(), color = LinksideColors.TextSecondary)
                    Text(
                        text = "${trip.yesCount} of ${trip.golfersNeeded} confirmed",
                        color = LinksideColors.AccentLabel,
                        fontWeight = FontWeight.SemiBold,
                    )
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50)),
                        color = LinksideColors.Accent,
                        trackColor = LinksideColors.Muted,
                    )
                }
            }

            trip.formattedCost()?.let { cost ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LinksideColors.Card)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(LinksideColors.GoldenBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = LinksideColors.Gold)
                        }
                        Column {
                            Text("Trip Cost", color = LinksideColors.GoldenText, style = MaterialTheme.typography.labelSmall)
                            Text(cost, fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary)
                        }
                    }
                }
            }

            item {
                val sortedInvites = trip.invites.sortedWith(
                    compareByDescending<Invite> { it.isHost == true }
                        .thenBy {
                            when (it.inviteStatus) {
                                InviteStatus.YES -> 0
                                InviteStatus.MAYBE -> 1
                                InviteStatus.WAITING -> 2
                                InviteStatus.NO -> 3
                            }
                        },
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAllGolfers = !showAllGolfers },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionHeader(title = "GOLFERS", modifier = Modifier.weight(1f))
                        Text(
                            if (showAllGolfers) "Hide" else "Show all ${sortedInvites.size}",
                            color = LinksideColors.AccentLabel,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    if (showAllGolfers) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(LinksideColors.Card),
                        ) {
                            sortedInvites.forEach { invite ->
                                GolferRow(
                                    invite = invite,
                                    isYou = invite.matchesUser(user),
                                    avatarUrl = invite.userId?.let(inviteeAvatars::get),
                                    onClick = if (isHost && invite.isHost != true && invite.userId != null) {
                                        { inviteAccessTarget = invite }
                                    } else {
                                        null
                                    },
                                )
                            }
                        }
                    } else {
                        GolfersStrip(
                            invites = sortedInvites,
                            onExpand = { showAllGolfers = true },
                        )
                    }
                }
            }

            if (trip.deposit != null && trip.deposit > 0) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = "DEPOSITS")
                        Text(
                            text = "$${trip.deposit.toInt()} per person",
                            color = LinksideColors.TextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (isHost) {
                            // Host manages everyone's deposit status.
                            trip.invites.filter { it.isHost != true }.forEach { invite ->
                                DepositRow(
                                    invite = invite,
                                    avatarUrl = invite.userId?.let(inviteeAvatars::get),
                                    paid = invite.depositPaid == true,
                                    enabled = !isLoading,
                                    onToggle = { paid -> onToggleDeposit(invite, paid) },
                                )
                            }
                        } else {
                            // Attendees only get a toggle for their own deposit.
                            myInvite?.takeIf { it.isHost != true }?.let { invite ->
                                SelfDepositRow(
                                    label = "My Deposit",
                                    paid = invite.depositPaid == true,
                                    enabled = !isLoading,
                                    onToggle = { paid -> onToggleDeposit(invite, paid) },
                                )
                            }
                        }
                    }
                }
            }

            if (trip.formattedBalance() != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = "BALANCE")
                        Text(
                            text = trip.formattedBalance().orEmpty(),
                            color = LinksideColors.TextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (isHost) {
                            trip.invites.filter { it.isHost != true }.forEach { invite ->
                                DepositRow(
                                    invite = invite,
                                    avatarUrl = invite.userId?.let(inviteeAvatars::get),
                                    paid = invite.balancePaid == true,
                                    enabled = !isLoading,
                                    onToggle = { paid -> onToggleBalance(invite, paid) },
                                )
                            }
                        } else {
                            myInvite?.takeIf { it.isHost != true }?.let { invite ->
                                SelfDepositRow(
                                    label = "My Balance",
                                    paid = invite.balancePaid == true,
                                    enabled = !isLoading,
                                    onToggle = { paid -> onToggleBalance(invite, paid) },
                                )
                            }
                        }
                    }
                }
            }

            if (!isHost && myInvite != null && myInvite.isHost != true) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("YOUR RSVP", style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
                        RsvpButtonRow(
                            selected = myInvite.inviteStatus,
                            enabled = !isLoading,
                            onSelect = { rsvpNoteStatus = it },
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Notify me when golfers say yes", color = LinksideColors.TextPrimary)
                                Text(
                                    "A heads-up as others RSVP to this trip.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LinksideColors.TextSecondary,
                                )
                            }
                            Switch(
                                checked = myInvite.notifyOnYes ?: true,
                                onCheckedChange = onNotifyOnYes,
                                colors = SwitchDefaults.colors(checkedTrackColor = LinksideColors.Accent),
                            )
                        }
                    }
                }
            }

            if (announcements.isNotEmpty() || isHost) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionHeader(title = "ANNOUNCEMENTS")
                            if (isHost) {
                                LinkButton(title = "+ Post", onClick = { showPostAnnouncement = true })
                            }
                        }
                        if (announcements.isEmpty()) {
                            Text(
                                text = if (isHost) {
                                    "No announcements yet. Post an update to notify everyone on the trip."
                                } else {
                                    "No announcements yet."
                                },
                                color = LinksideColors.TextSecondary,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                announcements.forEach { announcement ->
                                    AnnouncementRow(
                                        announcement = announcement,
                                        isHost = isHost,
                                        onEdit = {
                                            editingAnnouncement = announcement
                                            showPostAnnouncement = true
                                        },
                                        onDelete = { announcementToDelete = announcement },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                ActionRow(
                    title = "Trip Chat",
                    icon = Icons.Default.Chat,
                    onClick = onOpenChat,
                    unreadCount = unreadChatCount,
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Photos", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                    LinkButton(
                        title = if (isUploadingPhoto) "Uploading…" else "+ Add Photo",
                        onClick = { if (!isUploadingPhoto) photoPicker.launch("image/*") },
                    )
                }
            }

            if (photos.isEmpty()) {
                item {
                    Text("No photos yet.", color = LinksideColors.TextSecondary)
                }
            } else {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        photos.forEach { photo ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.48f)
                                    .aspectRatio(1f),
                            ) {
                                AsyncImage(
                                    model = photo.url,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                                if (photo.uploaderId == user.id) {
                                    IconButton(
                                        onClick = { onDeletePhoto(photo) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(28.dp),
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Delete photo",
                                            tint = Color.White,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.45f))
                                                .padding(2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (teeTimes.isNotEmpty()) {
                item {
                    SectionHeader(title = "TRIP TEE TIMES")
                }
                items(teeTimes, key = { it.id }) { teeTime ->
                    TeeTimeCard(teeTime = teeTime, onClick = { onTeeTimeClick(teeTime.id) })
                }
            }

            val start = trip.parsedStart()
            if (start != null && start.isAfter(java.time.Instant.now())) {
                item {
                    CalendarAndDirectionsButtons(
                        user = user,
                        title = "✈️ ${trip.name}",
                        startMillis = start.toEpochMilli(),
                        endMillis = trip.parsedEnd()?.toEpochMilli(),
                        location = trip.location,
                        showDirections = false,
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showPostAnnouncement) {
        PostAnnouncementDialog(
            isPosting = isPostingAnnouncement,
            initialMessage = editingAnnouncement?.message.orEmpty(),
            isEdit = editingAnnouncement != null,
            onDismiss = {
                showPostAnnouncement = false
                editingAnnouncement = null
            },
            onPost = { message ->
                val editing = editingAnnouncement
                if (editing != null) onUpdateAnnouncement(editing, message)
                else onPostAnnouncement(message)
                showPostAnnouncement = false
                editingAnnouncement = null
            },
        )
    }

    announcementToDelete?.let { toDelete ->
        AlertDialog(
            onDismissRequest = { announcementToDelete = null },
            title = { Text("Delete this announcement?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAnnouncement(toDelete)
                        announcementToDelete = null
                    },
                ) { Text("Delete", color = LinksideColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { announcementToDelete = null }) { Text("Cancel") }
            },
        )
    }

    inviteAccessTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { inviteAccessTarget = null },
            title = { Text(target.name) },
            text = { Text("Let this golfer invite others to the trip.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onToggleInviteAccess(target)
                        inviteAccessTarget = null
                    },
                ) {
                    Text(if (target.canInvite == true) "Revoke invite access" else "Allow to invite others")
                }
            },
            dismissButton = {
                TextButton(onClick = { inviteAccessTarget = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun AnnouncementRow(
    announcement: TripAnnouncement,
    isHost: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(LinksideColors.GoldenBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.Campaign,
                contentDescription = null,
                tint = LinksideColors.Gold,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(announcement.message, color = LinksideColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
            Text(
                announcement.formattedDate(),
                color = LinksideColors.TextSecondary,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        if (isHost) {
            Box {
                IconButton(onClick = { showMenu = true }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Announcement options", tint = LinksideColors.TextSecondary)
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        onClick = {
                            showMenu = false
                            onEdit()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = LinksideColors.Danger) },
                        onClick = {
                            showMenu = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun PostAnnouncementDialog(
    isPosting: Boolean,
    initialMessage: String = "",
    isEdit: Boolean = false,
    onDismiss: () -> Unit,
    onPost: (String) -> Unit,
) {
    var text by remember { mutableStateOf(initialMessage) }
    AlertDialog(
        onDismissRequest = { if (!isPosting) onDismiss() },
        title = { Text(if (isEdit) "Edit Announcement" else "New Announcement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (isEdit) {
                        "Update the wording in the announcement log. Nobody is notified again."
                    } else {
                        "This message is saved to the trip's announcement log and pushed to everyone on the trip."
                    },
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 1000) text = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Share an update…") },
                    minLines = 3,
                    maxLines = 6,
                    enabled = !isPosting,
                )
                Text(
                    "${text.length}/1000",
                    color = LinksideColors.TextTertiary,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onPost(text.trim()) },
                enabled = text.isNotBlank() && !isPosting,
            ) {
                Text(if (isPosting) "Saving…" else if (isEdit) "Save" else "Send", color = LinksideColors.AccentLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isPosting) {
                Text("Cancel", color = LinksideColors.TextSecondary)
            }
        },
    )
}

@Composable
private fun GolferRow(
    invite: Invite,
    isYou: Boolean,
    avatarUrl: String?,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileAvatarView(name = invite.name, size = 36.dp, remoteUrl = avatarUrl)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isYou) "${invite.name} (You)" else invite.name,
                color = LinksideColors.TextPrimary,
                fontWeight = FontWeight.Medium,
            )
            if (invite.canInvite == true && invite.isHost != true) {
                Text(
                    "CAN INVITE",
                    style = MaterialTheme.typography.labelSmall,
                    color = LinksideColors.AccentLabel,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        if (invite.isHost == true) {
            Text(
                "Host",
                style = MaterialTheme.typography.labelSmall,
                color = LinksideColors.AccentLabel,
                fontWeight = FontWeight.SemiBold,
            )
        } else {
            StatusPill(
                text = invite.inviteStatus.raw.replaceFirstChar { it.uppercase() },
                background = com.linkside.app.ui.components.inviteStatusColors(invite.inviteStatus).first,
                textColor = com.linkside.app.ui.components.inviteStatusColors(invite.inviteStatus).second,
            )
        }
    }
}

@Composable
private fun GolfersStrip(invites: List<Invite>, onExpand: () -> Unit) {
    val shown = invites.take(7)
    val extra = invites.size - shown.size
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .clickable(onClick = onExpand)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row {
            shown.forEachIndexed { index, invite ->
                val (bg, fg) = when (invite.inviteStatus) {
                    InviteStatus.YES -> LinksideColors.Accent to LinksideColors.OnGold
                    InviteStatus.MAYBE -> LinksideColors.Gold to LinksideColors.OnGold
                    InviteStatus.NO -> LinksideColors.Danger to Color.White
                    InviteStatus.WAITING -> LinksideColors.Muted to LinksideColors.TextSecondary
                }
                Box(
                    modifier = Modifier
                        .offset(x = (-10 * index).dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(bg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        invite.name.trim().split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString(""),
                        color = fg,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            if (extra > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = (-10 * shown.size).dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(LinksideColors.Card),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("+$extra", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextPrimary)
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            "Show all ${invites.size}",
            color = LinksideColors.AccentLabel,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun SelfDepositRow(
    label: String,
    paid: Boolean,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LinksideColors.Card)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), color = LinksideColors.TextPrimary)
        StatusPill(
            text = if (paid) "Paid" else "Unpaid",
            background = if (paid) LinksideColors.AccentChipBackground else LinksideColors.Muted,
            textColor = if (paid) LinksideColors.AccentLabel else LinksideColors.TextSecondary,
            modifier = Modifier.clickable(enabled = enabled) { onToggle(!paid) },
        )
    }
}

@Composable
private fun DepositRow(
    invite: Invite,
    avatarUrl: String?,
    paid: Boolean,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LinksideColors.Card)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileAvatarView(name = invite.name, size = 36.dp, remoteUrl = avatarUrl)
        Text(invite.name, modifier = Modifier.weight(1f), color = LinksideColors.TextPrimary)
        StatusPill(
            text = if (paid) "Paid" else "Unpaid",
            background = if (paid) LinksideColors.AccentChipBackground else LinksideColors.Muted,
            textColor = if (paid) LinksideColors.AccentLabel else LinksideColors.TextSecondary,
            modifier = Modifier.clickable(enabled = enabled) { onToggle(!paid) },
        )
    }
}
