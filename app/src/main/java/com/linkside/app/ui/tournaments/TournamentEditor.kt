package com.linkside.app.ui.tournaments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.CreateTournamentRequest
import com.linkside.app.data.model.GolfCourse
import com.linkside.app.data.model.SELECTABLE_TOURNAMENT_FORMATS
import com.linkside.app.data.model.SKINS_SIDE_GAME_FORMATS
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentGrouping
import com.linkside.app.data.model.UpdateTournamentRequest
import com.linkside.app.data.model.skinsCentsFromDollars
import com.linkside.app.data.model.skinsDollarsText
import com.linkside.app.data.model.tournamentFormatLabel
import com.linkside.app.data.model.tournamentStatusLabel
import com.linkside.app.ui.theme.LinksideColors
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class TournamentFormState(
    val name: String = "",
    val dateMillis: Long = LocalDate.now().plusDays(7).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
    val courseName: String = "",
    val courseId: String? = null,
    val format: String = "stroke_play",
    val handicapFormat: String = "none",
    val maxPlayers: String = "",
    val startingHoles: String = TournamentGrouping.DEFAULT_STARTING_HOLES.toString(),
    val entryFee: String = "",
    val notes: String = "",
    val silentAuctionUrl: String = "",
    val hasStartTime: Boolean = false,
    val startHour: Int = 8,
    val startMinute: Int = 0,
    val paymentMode: String = "linkside",
    val status: String = "draft",
    val skinsEnabled: Boolean = false,
    val skinsHoles: Int = 18,
    val skinsBuyInDollars: String = "",
    val skinsVenmoHandle: String = "",
) {
    val canSubmit: Boolean
        get() = name.trim().isNotEmpty() && courseName.trim().isNotEmpty()

    val linksidePayNeedsFee: Boolean
        get() = paymentMode == "linkside" && (entryFee.toDoubleOrNull() ?: 0.0) <= 0

    val canOpen: Boolean get() = canSubmit && !linksidePayNeedsFee

    val resolvedSkinsBuyInCents: Int?
        get() = skinsCentsFromDollars(skinsBuyInDollars)

    val skinsSideGameActive: Boolean
        get() = format == "skins" || (format in SKINS_SIDE_GAME_FORMATS && skinsEnabled)

    fun startTimeLabel(): String? {
        if (!hasStartTime) return null
        val time = LocalTime.of(startHour, startMinute)
        return DateTimeFormatter.ofPattern("h:mm a", Locale.US).format(time)
    }

    private fun skinsPayloadEnabled(): Boolean? = when {
        format == "skins" -> true
        format in SKINS_SIDE_GAME_FORMATS -> skinsEnabled
        else -> false
    }

    private fun skinsPayloadHoles(): Int? =
        if (skinsSideGameActive || format == "skins") skinsHoles else null

    private fun skinsPayloadBuyIn(): Int? =
        if (skinsSideGameActive || format == "skins") resolvedSkinsBuyInCents else null

    private fun skinsPayloadVenmo(): String? {
        if (!(skinsSideGameActive || format == "skins")) return null
        val handle = skinsVenmoHandle.trim().removePrefix("@")
        return handle.ifEmpty { null }
    }

    fun toCreateRequest(status: String): CreateTournamentRequest =
        CreateTournamentRequest(
            name = name.trim(),
            date = dateMillis,
            courseName = courseName.trim(),
            courseId = courseId,
            format = format,
            handicapFormat = handicapFormat,
            maxPlayers = maxPlayers.toIntOrNull(),
            startingHoles = TournamentGrouping.resolvedStartingHoles(startingHoles.toIntOrNull()),
            entryFee = entryFee.toDoubleOrNull(),
            notes = notes.trim().ifEmpty { null },
            silentAuctionUrl = silentAuctionUrl.trim().ifEmpty { null },
            status = status,
            startTime = startTimeLabel(),
            paymentMode = paymentMode,
            skinsEnabled = skinsPayloadEnabled(),
            skinsHoles = skinsPayloadHoles(),
            skinsBuyInCents = skinsPayloadBuyIn(),
            skinsVenmoHandle = skinsPayloadVenmo(),
        )

    fun toUpdateRequest(): UpdateTournamentRequest =
        UpdateTournamentRequest(
            name = name.trim(),
            date = dateMillis,
            courseName = courseName.trim(),
            courseId = courseId,
            format = format,
            handicapFormat = handicapFormat,
            maxPlayers = maxPlayers.toIntOrNull(),
            startingHoles = TournamentGrouping.resolvedStartingHoles(startingHoles.toIntOrNull()),
            entryFee = entryFee.toDoubleOrNull(),
            notes = notes.trim().ifEmpty { null },
            silentAuctionUrl = silentAuctionUrl.trim().ifEmpty { null },
            status = status,
            startTime = startTimeLabel(),
            paymentMode = paymentMode,
            skinsEnabled = skinsPayloadEnabled(),
            skinsHoles = skinsPayloadHoles(),
            skinsBuyInCents = skinsPayloadBuyIn(),
            skinsVenmoHandle = skinsPayloadVenmo(),
        )
}

fun Tournament.toFormState(): TournamentFormState {
    val parsed = startTime?.let {
        runCatching {
            LocalTime.parse(it, DateTimeFormatter.ofPattern("h:mm a", Locale.US))
        }.getOrNull()
    }
    return TournamentFormState(
        name = name,
        dateMillis = date ?: LocalDate.now().plusDays(7).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
        courseName = courseName,
        courseId = courseId,
        format = format ?: "stroke_play",
        handicapFormat = handicapFormat ?: "none",
        maxPlayers = maxPlayers?.toString().orEmpty(),
        startingHoles = TournamentGrouping.resolvedStartingHoles(startingHoles).toString(),
        entryFee = entryFee?.let { String.format(Locale.US, "%.2f", it) }.orEmpty(),
        notes = notes.orEmpty(),
        silentAuctionUrl = silentAuctionUrl.orEmpty(),
        hasStartTime = !startTime.isNullOrBlank(),
        startHour = parsed?.hour ?: 8,
        startMinute = parsed?.minute ?: 0,
        paymentMode = paymentMode ?: "linkside",
        status = status,
        skinsEnabled = hasSkins && format != "skins",
        skinsHoles = skinsHoles ?: 18,
        skinsBuyInDollars = if ((skinsBuyInCents ?: 0) > 0) skinsDollarsText(skinsBuyInCents!!) else "",
        skinsVenmoHandle = skinsVenmoHandle.orEmpty(),
    )
}

@Composable
fun FieldLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = LinksideColors.TextSecondary,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentEditorFields(
    state: TournamentFormState,
    onChange: (TournamentFormState) -> Unit,
    courseResults: List<GolfCourse>,
    isSearchingCourse: Boolean,
    onSearchCourse: (String) -> Unit,
    onClearCourseSearch: () -> Unit,
    showStatus: Boolean = false,
    sections: Set<EditorSection> = EditorSection.entries.toSet(),
) {
    if (EditorSection.Basics in sections) {
        FieldLabel("Tournament Name")
        OutlinedTextField(
            value = state.name,
            onValueChange = { onChange(state.copy(name = it)) },
            placeholder = { Text("e.g. Spring Scramble") },
            modifier = Modifier.fillMaxWidth(),
        )
        if (showStatus) {
            FieldLabel("Status")
            OptionPicker(
                options = listOf("draft", "open", "in_progress", "complete"),
                selected = state.status,
                label = { tournamentStatusLabel(it) },
                onSelect = { onChange(state.copy(status = it)) },
            )
        }
        FieldLabel("Date")
        DateField(state.dateMillis) { onChange(state.copy(dateMillis = it)) }
        FieldLabel("Course")
        CourseSearchField(
            query = state.courseName,
            results = courseResults,
            isSearching = isSearchingCourse,
            onQueryChange = {
                onChange(state.copy(courseName = it, courseId = null))
                onSearchCourse(it)
            },
            onSelect = { course ->
                onChange(state.copy(courseName = course.name, courseId = course.placeId))
                onClearCourseSearch()
            },
        )
    }
    if (EditorSection.Format in sections) {
        FieldLabel("Format")
        val formats = if (state.format in SELECTABLE_TOURNAMENT_FORMATS) {
            SELECTABLE_TOURNAMENT_FORMATS
        } else {
            SELECTABLE_TOURNAMENT_FORMATS + state.format
        }
        OptionPicker(
            options = formats,
            selected = state.format,
            label = { tournamentFormatLabel(it) },
            onSelect = { onChange(state.copy(format = it)) },
        )
        FieldLabel("Handicap")
        OptionPicker(
            options = listOf("none", "full", "partial"),
            selected = state.handicapFormat,
            label = {
                when (it) {
                    "none" -> "No Handicap"
                    "full" -> "Full Handicap"
                    "partial" -> "Partial Handicap"
                    else -> it
                }
            },
            onSelect = { onChange(state.copy(handicapFormat = it)) },
        )
        if (state.format in SKINS_SIDE_GAME_FORMATS || state.format == "skins") {
            FieldLabel("Skins")
            if (state.format in SKINS_SIDE_GAME_FORMATS) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LinksideColors.Card)
                        .clickable { onChange(state.copy(skinsEnabled = !state.skinsEnabled)) }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Skins side game", color = LinksideColors.TextPrimary)
                    Switch(
                        checked = state.skinsEnabled,
                        onCheckedChange = { onChange(state.copy(skinsEnabled = it)) },
                    )
                }
            }
            if (state.format == "skins" || state.skinsEnabled) {
                FieldLabel("Skins holes")
                OptionPicker(
                    options = listOf("9", "18"),
                    selected = state.skinsHoles.toString(),
                    label = { it },
                    onSelect = { onChange(state.copy(skinsHoles = it.toIntOrNull() ?: 18)) },
                )
                FieldLabel("Buy-in per ${if (state.format == "scramble") "team" else "golfer"}")
                OutlinedTextField(
                    value = state.skinsBuyInDollars,
                    onValueChange = {
                        onChange(state.copy(skinsBuyInDollars = it.filter { ch -> ch.isDigit() || ch == '.' }))
                    },
                    prefix = { Text("$") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = { Text("0 for a free skins game. Max $1,000.") },
                    modifier = Modifier.fillMaxWidth(),
                )
                FieldLabel("Venmo handle (optional)")
                OutlinedTextField(
                    value = state.skinsVenmoHandle,
                    onValueChange = { onChange(state.copy(skinsVenmoHandle = it)) },
                    prefix = { Text("@") },
                    placeholder = { Text("handle") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
    if (EditorSection.Capacity in sections) {
        FieldLabel("Max Players (optional)")
        OutlinedTextField(
            value = state.maxPlayers,
            onValueChange = { onChange(state.copy(maxPlayers = it.filter { ch -> ch.isDigit() })) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        FieldLabel("Entry Fee (optional)")
        OutlinedTextField(
            value = state.entryFee,
            onValueChange = { onChange(state.copy(entryFee = it.filter { ch -> ch.isDigit() || ch == '.' })) },
            placeholder = { Text("0.00") },
            prefix = { Text("$") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
        )
        FieldLabel("How will you collect payment?")
        PaymentModePicker(state.paymentMode) { onChange(state.copy(paymentMode = it)) }
    }
    if (EditorSection.Details in sections) {
        FieldLabel("Notes (optional)")
        OutlinedTextField(
            value = state.notes,
            onValueChange = { onChange(state.copy(notes = it)) },
            placeholder = { Text("Any additional details...") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
        FieldLabel("Silent Auction Link (optional)")
        OutlinedTextField(
            value = state.silentAuctionUrl,
            onValueChange = { onChange(state.copy(silentAuctionUrl = it)) },
            placeholder = { Text("https://...") },
            modifier = Modifier.fillMaxWidth(),
        )
        FieldLabel("Shotgun Start")
        OutlinedTextField(
            value = state.startingHoles,
            onValueChange = { onChange(state.copy(startingHoles = it.filter { ch -> ch.isDigit() })) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = {
                Text("How many holes tee off at once. Max ${TournamentGrouping.MAX_STARTING_HOLES}.")
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(LinksideColors.Card)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Set a start time", modifier = Modifier.weight(1f), color = LinksideColors.TextPrimary)
            Switch(checked = state.hasStartTime, onCheckedChange = { onChange(state.copy(hasStartTime = it)) })
        }
        if (state.hasStartTime) {
            StartTimeField(state.startHour, state.startMinute) { h, m ->
                onChange(state.copy(startHour = h, startMinute = m))
            }
        }
    }
}

enum class EditorSection { Basics, Format, Capacity, Details }

@Composable
private fun OptionPicker(
    options: List<String>,
    selected: String,
    label: (String) -> String,
    onSelect: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card),
    ) {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(option) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    if (option == selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (option == selected) LinksideColors.AccentLabel else LinksideColors.TextSecondary,
                )
                Text(label(option), color = LinksideColors.TextPrimary)
            }
        }
    }
}

@Composable
private fun PaymentModePicker(selected: String, onSelect: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card),
    ) {
        listOf(
            "linkside" to ("Collect via Linkside (Stripe)" to "Players pay securely through the app"),
            "external" to ("Arranged outside of Linkside" to "Collect payment yourself (cash, Venmo, etc.)"),
        ).forEach { (mode, copy) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(mode) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    if (mode == selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (mode == selected) LinksideColors.AccentLabel else LinksideColors.TextSecondary,
                )
                Column {
                    Text(copy.first, fontWeight = FontWeight.Medium, color = LinksideColors.TextPrimary)
                    Text(copy.second, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(millis: Long, onChange: (Long) -> Unit) {
    var show by remember { mutableStateOf(false) }
    val label = remember(millis) {
        DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.getDefault())
            .format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate())
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .clickable { show = true }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), color = LinksideColors.TextPrimary)
        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = LinksideColors.AccentLabel)
    }
    if (show) {
        val picker = rememberDatePickerState(initialSelectedDateMillis = millis)
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let(onChange)
                    show = false
                }) { Text("Done") }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Cancel") } },
        ) { DatePicker(state = picker) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StartTimeField(hour: Int, minute: Int, onChange: (Int, Int) -> Unit) {
    val timeState = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = false)
    LaunchedEffect(timeState.hour, timeState.minute) { onChange(timeState.hour, timeState.minute) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TimePicker(state = timeState)
    }
}

@Composable
private fun CourseSearchField(
    query: String,
    results: List<GolfCourse>,
    isSearching: Boolean,
    onQueryChange: (String) -> Unit,
    onSelect: (GolfCourse) -> Unit,
) {
    Column {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search for a golf course") },
            supportingText = { if (isSearching) Text("Searching…") },
            modifier = Modifier.fillMaxWidth(),
        )
        if (results.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(LinksideColors.Card),
            ) {
                results.take(8).forEach { course ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(course) }
                            .padding(14.dp),
                    ) {
                        Text(course.name, fontWeight = FontWeight.Medium, color = LinksideColors.TextPrimary)
                        course.address?.takeIf { it.isNotBlank() }?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
