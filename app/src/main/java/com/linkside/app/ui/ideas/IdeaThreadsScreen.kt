package com.linkside.app.ui.ideas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.linkside.app.data.model.IdeaThread
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaThreadsScreen(
    threads: List<IdeaThread>,
    currentUserId: String,
    isLoading: Boolean,
    onBack: () -> Unit,
    onThreadClick: (String) -> Unit,
    onCreateClick: () -> Unit,
    onDeleteThread: (IdeaThread) -> Unit,
    onLeaveThread: (IdeaThread) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDelete by remember { mutableStateOf<IdeaThread?>(null) }
    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Idea Threads", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateClick,
                containerColor = LinksideColors.Accent,
            ) {
                Icon(Icons.Default.Add, contentDescription = "New thread", tint = LinksideColors.OnGold)
            }
        },
    ) { padding ->
        if (threads.isEmpty() && !isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    "No idea threads yet",
                    fontWeight = FontWeight.SemiBold,
                    color = LinksideColors.TextPrimary,
                )
                Text(
                    "Brainstorm a round with your crew — no commitment yet.",
                    color = LinksideColors.TextSecondary,
                )
                PrimaryButton(title = "Start a Thread", onClick = onCreateClick)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(threads, key = { it.id }) { thread ->
                    IdeaThreadRow(
                        thread = thread,
                        isCreator = thread.creatorId == currentUserId,
                        onClick = { onThreadClick(thread.id) },
                        onDelete = { pendingDelete = thread },
                        onLeave = { onLeaveThread(thread) },
                    )
                }
            }
        }
    }

    pendingDelete?.let { thread ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete Thread?") },
            text = { Text("\"${thread.name}\" and all its messages will be permanently deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteThread(thread)
                        pendingDelete = null
                    },
                ) { Text("Delete", color = LinksideColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun IdeaThreadRow(
    thread: IdeaThread,
    isCreator: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onLeave: () -> Unit,
) {
    val formatter = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
    val updated = Instant.ofEpochMilli(thread.updatedAt.toLong())
        .atZone(ZoneId.systemDefault())
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(thread.name, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                Text(
                    if (thread.isBrainstorming) "Brainstorming" else "Converted",
                    style = MaterialTheme.typography.labelSmall,
                    color = LinksideColors.AccentLabel,
                )
            }
            Text(
                "${thread.invitees.size + 1} member${if (thread.invitees.size == 0) "" else "s"} · Updated ${formatter.format(updated)}",
                style = MaterialTheme.typography.bodySmall,
                color = LinksideColors.TextSecondary,
            )
        }
        TextButton(onClick = if (isCreator) onDelete else onLeave) {
            Text(
                if (isCreator) "Delete" else "Leave",
                color = LinksideColors.Danger,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
