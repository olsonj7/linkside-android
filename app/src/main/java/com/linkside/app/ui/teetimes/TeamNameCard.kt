package com.linkside.app.ui.teetimes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.linkside.app.ui.theme.LinksideColors

/** Team name for a trip tee time. Saves on Done or when the field loses focus. */
@Composable
internal fun TeamNameCard(
    teamName: String?,
    canEdit: Boolean,
    onSave: (String?) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var input by remember(teamName) { mutableStateOf(teamName.orEmpty()) }
    var wasFocused by remember { mutableStateOf(false) }

    fun save() {
        val trimmed = input.trim().ifEmpty { null }
        if (trimmed != teamName?.trim()?.ifEmpty { null }) onSave(trimmed)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LinksideColors.Card)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("TEAM NAME", style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
        if (canEdit) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (wasFocused && !state.isFocused) save()
                        wasFocused = state.isFocused
                    },
                placeholder = { Text("Add a team name…") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            )
        } else {
            val name = teamName?.takeIf { it.isNotBlank() }
            Text(
                name ?: "—",
                fontWeight = FontWeight.Medium,
                color = if (name != null) LinksideColors.TextPrimary else LinksideColors.TextTertiary,
            )
        }
    }
}
