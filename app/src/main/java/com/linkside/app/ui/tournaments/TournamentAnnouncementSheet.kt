package com.linkside.app.ui.tournaments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentAnnouncementSheet(
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onPost: (String) -> Unit,
) {
    var message by remember { mutableStateOf("") }
    val remaining = 1000 - message.length
    val canPost = message.trim().isNotEmpty() && remaining >= 0 && !isSaving
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = LinksideColors.Primary,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(LinksideColors.Accent.copy(alpha = 0.08f))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Campaign, contentDescription = null, tint = LinksideColors.AccentLabel)
                Column {
                    Text("Post Announcement", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                    Text("All participants will be notified via push and SMS.", style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                }
            }
            OutlinedTextField(
                value = message,
                onValueChange = { if (it.length <= 1000) message = it },
                placeholder = { Text("Type your announcement here…") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
            )
            Text(
                remaining.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (remaining < 50) LinksideColors.Danger else LinksideColors.TextTertiary,
                modifier = Modifier.align(Alignment.End),
            )
            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage, color = LinksideColors.Danger, style = MaterialTheme.typography.bodySmall)
            }
            PrimaryButton(
                title = if (isSaving) "Posting…" else "Post Announcement",
                onClick = { onPost(message.trim()) },
                enabled = canPost,
            )
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
        }
    }
}
