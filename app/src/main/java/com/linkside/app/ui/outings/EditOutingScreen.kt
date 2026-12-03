package com.linkside.app.ui.outings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.Outing
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditOutingScreen(
    outing: Outing,
    isLoading: Boolean,
    onBack: () -> Unit,
    onSave: (name: String?, date: Instant, slotTimes: List<Instant>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val zone = ZoneId.systemDefault()
    var name by remember { mutableStateOf(outing.name.orEmpty()) }
    var day by remember {
        mutableStateOf(
            outing.startInstant()?.atZone(zone)?.toLocalDate() ?: LocalDate.now(),
        )
    }
    var times by remember {
        mutableStateOf(
            outing.slots.mapNotNull { it.dateInstant()?.atZone(zone)?.toLocalTime() }
                .ifEmpty { listOf(LocalTime.of(9, 0)) },
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var editingTimeIndex by remember { mutableStateOf<Int?>(null) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a") }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Edit Outing", onBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text("Name (optional)", color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 60) name = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("e.g. Member-Guest") },
                )
            }
            item {
                Text("Date", color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    day.format(dateFormatter),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(LinksideColors.Card)
                        .clickable { showDatePicker = true }
                        .padding(16.dp),
                    color = LinksideColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            itemsIndexed(times) { index, time ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(LinksideColors.Card)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Tee ${index + 1}  ${time.format(timeFormatter)}",
                        modifier = Modifier
                            .weight(1f)
                            .clickable { editingTimeIndex = index }
                            .padding(12.dp),
                        color = LinksideColors.TextPrimary,
                        fontWeight = FontWeight.Medium,
                    )
                    if (times.size > 1) {
                        IconButton(onClick = { times = times.filterIndexed { i, _ -> i != index } }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove", tint = LinksideColors.Danger)
                        }
                    }
                }
            }
            item {
                if (times.size < 12) {
                    TextButton(onClick = {
                        val last = times.lastOrNull() ?: LocalTime.of(9, 0)
                        times = times + last.plusMinutes(10)
                    }) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = LinksideColors.AccentLabel)
                        Text("Add tee time", color = LinksideColors.AccentLabel, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text(
                    "${times.size * 4} golfers needed",
                    style = MaterialTheme.typography.bodySmall,
                    color = LinksideColors.TextSecondary,
                )
            }
            item {
                PrimaryButton(
                    title = if (isLoading) "Saving…" else "Save",
                    onClick = {
                        val slotInstants = times.map { time ->
                            day.atTime(time).atZone(zone).toInstant()
                        }
                        val dayInstant = day.atStartOfDay(zone).toInstant()
                        onSave(name.trim().takeIf { it.isNotEmpty() }, dayInstant, slotInstants)
                    },
                    enabled = !isLoading && times.isNotEmpty(),
                )
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = day.atStartOfDay(zone).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        day = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) { DatePicker(state = state) }
    }

    editingTimeIndex?.let { index ->
        val time = times[index]
        val state = rememberTimePickerState(initialHour = time.hour, initialMinute = time.minute, is24Hour = false)
        AlertTimePicker(
            state = state,
            onDismiss = { editingTimeIndex = null },
            onConfirm = {
                times = times.toMutableList().also {
                    it[index] = LocalTime.of(state.hour, state.minute)
                }
                editingTimeIndex = null
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlertTimePicker(
    state: androidx.compose.material3.TimePickerState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onConfirm) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        text = { TimePicker(state = state) },
    )
}
