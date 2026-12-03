package com.linkside.app.ui.tournaments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.LinksideApplication
import com.linkside.app.data.model.CourseWeather
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.weather.WeatherService
import com.linkside.app.ui.theme.LinksideColors
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

@Composable
fun TournamentWeatherCard(
    tournament: Tournament,
    isSilver: Boolean,
    modifier: Modifier = Modifier,
) {
    val instant = tournament.parsedInstant() ?: return
    val daysOut = ChronoUnit.DAYS.between(
        LocalDate.now(),
        instant.atZone(ZoneId.systemDefault()).toLocalDate(),
    )
    val context = LocalContext.current
    val weatherService = remember {
        val app = context.applicationContext as LinksideApplication
        WeatherService(app.linksideRepository, app)
    }
    var weather by remember(tournament.id) { mutableStateOf<CourseWeather?>(null) }
    var aiSummary by remember(tournament.id) { mutableStateOf<String?>(null) }
    var isLoading by remember(tournament.id) { mutableStateOf(true) }
    var unavailable by remember(tournament.id) { mutableStateOf(daysOut > 15) }

    LaunchedEffect(tournament.id, isSilver) {
        if (daysOut > 15) {
            unavailable = true
            isLoading = false
            return@LaunchedEffect
        }
        isLoading = true
        unavailable = false
        val fetched = runCatching {
            weatherService.fetchWeatherForCourse(
                placeId = tournament.courseId,
                name = tournament.courseName,
                forDate = instant,
            )
        }.getOrNull()
        weather = fetched
        if (fetched == null) {
            unavailable = true
        } else if (isSilver) {
            aiSummary = runCatching {
                weatherService.weatherFunSummary(tournament.courseName, instant, fetched)
            }.getOrNull()
        }
        isLoading = false
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.WbCloudy, contentDescription = null, tint = LinksideColors.AccentLabel)
            Text(
                "WEATHER",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.TextSecondary,
                modifier = Modifier.padding(start = 8.dp),
            )
            Box(Modifier.weight(1f))
            Text(
                tournament.formattedDate(),
                style = MaterialTheme.typography.labelSmall,
                color = LinksideColors.TextTertiary,
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(LinksideColors.CardBorder),
        )
        when {
            isLoading -> Box(
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator(color = LinksideColors.Accent) }
            unavailable || weather == null -> Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = LinksideColors.TextSecondary)
                Text(
                    "Forecast will be available closer to the date.",
                    style = MaterialTheme.typography.bodySmall,
                    color = LinksideColors.TextSecondary,
                )
            }
            else -> {
                val w = weather!!
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(tournament.courseName, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                    if (isSilver && !aiSummary.isNullOrBlank()) {
                        Text(
                            "AI Caddie: $aiSummary",
                            style = MaterialTheme.typography.bodySmall,
                            color = LinksideColors.TextSecondary,
                        )
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        WeatherCell(
                            icon = weatherIcon(w.weatherCode),
                            value = "${w.temperatureF.toInt()}°F",
                            label = w.conditionLabel,
                            modifier = Modifier.weight(1f),
                        )
                        WeatherDivider()
                        WeatherCell(
                            icon = Icons.Outlined.Air,
                            value = "${w.windSpeedMph.toInt()} mph",
                            label = "Wind",
                            modifier = Modifier.weight(1f),
                        )
                        WeatherDivider()
                        WeatherCell(
                            icon = Icons.Default.Umbrella,
                            value = "${w.precipProbability}%",
                            label = "Rain",
                            tint = LinksideColors.RainBlue,
                            modifier = Modifier.weight(1f),
                        )
                        WeatherDivider()
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            val scoreColor = Color(android.graphics.Color.parseColor("#${w.scoreColorHex}"))
                            Text("${w.overallScore}", fontWeight = FontWeight.Bold, color = scoreColor)
                            Text(
                                w.scoreLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = scoreColor,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherCell(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = LinksideColors.AccentLabel,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Text(value, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
        Text(label, style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
    }
}

@Composable
private fun WeatherDivider() {
    Box(
        Modifier
            .width(1.dp)
            .height(40.dp)
            .background(LinksideColors.CardBorder),
    )
}

private fun weatherIcon(code: Int): ImageVector = when (code) {
    0, 1 -> Icons.Default.WbSunny
    2 -> Icons.Default.WbCloudy
    3, 45, 48 -> Icons.Default.Cloud
    in 95..99 -> Icons.Default.Thunderstorm
    else -> Icons.Default.CloudQueue
}
