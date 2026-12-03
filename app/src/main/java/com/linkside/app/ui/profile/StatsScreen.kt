package com.linkside.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkside.app.data.model.GolfStats
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    stats: GolfStats?,
    isLoading: Boolean,
    onBack: () -> Unit,
    onLoad: () -> Unit,
) {
    LaunchedEffect(Unit) { onLoad() }

    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "My Stats", onBack = onBack) },
    ) { padding ->
        when {
            isLoading && stats == null -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(color = LinksideColors.Accent)
                }
            }
            stats == null || !stats.hasRounds -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("No rounds yet", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                    Text(
                        "Enter hole-by-hole scores to build your handicap and stats.",
                        color = LinksideColors.TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(LinksideColors.Card)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("HANDICAP INDEX", style = MaterialTheme.typography.labelSmall, color = LinksideColors.Accent)
                        Text(
                            stats.handicapIndex?.let { String.format("%.1f", it) } ?: "—",
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Bold,
                            color = LinksideColors.TextPrimary,
                        )
                        Text(
                            stats.handicapIndex?.let { "from your last ${stats.handicapRoundsUsed} scored rounds" }
                                ?: stats.handicapProgressText
                                ?: "Upload 18-hole scorecards to track your handicap",
                            color = LinksideColors.TextTertiary,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("Rounds", "${stats.roundsPlayed}", Modifier.weight(1f))
                        StatTile("This Year", "${stats.roundsThisYear}", Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("Holes", "${stats.holesPlayed}", Modifier.weight(1f))
                        stats.avgScore?.let { StatTile("Avg Score", "$it", Modifier.weight(1f)) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        stats.bestScore?.let { StatTile("Best", "$it", Modifier.weight(1f)) }
                        stats.avgToPar?.let { StatTile("Avg vs Par", GolfStats.toParLabel(it), Modifier.weight(1f)) }
                    }
                    if (stats.par3Avg != null || stats.par4Avg != null || stats.par5Avg != null) {
                        Text("AVERAGE BY PAR", style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile("Par 3", stats.par3Avg?.let { String.format("%.1f", it) } ?: "—", Modifier.weight(1f))
                            StatTile("Par 4", stats.par4Avg?.let { String.format("%.1f", it) } ?: "—", Modifier.weight(1f))
                            StatTile("Par 5", stats.par5Avg?.let { String.format("%.1f", it) } ?: "—", Modifier.weight(1f))
                        }
                    }
                    Text("SCORING", style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Eagles", "${stats.eagles}", Modifier.weight(1f))
                        StatTile("Birdies", "${stats.birdies}", Modifier.weight(1f))
                        StatTile("Pars", "${stats.pars}", Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Bogeys", "${stats.bogeys}", Modifier.weight(1f))
                        StatTile("Doubles", "${stats.doubles}", Modifier.weight(1f))
                        StatTile("Other", "${stats.triplePlus}", Modifier.weight(1f))
                    }
                    stats.mostPlayedCourse?.let { course ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(LinksideColors.Card)
                                .padding(16.dp),
                        ) {
                            Text("MOST PLAYED", style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
                            Text(course.name, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                            Text("${course.rounds} rounds", color = LinksideColors.TextTertiary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(14.dp),
    ) {
        Text(value, fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
        Text(label, color = LinksideColors.TextTertiary, style = MaterialTheme.typography.labelSmall)
    }
}
