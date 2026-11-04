package com.linkside.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.InviteStatus
import com.linkside.app.ui.theme.LinksideColors

/**
 * Optional note prompt shown when a golfer RSVPs to a tee time or golf trip.
 * The note is posted to the event chat ("Steve says maybe. Asking his wife.").
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RsvpNoteSheet(
    status: InviteStatus,
    /** "tee time" or "trip" — used in the helper copy. */
    eventKind: String,
    onDismiss: () -> Unit,
    onSend: (note: String?, notifyOnYes: Boolean) -> Unit,
    /** Shows the "notify me when other golfers say yes" toggle (tee times). */
    showNotifyToggle: Boolean = false,
    initialNotifyOnYes: Boolean = true,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var note by remember { mutableStateOf("") }
    var notifyOnYes by remember { mutableStateOf(initialNotifyOnYes) }
    val trimmed = note.trim()

    val headline = when (status) {
        InviteStatus.YES -> "You're in! 🏌️"
        InviteStatus.MAYBE -> "You're a maybe 🤔"
        InviteStatus.NO -> "You're out"
        else -> "Your response"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LinksideColors.Primary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                headline,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = LinksideColors.TextPrimary,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "ADD A NOTE (OPTIONAL)",
                    style = MaterialTheme.typography.labelSmall,
                    color = LinksideColors.TextSecondary,
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. Asking the wife, kids' game, out of town…") },
                    minLines = 1,
                    maxLines = 4,
                )
                Text(
                    "Shared in the $eventKind chat so your crew sees the context.",
                    style = MaterialTheme.typography.bodySmall,
                    color = LinksideColors.TextSecondary,
                )
            }

            if (showNotifyToggle) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Let me know when other golfers say yes", color = LinksideColors.TextPrimary)
                        Text(
                            "Get a heads-up as others RSVP yes — handy for deciding if you're in.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LinksideColors.TextSecondary,
                        )
                    }
                    Switch(
                        checked = notifyOnYes,
                        onCheckedChange = { notifyOnYes = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = LinksideColors.Accent),
                    )
                }
            }

            AccentPrimaryButton(
                title = if (trimmed.isEmpty()) "Send Response" else "Send with Note",
                onClick = { onSend(trimmed.ifEmpty { null }, notifyOnYes) },
            )
        }
    }
}
