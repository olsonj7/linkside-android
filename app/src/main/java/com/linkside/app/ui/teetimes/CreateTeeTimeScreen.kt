package com.linkside.app.ui.teetimes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.AUTOPILOT_INTERVAL_DAYS
import com.linkside.app.data.model.FavoriteCourse
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.FriendGroup
import com.linkside.app.data.model.GolfCourse
import com.linkside.app.data.model.PlayFormat
import com.linkside.app.data.model.TeeTimeWindow
import com.linkside.app.data.model.User
import com.linkside.app.data.model.autopilotIntervalHours
import com.linkside.app.data.model.autopilotIntervalLabel
import com.linkside.app.data.model.canArmAutopilot
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.components.SecondaryButton
import com.linkside.app.ui.components.Tier
import com.linkside.app.ui.components.TierUpsellSheet
import com.linkside.app.ui.components.hasTier
import com.linkside.app.ui.theme.LinksideColors
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private enum class TimeMode { Specific, Flexible }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTeeTimeScreen(
    savedGolfers: List<Friend>,
    friendGroups: List<FriendGroup>,
    defaultGroupSize: Int,
    courseResults: List<GolfCourse>,
    isSearching: Boolean,
    isLoading: Boolean,
    onBack: () -> Unit,
    onSearchCourses: (String) -> Unit,
    onClearCourseSearch: () -> Unit = {},
    onToggleFavoriteCourse: (GolfCourse) -> Unit = {},
    onCreate: (
        courseName: String,
        courseId: String?,
        date: Instant,
        golfersNeeded: Int,
        invites: List<Friend>,
        timeMode: String,
        timeWindows: List<String>,
        playFormat: String?,
        greenFee: Double?,
        holesCount: Int,
        roundName: String?,
        sendInvites: Boolean,
        autopilotEnabled: Boolean,
        autopilotIntervalHours: Int?,
        autopilotGroupIds: List<String>,
    ) -> Unit,
    modifier: Modifier = Modifier,
    user: User? = null,
    favoriteCourses: List<FavoriteCourse> = emptyList(),
    contactStatuses: Map<String, com.linkside.app.data.model.ContactStatus> = emptyMap(),
    isOuting: Boolean = false,
    onCreateOuting: (
        courseName: String,
        courseId: String?,
        date: Instant,
        name: String?,
        slotTimes: List<Instant>,
        invites: List<Friend>,
    ) -> Unit = { _, _, _, _, _, _ -> },
) {
    var courseQuery by remember { mutableStateOf("") }
    var selectedCourse by remember { mutableStateOf<GolfCourse?>(null) }
    var teeDate by remember { mutableStateOf(LocalDate.now().plusDays(1)) }
    var teeTime by remember { mutableStateOf(LocalTime.of(18, 30)) }
    var timeMode by remember { mutableStateOf(TimeMode.Specific) }
    var selectedWindows by remember { mutableStateOf(setOf(TeeTimeWindow.ANY)) }
    var golfersNeeded by remember { mutableIntStateOf(defaultGroupSize.coerceIn(1, 20)) }
    var teeTimeCount by remember { mutableIntStateOf(2) }
    var outingTimes by remember { mutableStateOf(listOf(LocalTime.of(9, 0), LocalTime.of(9, 10))) }
    var outingTimeIndex by remember { mutableStateOf<Int?>(null) }
    var holesCount by remember { mutableIntStateOf(18) }
    var roundName by remember { mutableStateOf("") }
    var selectedPhones by remember { mutableStateOf(setOf<String>()) }
    var selectedFormat by remember { mutableStateOf<PlayFormat?>(null) }
    var greenFeeText by remember { mutableStateOf("") }
    var showFriendPicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showPastDateAlert by remember { mutableStateOf(false) }
    var pendingSendInvites by remember { mutableStateOf<Boolean?>(null) }
    var autopilotEnabled by remember { mutableStateOf(false) }
    var autopilotIntervalDays by remember { mutableStateOf(1.0) }
    var showAutopilotUpsell by remember { mutableStateOf(false) }
    var showIntervalPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onClearCourseSearch()
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a") }
    val trimmedQuery = courseQuery.trim()
    val favoritePlaceIds = remember(favoriteCourses) { favoriteCourses.map { it.placeId }.toSet() }
    val filteredFavorites = remember(favoriteCourses, trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            emptyList()
        } else {
            favoriteCourses.filter { it.name.contains(trimmedQuery, ignoreCase = true) }
        }
    }
    val filteredFavoritePlaceIds = remember(filteredFavorites) { filteredFavorites.map { it.placeId }.toSet() }
    val searchResultsExcludingFavorites = remember(courseResults, filteredFavoritePlaceIds) {
        courseResults.filterNot { it.placeId in filteredFavoritePlaceIds }
    }
    val showFavorites = selectedCourse == null && filteredFavorites.isNotEmpty()
    val showSearchResults = selectedCourse == null &&
        trimmedQuery.length >= 2 &&
        searchResultsExcludingFavorites.isNotEmpty()
    val showCourseDropdown = showFavorites || showSearchResults

    val selectedFriends = remember(savedGolfers, friendGroups, selectedPhones) {
        val seen = mutableSetOf<String>()
        val combined = mutableListOf<Friend>()
        (friendGroups.flatMap { it.members } + savedGolfers).forEach { friend ->
            if (seen.add(friend.phone)) combined.add(friend)
        }
        combined.filter { it.phone in selectedPhones }
    }

    val isSilver = user.hasTier(Tier.Silver)
    val autopilotActive = !isOuting && canArmAutopilot(
        sendInvites = true,
        autopilotEnabled = autopilotEnabled,
        isSilver = isSilver,
        groupCount = friendGroups.size,
    )
    val canSend = selectedCourse != null && (isOuting || selectedPhones.isNotEmpty() || autopilotActive) && !isLoading
    val canSaveWithoutInviting = selectedCourse != null && !isLoading

    fun syncOutingTimes(count: Int) {
        val next = outingTimes.toMutableList()
        while (next.size < count) {
            val last = next.lastOrNull() ?: LocalTime.of(9, 0)
            next.add(last.plusMinutes(10))
        }
        while (next.size > count) next.removeAt(next.lastIndex)
        outingTimes = next
        teeTimeCount = count
    }

    fun createTeeTime(sendInvites: Boolean, force: Boolean = false) {
        val course = selectedCourse ?: return
        val instant = teeDate.atTime(teeTime).atZone(ZoneId.systemDefault()).toInstant()
        if (instant.isBefore(Instant.now()) && !force) {
            pendingSendInvites = sendInvites
            showPastDateAlert = true
            return
        }
        val greenFee = greenFeeText.trim().toDoubleOrNull()
        val apiTimeMode = if (timeMode == TimeMode.Specific) "specific" else "flexible"
        val windows = if (timeMode == TimeMode.Flexible) {
            selectedWindows.map { it.raw }
        } else {
            emptyList()
        }
        if (isOuting) {
            val slots = outingTimes.map { time ->
                teeDate.atTime(time).atZone(ZoneId.systemDefault()).toInstant()
            }
            val earliest = slots.minOrNull() ?: instant
            if (earliest.isBefore(Instant.now()) && !force) {
                pendingSendInvites = sendInvites
                showPastDateAlert = true
                return
            }
            onCreateOuting(
                course.name,
                course.placeId,
                teeDate.atStartOfDay(ZoneId.systemDefault()).toInstant(),
                roundName.trim().takeIf { it.isNotEmpty() },
                slots,
                selectedFriends,
            )
            return
        }
        val armAutopilot = canArmAutopilot(
            sendInvites = sendInvites,
            autopilotEnabled = autopilotEnabled,
            isSilver = isSilver,
            groupCount = friendGroups.size,
        )
        onCreate(
            course.name,
            course.placeId,
            instant,
            golfersNeeded,
            selectedFriends,
            apiTimeMode,
            windows,
            selectedFormat?.raw,
            greenFee,
            holesCount,
            roundName.trim().takeIf { it.isNotEmpty() },
            sendInvites,
            armAutopilot,
            if (armAutopilot) autopilotIntervalHours(autopilotIntervalDays) else null,
            if (armAutopilot) friendGroups.map { it.id } else emptyList(),
        )
    }

    fun selectCourse(course: GolfCourse) {
        selectedCourse = course
        courseQuery = course.name
        onClearCourseSearch()
    }

    if (showFriendPicker) {
        InviteGolfersSheet(
            groups = friendGroups,
            savedGolfers = savedGolfers,
            selectedPhones = selectedPhones,
            onSelectionChange = { selectedPhones = it },
            onDismiss = { showFriendPicker = false },
            contactStatuses = contactStatuses,
        )
    }

    if (showDatePicker) {
        // Material DatePicker works in UTC (millis = UTC midnight of the picked day),
        // so seed and read the value in UTC to avoid an off-by-one date shift.
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = teeDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            teeDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("Done", color = LinksideColors.AccentLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = LinksideColors.TextSecondary)
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    outingTimeIndex?.let { index ->
        val current = outingTimes.getOrNull(index) ?: LocalTime.of(9, 0)
        val outingPickerState = rememberTimePickerState(
            initialHour = current.hour,
            initialMinute = current.minute,
        )
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { outingTimeIndex = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        outingTimes = outingTimes.toMutableList().also {
                            if (index in it.indices) {
                                it[index] = LocalTime.of(outingPickerState.hour, outingPickerState.minute)
                            }
                        }
                        outingTimeIndex = null
                    },
                ) { Text("Done", color = LinksideColors.AccentLabel) }
            },
            dismissButton = {
                TextButton(onClick = { outingTimeIndex = null }) {
                    Text("Cancel", color = LinksideColors.TextSecondary)
                }
            },
            title = { Text("Tee ${index + 1} time") },
            text = { TimePicker(state = outingPickerState) },
        )
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = teeTime.hour,
            initialMinute = teeTime.minute,
        )
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        teeTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    },
                ) {
                    Text("Done", color = LinksideColors.AccentLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel", color = LinksideColors.TextSecondary)
                }
            },
            text = { TimePicker(state = timePickerState) },
        )
    }

    if (showAutopilotUpsell) {
        TierUpsellSheet(Tier.Silver) { showAutopilotUpsell = false }
    }

    if (showIntervalPicker) {
        AlertDialog(
            onDismissRequest = { showIntervalPicker = false },
            title = { Text("Wait between groups") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AUTOPILOT_INTERVAL_DAYS.forEach { days ->
                        val selected = days == autopilotIntervalDays
                        Text(
                            text = autopilotIntervalLabel(days),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) LinksideColors.Accent.copy(alpha = 0.18f) else LinksideColors.Card)
                                .clickable {
                                    autopilotIntervalDays = days
                                    showIntervalPicker = false
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            color = if (selected) LinksideColors.AccentLabel else LinksideColors.TextPrimary,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIntervalPicker = false }) {
                    Text("Done", color = LinksideColors.AccentLabel)
                }
            },
        )
    }

    if (showPastDateAlert) {
        AlertDialog(
            onDismissRequest = {
                showPastDateAlert = false
                pendingSendInvites = null
            },
            title = { Text("Tee Time in the Past") },
            text = { Text("You are creating a tee time in the past. Are you sure?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val sendInvites = pendingSendInvites ?: false
                        showPastDateAlert = false
                        pendingSendInvites = null
                        createTeeTime(sendInvites = sendInvites, force = true)
                    },
                ) { Text("Save Anyway", color = LinksideColors.Danger) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPastDateAlert = false
                        pendingSendInvites = null
                    },
                ) { Text("Cancel", color = LinksideColors.AccentLabel) }
            },
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = if (isOuting) "Golf Outing" else "New Tee Time", onBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isOuting) "Plan a Golf Outing" else "Create Tee Time",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = LinksideColors.TextPrimary,
                )
                if (isOuting) {
                    Text(
                        text = "A multi–tee-time event. Pick how many tee times you need — we'll gather 4 golfers for each, with the same RSVP flow.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LinksideColors.TextSecondary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = courseQuery,
                    onValueChange = {
                        courseQuery = it
                        selectedCourse = null
                        val trimmed = it.trim()
                        if (trimmed.length >= 2) {
                            onSearchCourses(trimmed)
                        } else {
                            onClearCourseSearch()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search golf course", color = LinksideColors.TextTertiary) },
                    trailingIcon = {
                        if (courseQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    courseQuery = ""
                                    selectedCourse = null
                                    onClearCourseSearch()
                                },
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = LinksideColors.TextSecondary)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = LinksideColors.Card,
                        unfocusedContainerColor = LinksideColors.Card,
                        focusedBorderColor = LinksideColors.Muted,
                        unfocusedBorderColor = LinksideColors.Muted,
                        focusedTextColor = LinksideColors.TextPrimary,
                        unfocusedTextColor = LinksideColors.TextPrimary,
                    ),
                )
                if (isSearching) {
                    Text(
                        "Searching…",
                        color = LinksideColors.TextSecondary,
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            if (showCourseDropdown) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(LinksideColors.Card),
                    ) {
                        if (showFavorites) {
                            Text(
                                "Favorites",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = LinksideColors.AccentLabel,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                            filteredFavorites.forEachIndexed { index, fav ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectCourse(
                                                GolfCourse(
                                                    name = fav.name,
                                                    address = fav.address,
                                                    placeId = fav.placeId,
                                                ),
                                            )
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = LinksideColors.AccentLabel,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(fav.name, fontWeight = FontWeight.Medium, color = LinksideColors.TextPrimary)
                                        fav.address?.let {
                                            Text(it, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                                        }
                                    }
                                }
                                if (index < filteredFavorites.lastIndex || showSearchResults) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(LinksideColors.Muted),
                                    )
                                }
                            }
                        }

                        if (showSearchResults) {
                            if (showFavorites) {
                                Text(
                                    "Search Results",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LinksideColors.TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                            searchResultsExcludingFavorites.take(5).forEachIndexed { index, course ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectCourse(course) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(course.name, fontWeight = FontWeight.Medium, color = LinksideColors.TextPrimary)
                                        course.address?.let {
                                            Text(it, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                                        }
                                    }
                                    IconButton(
                                        onClick = { onToggleFavoriteCourse(course) },
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        val isFavorite = course.placeId in favoritePlaceIds
                                        Icon(
                                            imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                                            tint = LinksideColors.AccentLabel,
                                        )
                                    }
                                }
                                if (index < searchResultsExcludingFavorites.take(5).lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(LinksideColors.Muted),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            selectedCourse?.let { course ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Selected course:", color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            course.name,
                            fontWeight = FontWeight.SemiBold,
                            color = LinksideColors.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { onToggleFavoriteCourse(course) }) {
                            val isFavorite = course.placeId in favoritePlaceIds
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                                tint = LinksideColors.AccentLabel,
                            )
                        }
                    }
                }
            }

            if (!isOuting) item {
                Text(
                    text = "Time Preference",
                    fontWeight = FontWeight.Medium,
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TimeModeChip(
                        title = "Specific Time",
                        selected = timeMode == TimeMode.Specific,
                        modifier = Modifier.weight(1f),
                        onClick = { timeMode = TimeMode.Specific },
                    )
                    TimeModeChip(
                        title = "Any / Time Window",
                        selected = timeMode == TimeMode.Flexible,
                        modifier = Modifier.weight(1f),
                        onClick = { timeMode = TimeMode.Flexible },
                    )
                }
            }

            item {
                PickerRow(
                    label = "Date",
                    value = teeDate.format(dateFormatter),
                    expanded = showDatePicker,
                    onClick = {
                        showDatePicker = true
                        showTimePicker = false
                    },
                )
            }

            if (!isOuting && timeMode == TimeMode.Specific) {
                item {
                    PickerRow(
                        label = "Time",
                        value = teeTime.format(timeFormatter),
                        expanded = showTimePicker,
                        onClick = {
                            showTimePicker = true
                            showDatePicker = false
                        },
                    )
                }
            } else if (!isOuting) {
                item {
                    Text(
                        text = "Preferred Time Window",
                        fontWeight = FontWeight.Medium,
                        color = LinksideColors.TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(TeeTimeWindow.ANY, TeeTimeWindow.MORNING, TeeTimeWindow.MIDDAY).forEach { window ->
                                TimeWindowChip(
                                    window = window,
                                    selected = window in selectedWindows,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        selectedWindows = if (window in selectedWindows) {
                                            selectedWindows - window
                                        } else {
                                            selectedWindows + window
                                        }.ifEmpty { setOf(TeeTimeWindow.ANY) }
                                    },
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(TeeTimeWindow.AFTERNOON, TeeTimeWindow.TWILIGHT).forEach { window ->
                                TimeWindowChip(
                                    window = window,
                                    selected = window in selectedWindows,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        selectedWindows = if (window in selectedWindows) {
                                            selectedWindows - window
                                        } else {
                                            selectedWindows + window
                                        }.ifEmpty { setOf(TeeTimeWindow.ANY) }
                                    },
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Text(
                        text = "Invitees can reply before a specific tee time is booked.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LinksideColors.TextSecondary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            item {
                Text(
                    text = "Round Name (optional)",
                    fontWeight = FontWeight.Medium,
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = roundName,
                    onValueChange = { if (it.length <= 60) roundName = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. Father's Day Round, Birthday Round") },
                    singleLine = true,
                )
            }

            if (isOuting) {
                item {
                    Text(
                        text = "Tee times",
                        fontWeight = FontWeight.Medium,
                        color = LinksideColors.TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(LinksideColors.Card)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("How many tee times", color = LinksideColors.TextPrimary, modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = { if (teeTimeCount > 1) syncOutingTimes(teeTimeCount - 1) },
                            enabled = teeTimeCount > 1,
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = LinksideColors.AccentLabel)
                        }
                        Text("$teeTimeCount", fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary)
                        IconButton(
                            onClick = { if (teeTimeCount < 12) syncOutingTimes(teeTimeCount + 1) },
                            enabled = teeTimeCount < 12,
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", tint = LinksideColors.AccentLabel)
                        }
                    }
                    Text(
                        "${teeTimeCount * 4} golfers needed",
                        style = MaterialTheme.typography.bodySmall,
                        color = LinksideColors.TextSecondary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                items(outingTimes.size) { index ->
                    val time = outingTimes[index]
                    PickerRow(
                        label = "Tee ${index + 1}",
                        value = time.format(timeFormatter),
                        expanded = outingTimeIndex == index,
                        onClick = { outingTimeIndex = index },
                    )
                }
            }

            if (!isOuting) item {
                Text(
                    text = "Group size (including you)",
                    fontWeight = FontWeight.Medium,
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(LinksideColors.Card)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Golfers needed", color = LinksideColors.TextPrimary, modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = { if (golfersNeeded > 1) golfersNeeded -= 1 },
                        enabled = golfersNeeded > 1,
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Decrease",
                            tint = if (golfersNeeded > 1) LinksideColors.AccentLabel else LinksideColors.Muted,
                        )
                    }
                    Text(
                        "$golfersNeeded",
                        fontWeight = FontWeight.Bold,
                        color = LinksideColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                    IconButton(
                        onClick = { if (golfersNeeded < 20) golfersNeeded += 1 },
                        enabled = golfersNeeded < 20,
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Increase",
                            tint = if (golfersNeeded < 20) LinksideColors.AccentLabel else LinksideColors.Muted,
                        )
                    }
                }
            }

            if (!isOuting) item {
                Text(
                    text = "Holes",
                    fontWeight = FontWeight.Medium,
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(9, 18).forEach { value ->
                        HolesChip(
                            value = value,
                            selected = holesCount == value,
                            modifier = Modifier.weight(1f),
                            onClick = { holesCount = value },
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Golfers",
                    fontWeight = FontWeight.Medium,
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(LinksideColors.Card)
                        .clickable { showFriendPicker = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Invite golfers", color = LinksideColors.TextPrimary, modifier = Modifier.weight(1f))
                    Text(
                        text = if (selectedPhones.isEmpty()) "None" else "${selectedPhones.size} selected",
                        color = LinksideColors.TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = LinksideColors.TextSecondary,
                    )
                }
                if (selectedFriends.isNotEmpty()) {
                    Text(
                        text = selectedFriends.joinToString(", ") { it.fullName },
                        style = MaterialTheme.typography.bodySmall,
                        color = LinksideColors.TextSecondary,
                        modifier = Modifier.padding(top = 6.dp),
                        maxLines = 2,
                    )
                }
            }

            if (!isOuting) item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(LinksideColors.Card)
                        .border(1.dp, LinksideColors.Muted, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = LinksideColors.AccentLabel,
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                        ) {
                            Text(
                                "Invite Autopilot",
                                fontWeight = FontWeight.SemiBold,
                                color = LinksideColors.TextPrimary,
                            )
                            Text(
                                "Auto-invite your friend groups, favorites first.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LinksideColors.TextSecondary,
                            )
                        }
                        Switch(
                            checked = autopilotEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && !isSilver) {
                                    showAutopilotUpsell = true
                                } else {
                                    autopilotEnabled = enabled
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = LinksideColors.OnGold,
                                checkedTrackColor = LinksideColors.Accent,
                            ),
                        )
                    }
                    if (autopilotEnabled && isSilver) {
                        if (friendGroups.isEmpty()) {
                            Text(
                                "Create at least one friend group to use Autopilot. Manage groups under Golfers → Friend Groups.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LinksideColors.Danger,
                            )
                        } else {
                            HorizontalDivider(color = LinksideColors.Muted)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showIntervalPicker = true },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Wait between groups", color = LinksideColors.TextPrimary)
                                    Text(
                                        "How long to wait before inviting the next group if spots remain open",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LinksideColors.TextSecondary,
                                    )
                                }
                                Text(
                                    autopilotIntervalLabel(autopilotIntervalDays),
                                    fontWeight = FontWeight.SemiBold,
                                    color = LinksideColors.AccentLabel,
                                )
                            }
                            Text(
                                "Invite order",
                                style = MaterialTheme.typography.labelMedium,
                                color = LinksideColors.TextSecondary,
                            )
                            friendGroups.forEachIndexed { index, group ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(LinksideColors.AccentLabel),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            "${index + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = LinksideColors.OnGold,
                                        )
                                    }
                                    Text(
                                        group.name,
                                        modifier = Modifier.weight(1f),
                                        color = LinksideColors.TextPrimary,
                                    )
                                    Text(
                                        "${group.members.size}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LinksideColors.TextSecondary,
                                    )
                                }
                            }
                            Text(
                                "Your top group is invited now. If the tee time isn't full after ${autopilotIntervalLabel(autopilotIntervalDays)}, the next group is invited, and so on. Reorder groups under Golfers → Friend Groups.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LinksideColors.TextSecondary,
                            )
                        }
                    }
                }
            }

            if (!isOuting) item {
                Text(
                    text = "Play Format (optional)",
                    fontWeight = FontWeight.Medium,
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PlayFormat.entries.forEach { format ->
                        FormatChip(
                            label = format.displayName,
                            icon = format.icon,
                            selected = selectedFormat == format,
                            onClick = {
                                selectedFormat = if (selectedFormat == format) null else format
                            },
                        )
                    }
                }
            }

            if (!isOuting) item {
                Text(
                    text = "Green Fee incl. Cart (optional)",
                    fontWeight = FontWeight.Medium,
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = greenFeeText,
                    onValueChange = { greenFeeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. 65", color = LinksideColors.TextTertiary) },
                    leadingIcon = {
                        Icon(Icons.Default.AttachMoney, contentDescription = null, tint = LinksideColors.TextSecondary)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = LinksideColors.Card,
                        unfocusedContainerColor = LinksideColors.Card,
                        focusedBorderColor = LinksideColors.Muted,
                        unfocusedBorderColor = LinksideColors.Muted,
                        focusedTextColor = LinksideColors.TextPrimary,
                        unfocusedTextColor = LinksideColors.TextPrimary,
                    ),
                )
            }

            item {
                PrimaryButton(
                    title = if (isLoading) "Saving…" else if (isOuting) "Create Outing" else "Save & Invite",
                    onClick = { createTeeTime(sendInvites = true) },
                    enabled = canSend,
                )
                if (!isOuting) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SecondaryButton(
                        title = "Save without inviting",
                        onClick = { createTeeTime(sendInvites = false) },
                        enabled = canSaveWithoutInviting,
                    )
                    Text(
                        text = "Your tee time will be saved along with any golfers you've selected, but they won't be invited yet. Come back to the tee time anytime and tap Send Invites.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LinksideColors.TextSecondary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun TimeModeChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) LinksideColors.AccentLabel else LinksideColors.Muted)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        color = if (selected) LinksideColors.OnGold else LinksideColors.TextPrimary,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
}

@Composable
private fun PickerRow(
    label: String,
    value: String,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Muted)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        Icon(
            Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = LinksideColors.TextSecondary,
            modifier = Modifier
                .padding(start = 4.dp)
                .rotate(if (expanded) 180f else 0f),
        )
    }
}

@Composable
private fun GroupSizeChip(
    value: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "$value",
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) LinksideColors.AccentLabel else LinksideColors.Muted)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        color = if (selected) LinksideColors.OnGold else LinksideColors.TextPrimary,
        fontWeight = FontWeight.SemiBold,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
}

@Composable
private fun HolesChip(
    value: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "$value Holes",
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) LinksideColors.AccentLabel else LinksideColors.Muted)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        color = if (selected) LinksideColors.OnGold else LinksideColors.TextPrimary,
        fontWeight = FontWeight.SemiBold,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
}

@Composable
private fun TimeWindowChip(
    window: TeeTimeWindow,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = window.label,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) LinksideColors.AccentLabel else LinksideColors.Muted)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        color = if (selected) LinksideColors.OnGold else LinksideColors.TextPrimary,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        style = MaterialTheme.typography.bodySmall,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
}

@Composable
private fun FormatChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) LinksideColors.AccentLabel else LinksideColors.Muted)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = if (selected) LinksideColors.OnGold else LinksideColors.TextPrimary,
        )
        Text(
            text = label,
            color = if (selected) LinksideColors.OnGold else LinksideColors.TextPrimary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private val PlayFormat.icon: ImageVector
    get() = when (this) {
        PlayFormat.STROKE_PLAY -> Icons.Default.ListAlt
        PlayFormat.SCRAMBLE -> Icons.Default.Groups
        PlayFormat.BEST_BALL -> Icons.Default.Star
    }
