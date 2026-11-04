package com.linkside.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SportsGolf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.User
import com.linkside.app.ui.theme.LinksideColors

/**
 * Paid tiers, mirroring iOS (Silver = "Linkside Plus", Gold = "Linkside Events").
 *
 * Every Silver/Gold feature must check [User.hasTier] and show [TierUpsellSheet] when it
 * fails. While `FeatureFlags.SUBSCRIPTIONS_ENABLED` is false every check passes, so the
 * gates stay dormant until paid tiers are switched on.
 */
enum class Tier(val productName: String, val badge: String) {
    Silver("Linkside Plus", "Plus"),
    Gold("Linkside Events", "Events"),
}

fun User?.hasTier(tier: Tier): Boolean = when (tier) {
    Tier.Silver -> this?.isSilver == true
    Tier.Gold -> this?.isGold == true
}

/** Small "Plus" / "Events" chip shown next to a locked feature. */
@Composable
fun TierBadge(tier: Tier, modifier: Modifier = Modifier) {
    Text(
        tier.badge,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(LinksideColors.Accent.copy(alpha = 0.15f))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        color = LinksideColors.AccentLabel,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TierUpsellSheet(tier: Tier, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val (tagline, features) = when (tier) {
        Tier.Silver -> "AI tools, golf trips, and more for serious golfers." to listOf(
            Icons.Default.Flight to "Golf trips — plan and host multi-day outings",
            Icons.Default.Groups to "Unlimited friend groups",
            Icons.Default.SportsGolf to "AI swing analysis with pose detection & coaching",
            Icons.Default.DocumentScanner to "AI scorecard scanner",
            Icons.Default.FormatListNumbered to "Hole-by-hole score entry",
            Icons.Default.AutoAwesome to "AI round recap — shareable story of your round",
            Icons.Default.Cloud to "AI weather summary for course conditions",
            Icons.Default.CalendarMonth to "Add to Calendar & directions to course",
        )
        Tier.Gold -> "Run tournaments, collect entry fees, and manage your event." to listOf(
            Icons.Default.EmojiEvents to "Tournament creation & management",
            Icons.Default.ViewModule to "Group & cart assignments",
            Icons.Default.Payments to "Entry fee collection",
            Icons.Default.FormatListNumbered to "Leagues (coming soon)",
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LinksideColors.Primary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = LinksideColors.AccentLabel)
                    Text(
                        tier.productName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = LinksideColors.TextPrimary,
                    )
                }
                Text(tagline, color = LinksideColors.TextSecondary)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(LinksideColors.Card)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                features.forEach { (icon, text) -> FeatureRow(icon, text) }
            }

            Text(
                "Upgrades aren't available in the Android app yet.",
                modifier = Modifier.fillMaxWidth(),
                color = LinksideColors.TextSecondary,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, contentDescription = null, tint = LinksideColors.AccentLabel, modifier = Modifier.size(20.dp))
        Text(text, color = LinksideColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
    }
}
