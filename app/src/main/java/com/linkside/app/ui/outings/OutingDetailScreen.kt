package com.linkside.app.ui.outings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.Outing
import com.linkside.app.data.model.OutingRosterEntry
import com.linkside.app.data.model.OutingSlot
import com.linkside.app.data.model.TeeTime
import com.linkside.app.data.model.User
import com.linkside.app.ui.components.CourseConditionsCard
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.SectionHeader
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutingDetailScreen(
    outing: Outing,
    user: User,
    savedGolfers: List<Friend>,
    weatherTeeTime: TeeTime?,
    isLoading: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onCancel: () -> Unit,
    onSlotClick: (String) -> Unit,
    onReassign: (OutingRosterEntry, String) -> Unit,
    onSetStatus: (OutingRosterEntry?, String) -> Unit,
    onRemove: (OutingRosterEntry) -> Unit,
    onAddGolfers: (List<Friend>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isHost = outing.isHost(user)
    var moveTarget by remember { mutableStateOf<OutingRosterEntry?>(null) }
    var showCancel by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var rosterTarget by remember { mutableStateOf<OutingRosterEntry?>(null) }
    val mine = outing.myRosterEntry(user)

    LaunchedEffect(outing.id) { onRefresh() }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = "Golf Outing",
                onBack = onBack,
                actions = {
                    if (isHost) {
                        TextButton(onClick = onEdit) {
                            Text("Edit", color = LinksideColors.AccentLabel, fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(outing.displayTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary)
                        Text(outing.courseName, style = MaterialTheme.typography.bodyMedium, color = LinksideColors.TextSecondary)
                        Text(
                            "${outing.teeTimeCount} tee times · ${outing.confirmedCount}/${outing.golfersNeeded} in",
                            style = MaterialTheme.typography.labelMedium,
                            color = LinksideColors.AccentLabel,
                        )
                    }
                }
                if (!isHost) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader(title = "YOUR RSVP", accentColor = LinksideColors.Accent)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("yes" to "In", "maybe" to "Maybe", "no" to "Out").forEach { (status, label) ->
                                    val selected = mine?.status == status
                                    Text(
                                        label,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) LinksideColors.AccentLabel else LinksideColors.Card)
                                            .clickable { onSetStatus(mine, status) }
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        color = if (selected) LinksideColors.OnGold else LinksideColors.TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
                weatherTeeTime?.let { tt ->
                    item { CourseConditionsCard(teeTime = tt, isSilver = user.isSilver) }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = "TEE TIMES", accentColor = LinksideColors.Accent)
                        outing.slots.forEach { slot ->
                            SlotCard(
                                slot = slot,
                                isHost = isHost,
                                onOpen = { onSlotClick(slot.id) },
                                onMove = { golfer -> moveTarget = golfer },
                            )
                        }
                    }
                }
                if (outing.waitlist.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(title = "WAITLIST", accentColor = LinksideColors.Gold)
                            outing.waitlist.forEach { golfer ->
                                RosterRow(
                                    golfer = golfer,
                                    trailing = if (isHost) "Seat" else null,
                                    onTrailing = if (isHost) {{ moveTarget = golfer }} else null,
                                )
                            }
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionHeader(title = "GOLFERS", accentColor = LinksideColors.Terracotta)
                            if (isHost) {
                                TextButton(onClick = { showAdd = true }) {
                                    Text("Add", color = LinksideColors.AccentLabel, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        statusGroup("In", LinksideColors.Success, outing.roster.filter { it.status == "yes" }, isHost, onMenu = { rosterTarget = it })
                        statusGroup("Maybe", LinksideColors.Terracotta, outing.maybeGolfers, isHost, onMenu = { rosterTarget = it })
                        statusGroup("Out", LinksideColors.Danger, outing.outGolfers, isHost, onMenu = { rosterTarget = it })
                        statusGroup("No reply", LinksideColors.TextTertiary, outing.roster.filter { it.status == "waiting" }, isHost, onMenu = { rosterTarget = it })
                    }
                }
                if (isHost) {
                    item {
                        Text(
                            "Cancel Outing",
                            color = LinksideColors.Danger,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showCancel = true }
                                .padding(16.dp),
                        )
                    }
                }
            }
        }
    }

    moveTarget?.let { golfer ->
        AlertDialog(
            onDismissRequest = { moveTarget = null },
            title = { Text("Move ${golfer.name} to…") },
            text = {
                Column {
                    outing.slots.forEach { slot ->
                        TextButton(onClick = {
                            onReassign(golfer, slot.id)
                            moveTarget = null
                        }) { Text(slot.title()) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { moveTarget = null }) { Text("Cancel") }
            },
        )
    }

    rosterTarget?.let { golfer ->
        AlertDialog(
            onDismissRequest = { rosterTarget = null },
            title = { Text(golfer.name) },
            text = {
                Column {
                    TextButton(onClick = { onSetStatus(golfer, "yes"); rosterTarget = null }) { Text("Mark In") }
                    TextButton(onClick = { onSetStatus(golfer, "maybe"); rosterTarget = null }) { Text("Mark Maybe") }
                    TextButton(onClick = { onSetStatus(golfer, "no"); rosterTarget = null }) { Text("Mark Out") }
                    TextButton(onClick = { onRemove(golfer); rosterTarget = null }) {
                        Text("Remove from outing", color = LinksideColors.Danger)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { rosterTarget = null }) { Text("Close") }
            },
        )
    }

    if (showCancel) {
        AlertDialog(
            onDismissRequest = { showCancel = false },
            title = { Text("Cancel this golf outing?") },
            text = { Text("This deletes all tee times and notifies everyone you invited.") },
            confirmButton = {
                TextButton(onClick = { showCancel = false; onCancel() }) {
                    Text("Cancel Outing", color = LinksideColors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancel = false }) { Text("Keep Outing") }
            },
        )
    }

    if (showAdd) {
        val already = outing.roster.mapNotNull { it.phone }.toSet()
        val candidates = savedGolfers.filter { it.phone !in already }
        var selected by remember { mutableStateOf(setOf<String>()) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add golfers") },
            text = {
                Column {
                    if (candidates.isEmpty()) {
                        Text("No more saved golfers to add.")
                    } else {
                        candidates.forEach { friend ->
                            val on = friend.phone in selected
                            Text(
                                friend.fullName,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selected = if (on) selected - friend.phone else selected + friend.phone
                                    }
                                    .padding(vertical = 8.dp),
                                fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                                color = if (on) LinksideColors.AccentLabel else LinksideColors.TextPrimary,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAddGolfers(candidates.filter { it.phone in selected })
                    showAdd = false
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun statusGroup(
    title: String,
    color: androidx.compose.ui.graphics.Color,
    entries: List<OutingRosterEntry>,
    isHost: Boolean,
    onMenu: (OutingRosterEntry) -> Unit,
) {
    if (entries.isEmpty()) return
    Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = color)
    entries.forEach { golfer ->
        RosterRow(
            golfer = golfer,
            trailing = if (isHost) "…" else null,
            onTrailing = if (isHost) {{ onMenu(golfer) }} else null,
        )
    }
}

@Composable
private fun SlotCard(
    slot: OutingSlot,
    isHost: Boolean,
    onOpen: () -> Unit,
    onMove: (OutingRosterEntry) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .clickable(onClick = onOpen)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(slot.title(), fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            Text(
                if (slot.isFull) "Full" else "${slot.openSpots} open",
                style = MaterialTheme.typography.labelMedium,
                color = if (slot.isFull) LinksideColors.TextTertiary else LinksideColors.AccentLabel,
            )
        }
        if (slot.golfers.isEmpty()) {
            Text("No one seated yet", style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextTertiary)
        } else {
            slot.golfers.forEach { golfer ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(golfer.name, color = LinksideColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
                    if (isHost) {
                        IconButton(onClick = {
                            onMove(
                                OutingRosterEntry(
                                    name = golfer.name,
                                    phone = golfer.phone,
                                    userId = golfer.userId,
                                    isHost = golfer.isHost == true,
                                    status = "yes",
                                    assignedSlotId = slot.id,
                                ),
                            )
                        }) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = "Move", tint = LinksideColors.AccentLabel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RosterRow(
    golfer: OutingRosterEntry,
    trailing: String?,
    onTrailing: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(LinksideColors.Card)
            .then(if (onTrailing != null) Modifier.clickable(onClick = onTrailing) else Modifier)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(golfer.name, color = LinksideColors.TextPrimary, fontWeight = FontWeight.Medium)
            if (golfer.isHost) {
                Text("Host", style = MaterialTheme.typography.labelSmall, color = LinksideColors.AccentLabel)
            }
        }
        if (trailing != null) {
            Text(trailing, color = LinksideColors.AccentLabel, fontWeight = FontWeight.SemiBold)
        }
    }
}
