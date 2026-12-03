package com.linkside.app.ui.components

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.linkside.app.push.PushNotificationHelper
import com.linkside.app.ui.theme.LinksideColors

private const val PREFS = "push_off_banner"
private const val KEY_DISMISSED_AT = "dismissed_at_ms"
private const val SNOOZE_MS = 7L * 24 * 60 * 60 * 1000

/**
 * Home-screen nudge when notifications are off. Dismissal snoozes for 7 days (matches iOS).
 *
 * [onEnabled] fires when the user turns notifications back on (e.g. from Settings) so the
 * caller can re-register the FCM token.
 */
@Composable
fun PushOffBanner(
    onEnabled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var denied by remember { mutableStateOf(false) }
    var snoozed by remember { mutableStateOf(isSnoozed(context)) }

    fun refresh() {
        val nowDenied = !PushNotificationHelper.canPostNotifications(context)
        if (denied && !nowDenied) {
            onEnabled()
        }
        denied = nowDenied
        snoozed = isSnoozed(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        refresh()
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (!denied || snoozed) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            Icons.Default.NotificationsOff,
            contentDescription = null,
            tint = LinksideColors.Gold,
            modifier = Modifier.size(22.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                "Notifications are off",
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "You'll miss trip invites, RSVPs and tee-time reminders.",
                color = LinksideColors.TextSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                "Turn on in Settings",
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.AccentLabel,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clickable {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        runCatching { context.startActivity(intent) }
                    },
            )
        }
        IconButton(
            onClick = {
                context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
                    .edit()
                    .putLong(KEY_DISMISSED_AT, System.currentTimeMillis())
                    .apply()
                snoozed = true
            },
            modifier = Modifier.size(32.dp),
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Dismiss",
                tint = LinksideColors.TextSecondary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

private fun isSnoozed(context: android.content.Context): Boolean {
    val dismissedAt = context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
        .getLong(KEY_DISMISSED_AT, 0L)
    if (dismissedAt <= 0L) return false
    return System.currentTimeMillis() - dismissedAt < SNOOZE_MS
}
