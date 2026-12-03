package com.linkside.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsGolf
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.theme.LinksideColors

enum class ComingSoonKind {
    OnlineBooking,
    CreateTrip,
    SwingCheck,
    Simulators,
}

@Composable
fun ComingSoonScreen(
    kind: ComingSoonKind,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val (icon, tint, navTitle, title, body) = when (kind) {
        ComingSoonKind.OnlineBooking -> ComingSoonCopy(
            icon = Icons.Default.Public,
            tint = { LinksideColors.RainBlue },
            navTitle = "Book Tee Time",
            title = "Online Tee Time Booking",
            body = "We're working on letting you book real tee times at courses right inside Linkside. Hang tight — it's coming soon!",
        )
        ComingSoonKind.CreateTrip -> ComingSoonCopy(
            icon = Icons.Default.Luggage,
            tint = { LinksideColors.AccentLabel },
            navTitle = "Golf Trip",
            title = "Host a Golf Trip",
            body = "Planning and hosting multi-day golf trips is coming to Android next. Invited trips still show on the Trips tab.",
        )
        ComingSoonKind.SwingCheck -> ComingSoonCopy(
            icon = Icons.Default.SportsGolf,
            tint = { LinksideColors.Success },
            navTitle = "AI Swing Check",
            title = "AI Swing Check",
            body = "Record a swing and get coaching inside Linkside. This is coming to Android in a later update.",
        )
        ComingSoonKind.Simulators -> ComingSoonCopy(
            icon = Icons.Default.SportsEsports,
            tint = { LinksideColors.RainBlue },
            navTitle = "Simulators",
            title = "Simulator Rentals",
            body = "Parties, fundraisers, corporate outings and more. Reserve a bay with a deposit — booking on Android is coming in a later update.",
        )
    }
    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = navTitle, onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(tint().copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint(), modifier = Modifier.size(40.dp))
            }
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = LinksideColors.TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 20.dp),
            )
            Text(
                body,
                style = MaterialTheme.typography.bodyMedium,
                color = LinksideColors.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

private data class ComingSoonCopy(
    val icon: ImageVector,
    val tint: @Composable () -> androidx.compose.ui.graphics.Color,
    val navTitle: String,
    val title: String,
    val body: String,
)
