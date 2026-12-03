package com.linkside.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.User
import com.linkside.app.ui.theme.LinksideColors

private const val DEFAULT_ROUND_MILLIS = 4 * 60 * 60 * 1000L

/** "Add to Calendar" + "Directions to Course" (Silver). */
@Composable
fun CalendarAndDirectionsButtons(
    user: User?,
    title: String,
    startMillis: Long,
    location: String,
    modifier: Modifier = Modifier,
    /** Defaults to start + 4 hours (typical round). */
    endMillis: Long? = null,
    notes: String? = null,
    showDirections: Boolean = true,
) {
    val context = LocalContext.current
    val unlocked = user.hasTier(Tier.Silver)
    var showUpsell by remember { mutableStateOf(false) }

    if (showUpsell) TierUpsellSheet(Tier.Silver) { showUpsell = false }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ActionButton(
            icon = Icons.Default.EventAvailable,
            label = "Add to Calendar",
            locked = !unlocked,
            onClick = {
                if (unlocked) {
                    addToCalendar(context, title, startMillis, endMillis ?: (startMillis + DEFAULT_ROUND_MILLIS), location, notes)
                } else {
                    showUpsell = true
                }
            },
        )
        if (showDirections) {
            ActionButton(
                icon = Icons.Default.Map,
                label = "Directions to Course",
                locked = !unlocked,
                onClick = { if (unlocked) openDirections(context, location) else showUpsell = true },
            )
        }
    }
}

@Composable
private fun ActionButton(icon: ImageVector, label: String, locked: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Accent.copy(alpha = 0.10f))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = LinksideColors.AccentLabel)
        Text(label, color = LinksideColors.AccentLabel, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        if (locked) {
            TierBadge(Tier.Silver)
        } else {
            Icon(
                Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                tint = LinksideColors.TextSecondary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

private fun addToCalendar(
    context: Context,
    title: String,
    startMillis: Long,
    endMillis: Long,
    location: String,
    notes: String?,
) {
    val intent = Intent(Intent.ACTION_INSERT)
        .setData(CalendarContract.Events.CONTENT_URI)
        .putExtra(CalendarContract.Events.TITLE, title)
        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
        .putExtra(CalendarContract.Events.EVENT_LOCATION, location)
        .apply { notes?.let { putExtra(CalendarContract.Events.DESCRIPTION, it) } }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No calendar app found", Toast.LENGTH_SHORT).show()
    }
}

private fun openDirections(context: Context, destination: String) {
    val encoded = Uri.encode(destination)
    val geo = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded"))
    val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded"))
    for (intent in listOf(geo, web)) {
        try {
            context.startActivity(intent)
            return
        } catch (_: ActivityNotFoundException) {
        }
    }
    Toast.makeText(context, "No maps app found", Toast.LENGTH_SHORT).show()
}
