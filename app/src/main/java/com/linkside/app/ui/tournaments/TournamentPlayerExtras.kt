package com.linkside.app.ui.tournaments

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.linkside.app.data.model.TournamentAnnouncement
import com.linkside.app.data.model.TournamentPrizeHole
import com.linkside.app.data.model.TournamentSponsor
import com.linkside.app.ui.theme.LinksideColors

@Composable
fun TournamentSponsorStrip(
    sponsors: List<TournamentSponsor>,
    modifier: Modifier = Modifier,
) {
    if (sponsors.isEmpty()) return
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "SPONSORS",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = LinksideColors.TextSecondary,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            sponsors.forEach { sponsor ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (!sponsor.logoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = sponsor.logoUrl,
                            contentDescription = sponsor.companyName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .width(72.dp)
                                .height(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(LinksideColors.Muted),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .width(72.dp)
                                .height(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(LinksideColors.Accent.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                sponsor.companyName.take(2).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = LinksideColors.AccentLabel,
                            )
                        }
                    }
                    Text(
                        sponsor.companyName,
                        style = MaterialTheme.typography.labelSmall,
                        color = LinksideColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(72.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun TournamentPrizeHolesCard(
    prizeHoles: List<TournamentPrizeHole>,
    modifier: Modifier = Modifier,
) {
    if (prizeHoles.isEmpty()) return
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = LinksideColors.AccentLabel)
            Text(
                "PRIZE HOLES",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.TextSecondary,
            )
        }
        prizeHoles.sortedBy { it.holeNumber }.forEach { hole ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (!hole.prizeLink.isNullOrBlank()) {
                            Modifier.clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(hole.prizeLink)))
                                }
                            }
                        } else Modifier,
                    ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(LinksideColors.Accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${hole.holeNumber}",
                        fontWeight = FontWeight.Bold,
                        color = LinksideColors.AccentLabel,
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(hole.prizeType, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                    hole.prizeDescription?.takeIf { it.isNotBlank() }?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary, maxLines = 1)
                    }
                }
                hole.winnerName?.takeIf { it.isNotBlank() }?.let { winner ->
                    Text(
                        winner,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = LinksideColors.Success,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(LinksideColors.Success.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun TournamentAnnouncementsCard(
    announcements: List<TournamentAnnouncement>,
    modifier: Modifier = Modifier,
    onPost: (() -> Unit)? = null,
) {
    if (announcements.isEmpty() && onPost == null) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Campaign, contentDescription = null, tint = LinksideColors.AccentLabel)
            Text(
                "ANNOUNCEMENTS",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.TextSecondary,
            )
            Spacer(modifier = Modifier.weight(1f))
            if (onPost != null) {
                Text(
                    "Post",
                    color = LinksideColors.AccentLabel,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable(onClick = onPost),
                )
            }
        }
        if (announcements.isEmpty()) {
            Text("No announcements yet.", color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
        announcements.forEach { announcement ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(LinksideColors.Muted.copy(alpha = 0.4f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(announcement.message, color = LinksideColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
                announcement.formattedDate().takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextTertiary)
                }
            }
        }
    }
}
