package com.linkside.app.ui.simulators

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.simulatorDayStatus
import com.linkside.app.ui.theme.LinksideColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

@Composable
fun SimulatorAvailabilityCalendar(
    selectedDate: String,
    takenByDate: Map<String, List<String>>,
    minDate: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = remember(selectedDate) { runCatching { LocalDate.parse(selectedDate) }.getOrNull() }
    val min = remember(minDate) { runCatching { LocalDate.parse(minDate) }.getOrNull() ?: LocalDate.now() }
    var displayedMonth by remember { mutableStateOf(YearMonth.from(selected ?: min)) }
    LaunchedEffect(selectedDate) {
        selected?.let { displayedMonth = YearMonth.from(it) }
    }
    val isAtOrBeforeMinMonth = displayedMonth <= YearMonth.from(min)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { displayedMonth = displayedMonth.minusMonths(1) },
                enabled = !isAtOrBeforeMinMonth,
            ) {
                Icon(
                    Icons.Default.ChevronLeft,
                    contentDescription = "Previous month",
                    tint = if (isAtOrBeforeMinMonth) LinksideColors.TextTertiary else LinksideColors.AccentLabel,
                )
            }
            Text(
                displayedMonth.month.getDisplayName(TextStyle.FULL, Locale.US) + " ${displayedMonth.year}",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.TextPrimary,
            )
            IconButton(onClick = { displayedMonth = displayedMonth.plusMonths(1) }) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next month", tint = LinksideColors.AccentLabel)
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf(
                DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY,
            ).forEach { dow ->
                Text(
                    dow.getDisplayName(TextStyle.NARROW, Locale.US),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = LinksideColors.TextTertiary,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        val days = monthDays(displayedMonth)
        days.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { day ->
                    Box(modifier = Modifier.weight(1f).height(44.dp), contentAlignment = Alignment.Center) {
                        if (day != null) {
                            val key = day.format(DATE_FMT)
                            val past = day.isBefore(min)
                            val status = when {
                                past -> "past"
                                else -> simulatorDayStatus(takenByDate[key].orEmpty())
                            }
                            val isSelected = key == selectedDate
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .then(
                                        if (isSelected) Modifier.border(1.5.dp, LinksideColors.Accent, RoundedCornerShape(8.dp))
                                        else Modifier,
                                    )
                                    .clickable(enabled = !past) { onSelect(key) }
                                    .padding(vertical = 4.dp)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    day.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = when {
                                        past -> LinksideColors.TextTertiary
                                        isSelected -> LinksideColors.AccentLabel
                                        else -> LinksideColors.TextPrimary
                                    },
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(dotColor(status)),
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LegendDot(LinksideColors.Success, "Open")
            LegendDot(LinksideColors.Gold, "Partial")
            LegendDot(LinksideColors.Danger, "Booked")
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextTertiary)
    }
}

@Composable
private fun dotColor(status: String): Color = when (status) {
    "available" -> LinksideColors.Success
    "partial" -> LinksideColors.Gold
    "booked" -> LinksideColors.Danger
    else -> Color.Transparent
}

private fun monthDays(month: YearMonth): List<LocalDate?> {
    val first = month.atDay(1)
    val lead = (first.dayOfWeek.value % 7) // Sunday = 0
    val cells = MutableList<LocalDate?>(lead) { null }
    for (d in 1..month.lengthOfMonth()) cells.add(month.atDay(d))
    while (cells.size % 7 != 0) cells.add(null)
    return cells
}
