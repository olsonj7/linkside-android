package com.linkside.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.GolfCourse
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsGolf
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.ui.theme.LinksideColors

enum class HomeAction {
    Simulators,
    BookTeeTime,
    IdeaThread,
    Tournaments,
    GolfTrips,
    CreateTeeTime,
    CreateGolfTrip,
    CreateOuting,
    Golfers,
    FriendGroups,
    PreviousRounds,
    SwingCheck,
    Handicap,
}

private data class HomeActionItem(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val action: HomeAction,
)

@Composable
fun HomeActionCards(
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        ActionGroup(
            title = "Book",
            tint = LinksideColors.RainBlue,
            items = listOf(
                HomeActionItem(Icons.Default.SportsEsports, "Simulators", "Reserve a bay", HomeAction.Simulators),
                HomeActionItem(Icons.Default.Public, "Book Tee Time", "Online booking", HomeAction.BookTeeTime),
            ),
            onAction = onAction,
        )
        ActionGroup(
            title = "Plan",
            tint = LinksideColors.Gold,
            items = listOf(
                HomeActionItem(Icons.Default.Lightbulb, "Idea Thread", "Brainstorm a round", HomeAction.IdeaThread),
                HomeActionItem(Icons.Default.EmojiEvents, "Tournaments", "Browse & register", HomeAction.Tournaments),
                HomeActionItem(Icons.Default.Flight, "Golf Trips", "See your trips", HomeAction.GolfTrips),
            ),
            onAction = onAction,
        )
        ActionGroup(
            title = "Organize",
            tint = LinksideColors.AccentLabel,
            items = listOf(
                HomeActionItem(Icons.Default.Flag, "Tee Time", "Fill your foursome", HomeAction.CreateTeeTime),
                HomeActionItem(Icons.Default.Luggage, "Golf Trip", "Plan the getaway", HomeAction.CreateGolfTrip),
                HomeActionItem(Icons.Default.GolfCourse, "Golf Outing", "Fill multiple tee times", HomeAction.CreateOuting),
            ),
            onAction = onAction,
        )
        ActionGroup(
            title = "My Crew",
            tint = LinksideColors.Terracotta,
            items = listOf(
                HomeActionItem(Icons.Default.Person, "Golfers", "Your saved players", HomeAction.Golfers),
                HomeActionItem(Icons.Default.People, "Friend Groups", "Invite in one tap", HomeAction.FriendGroups),
            ),
            onAction = onAction,
        )
        ActionGroup(
            title = "Track & Improve",
            tint = LinksideColors.Success,
            items = listOf(
                HomeActionItem(Icons.AutoMirrored.Filled.ShowChart, "Previous Rounds", "Your round history", HomeAction.PreviousRounds),
                HomeActionItem(Icons.Default.SportsGolf, "AI Swing Check", "Record & get coaching", HomeAction.SwingCheck),
                HomeActionItem(Icons.Default.Timeline, "Handicap", "Index, rounds & scoring", HomeAction.Handicap),
            ),
            onAction = onAction,
        )
    }
}

@Composable
private fun ActionGroup(
    title: String,
    tint: Color,
    items: List<HomeActionItem>,
    onAction: (HomeAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = tint,
            letterSpacing = androidx.compose.ui.unit.TextUnit(1.2f, androidx.compose.ui.unit.TextUnitType.Sp),
        )
        items.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { item ->
                    ActionCard(
                        icon = item.icon,
                        title = item.title,
                        subtitle = item.subtitle,
                        tint = tint,
                        onClick = { onAction(item.action) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(LinksideColors.Card)
            .border(1.dp, LinksideColors.Muted, shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextTertiary)
        }
    }
}
