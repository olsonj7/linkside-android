package com.linkside.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.GolfCourse
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ShowChart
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

@Composable
fun HomeActionCards(
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        ActionGroup("Book", LinksideColors.RainBlue) {
            ActionCard(Icons.Default.SportsEsports, "Simulators", "Reserve a bay", LinksideColors.RainBlue) {
                onAction(HomeAction.Simulators)
            }
            ActionCard(Icons.Default.Public, "Book Tee Time", "Online booking", LinksideColors.RainBlue) {
                onAction(HomeAction.BookTeeTime)
            }
        }
        ActionGroup("Plan", LinksideColors.Gold) {
            ActionCard(Icons.Default.Lightbulb, "Idea Thread", "Brainstorm a round", LinksideColors.Gold) {
                onAction(HomeAction.IdeaThread)
            }
            ActionCard(Icons.Default.EmojiEvents, "Tournaments", "Browse & register", LinksideColors.Gold) {
                onAction(HomeAction.Tournaments)
            }
            ActionCard(Icons.Default.Flight, "Golf Trips", "See your trips", LinksideColors.Gold) {
                onAction(HomeAction.GolfTrips)
            }
        }
        ActionGroup("Organize", LinksideColors.AccentLabel) {
            ActionCard(Icons.Default.Flag, "Tee Time", "Fill your foursome", LinksideColors.AccentLabel) {
                onAction(HomeAction.CreateTeeTime)
            }
            ActionCard(Icons.Default.Luggage, "Golf Trip", "Plan the getaway", LinksideColors.AccentLabel) {
                onAction(HomeAction.CreateGolfTrip)
            }
            ActionCard(Icons.Default.GolfCourse, "Golf Outing", "Fill multiple tee times", LinksideColors.AccentLabel) {
                onAction(HomeAction.CreateOuting)
            }
        }
        ActionGroup("My Crew", LinksideColors.Terracotta) {
            ActionCard(Icons.Default.Person, "Golfers", "Your saved players", LinksideColors.Terracotta) {
                onAction(HomeAction.Golfers)
            }
            ActionCard(Icons.Default.People, "Friend Groups", "Invite in one tap", LinksideColors.Terracotta) {
                onAction(HomeAction.FriendGroups)
            }
        }
        ActionGroup("Track & Improve", LinksideColors.Success) {
            ActionCard(Icons.Default.ShowChart, "Previous Rounds", "Your round history", LinksideColors.Success) {
                onAction(HomeAction.PreviousRounds)
            }
            ActionCard(Icons.Default.SportsGolf, "AI Swing Check", "Record & get coaching", LinksideColors.Success) {
                onAction(HomeAction.SwingCheck)
            }
            ActionCard(Icons.Default.Timeline, "Handicap", "Index, rounds & scoring", LinksideColors.Success) {
                onAction(HomeAction.Handicap)
            }
        }
    }
}

@Composable
private fun ActionGroup(
    title: String,
    tint: Color,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = tint,
            letterSpacing = androidx.compose.ui.unit.TextUnit(1.2f, androidx.compose.ui.unit.TextUnitType.Sp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            content()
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
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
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
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
        }
    }
}
