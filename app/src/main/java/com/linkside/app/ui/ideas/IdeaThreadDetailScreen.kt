package com.linkside.app.ui.ideas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.IdeaMessage
import com.linkside.app.data.model.IdeaThread
import com.linkside.app.data.model.User
import com.linkside.app.ui.components.ChatBubble
import com.linkside.app.ui.components.CreatePollSheet
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PollCard
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaThreadDetailScreen(
    thread: IdeaThread,
    user: User,
    messages: List<IdeaMessage>,
    isSending: Boolean,
    isCreatingPoll: Boolean,
    isConverting: Boolean,
    isLeaving: Boolean,
    onBack: () -> Unit,
    onLoad: () -> Unit,
    onStartPolling: () -> Unit,
    onStopPolling: () -> Unit,
    onSend: (String) -> Unit,
    onCreatePoll: (String, List<String>, Boolean) -> Unit,
    onVotePoll: (String, List<String>) -> Unit,
    onClosePoll: (String) -> Unit,
    onDeletePoll: (String) -> Unit,
    onConvert: (courseName: String, dateMillis: Long, onDone: () -> Unit) -> Unit,
    onLeave: () -> Unit,
    onOpenTeeTime: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember { mutableStateOf("") }
    var showCreatePoll by remember { mutableStateOf(false) }
    var showConvertSheet by remember { mutableStateOf(false) }
    var showLeaveConfirm by remember { mutableStateOf(false) }
    var showMembers by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val isCreator = thread.creatorId == user.id

    LaunchedEffect(thread.id) {
        onLoad()
        onStartPolling()
    }

    DisposableEffect(thread.id) {
        onDispose { onStopPolling() }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = thread.name,
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showMembers = true }) {
                        Icon(Icons.Default.People, contentDescription = "Members", tint = LinksideColors.AccentLabel)
                    }
                    if (isCreator && thread.isBrainstorming) {
                        TextButton(onClick = { showConvertSheet = true }) {
                            Text("Book It", color = LinksideColors.AccentLabel, fontWeight = FontWeight.SemiBold)
                        }
                    } else if (!isCreator) {
                        TextButton(onClick = { showLeaveConfirm = true }, enabled = !isLeaving) {
                            if (isLeaving) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = LinksideColors.Danger, strokeWidth = 2.dp)
                            } else {
                                Text("Leave", color = LinksideColors.Danger)
                            }
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
        ) {
            if (thread.isConverted) {
                ConvertedBanner(
                    teeTimeId = thread.convertedTeeTimeId,
                    onOpenTeeTime = onOpenTeeTime,
                )
            }
            if (messages.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Start brainstorming your next round.", color = LinksideColors.TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(messages, key = { it.id }) { message ->
                        val poll = message.poll
                        if (message.isPoll && poll != null) {
                            PollCard(
                                poll = poll,
                                senderName = message.senderName,
                                time = message.formattedTime(),
                                canManage = poll.canManage(user.id, thread.creatorId),
                                onVote = { ids -> onVotePoll(poll.id, ids) },
                                onClose = { onClosePoll(poll.id) },
                                onDelete = { onDeletePoll(poll.id) },
                            )
                        } else {
                            ChatBubble(
                                senderName = message.senderName,
                                text = message.text,
                                timeLabel = message.formattedTime(),
                                isMine = message.senderId == user.id,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = { showCreatePoll = true },
                    enabled = thread.isBrainstorming,
                ) {
                    Icon(
                        Icons.Default.BarChart,
                        contentDescription = "Create poll",
                        tint = LinksideColors.AccentLabel,
                    )
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Message…") },
                    maxLines = 4,
                    enabled = !isSending && thread.isBrainstorming,
                )
                IconButton(
                    onClick = { val t = draft; draft = ""; onSend(t) },
                    enabled = draft.isNotBlank() && !isSending && thread.isBrainstorming,
                ) {
                    if (isSending) {
                        CircularProgressIndicator(Modifier.padding(4.dp), color = LinksideColors.Accent, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                    }
                }
            }
        }
    }

    if (showCreatePoll) {
        CreatePollSheet(
            isCreating = isCreatingPoll,
            onDismiss = { showCreatePoll = false },
            onCreate = { question, options, allowMultiple ->
                onCreatePoll(question, options, allowMultiple)
                showCreatePoll = false
            },
        )
    }

    if (showConvertSheet) {
        ConvertToTeeTimeSheet(
            isConverting = isConverting,
            onDismiss = { if (!isConverting) showConvertSheet = false },
            onConvert = { course, millis -> onConvert(course, millis) { showConvertSheet = false } },
        )
    }

    if (showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirm = false },
            title = { Text("Leave Idea Thread?") },
            text = {
                Text("You won't receive new messages for this thread, but existing participants will continue brainstorming.")
            },
            confirmButton = {
                TextButton(onClick = { showLeaveConfirm = false; onLeave() }) {
                    Text("Leave", color = LinksideColors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveConfirm = false }) {
                    Text("Cancel", color = LinksideColors.TextSecondary)
                }
            },
        )
    }

    if (showMembers) {
        ThreadMembersSheet(
            thread = thread,
            user = user,
            onDismiss = { showMembers = false },
        )
    }
}

private data class ThreadMember(val id: String, val name: String, val isHost: Boolean, val isMe: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThreadMembersSheet(
    thread: IdeaThread,
    user: User,
    onDismiss: () -> Unit,
) {
    val hostName = thread.creatorName
        ?: if (thread.creatorId == user.id) user.displayName else "Host"
    val members = buildList {
        add(ThreadMember(thread.creatorId, hostName, isHost = true, isMe = thread.creatorId == user.id))
        thread.invitees.forEach { inv ->
            add(ThreadMember(inv.userId, inv.name, isHost = false, isMe = inv.userId == user.id))
        }
    }
    androidx.compose.material3.ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                "Members (${members.size})",
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.TextPrimary,
            )
            members.forEach { member ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LinksideColors.Card, androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    com.linkside.app.ui.components.ProfileAvatarView(name = member.name, size = 40.dp)
                    Column(Modifier.weight(1f)) {
                        Text(member.name, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                        if (member.isHost) {
                            Text("Host", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
                        }
                    }
                    if (member.isMe) {
                        Text(
                            "You",
                            color = LinksideColors.AccentLabel,
                            fontWeight = FontWeight.Bold,
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConvertedBanner(teeTimeId: String?, onOpenTeeTime: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LinksideColors.Accent.copy(alpha = 0.12f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Default.Flag, contentDescription = null, tint = LinksideColors.AccentLabel)
        Column(Modifier.weight(1f)) {
            Text("Thread converted to a Tee Time!", color = LinksideColors.TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(
                "Check your Upcoming Tee Times on Home.",
                color = LinksideColors.TextSecondary,
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            )
        }
        if (teeTimeId != null) {
            TextButton(onClick = { onOpenTeeTime(teeTimeId) }) {
                Text("View", color = LinksideColors.AccentLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
