package com.linkside.app.ui.trips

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.FriendGroup
import com.linkside.app.data.model.GolfCourse
import com.linkside.app.data.model.GolfTrip
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.teetimes.InviteGolfersSheet
import com.linkside.app.ui.theme.LinksideColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun CreateGolfTripScreen(
    savedGolfers: List<Friend>,
    friendGroups: List<FriendGroup>,
    contactStatuses: Map<String, com.linkside.app.data.model.ContactStatus>,
    placeResults: List<GolfCourse>,
    isSearchingPlaces: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSearchPlaces: (String) -> Unit,
    onClearPlaceSearch: () -> Unit,
    onCreate: (
        name: String,
        location: String,
        startDate: Instant,
        endDate: Instant,
        golfersNeeded: Int,
        invites: List<Friend>,
        costPerPerson: Double?,
        deposit: Double?,
        notes: String?,
        resortPlaceId: String?,
        paymentLink: String?,
        venmoHandle: String?,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    GolfTripEditorScreen(
        title = "Golf Trip",
        submitLabel = if (isSaving) "Creating…" else "Create Trip",
        initial = null,
        savedGolfers = savedGolfers,
        friendGroups = friendGroups,
        contactStatuses = contactStatuses,
        placeResults = placeResults,
        isSearchingPlaces = isSearchingPlaces,
        isSaving = isSaving,
        errorMessage = errorMessage,
        showInvites = true,
        onBack = onBack,
        onSearchPlaces = onSearchPlaces,
        onClearPlaceSearch = onClearPlaceSearch,
        onSubmit = { draft, invites ->
            onCreate(
                draft.name,
                draft.location,
                draft.startDate,
                draft.endDate,
                draft.golfersNeeded,
                invites,
                draft.costPerPerson,
                draft.deposit,
                draft.notes,
                draft.resortPlaceId,
                draft.paymentLink,
                draft.venmoHandle,
            )
        },
        modifier = modifier,
    )
}

@Composable
fun EditGolfTripScreen(
    trip: GolfTrip,
    placeResults: List<GolfCourse>,
    isSearchingPlaces: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSearchPlaces: (String) -> Unit,
    onClearPlaceSearch: () -> Unit,
    onSave: (
        name: String,
        location: String,
        startDate: Instant,
        endDate: Instant,
        golfersNeeded: Int,
        costPerPerson: Double?,
        deposit: Double?,
        notes: String?,
        resortPlaceId: String?,
        paymentLink: String?,
        venmoHandle: String?,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    GolfTripEditorScreen(
        title = "Edit Trip",
        submitLabel = if (isSaving) "Saving…" else "Save Changes",
        initial = trip,
        savedGolfers = emptyList(),
        friendGroups = emptyList(),
        contactStatuses = emptyMap(),
        placeResults = placeResults,
        isSearchingPlaces = isSearchingPlaces,
        isSaving = isSaving,
        errorMessage = errorMessage,
        showInvites = false,
        onBack = onBack,
        onSearchPlaces = onSearchPlaces,
        onClearPlaceSearch = onClearPlaceSearch,
        onSubmit = { draft, _ ->
            onSave(
                draft.name,
                draft.location,
                draft.startDate,
                draft.endDate,
                draft.golfersNeeded,
                draft.costPerPerson,
                draft.deposit,
                draft.notes,
                draft.resortPlaceId,
                draft.paymentLink,
                draft.venmoHandle,
            )
        },
        modifier = modifier,
    )
}

private data class TripDraft(
    val name: String,
    val location: String,
    val startDate: Instant,
    val endDate: Instant,
    val golfersNeeded: Int,
    val costPerPerson: Double?,
    val deposit: Double?,
    val notes: String?,
    val resortPlaceId: String?,
    val paymentLink: String?,
    val venmoHandle: String?,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GolfTripEditorScreen(
    title: String,
    submitLabel: String,
    initial: GolfTrip?,
    savedGolfers: List<Friend>,
    friendGroups: List<FriendGroup>,
    contactStatuses: Map<String, com.linkside.app.data.model.ContactStatus>,
    placeResults: List<GolfCourse>,
    isSearchingPlaces: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    showInvites: Boolean,
    onBack: () -> Unit,
    onSearchPlaces: (String) -> Unit,
    onClearPlaceSearch: () -> Unit,
    onSubmit: (TripDraft, List<Friend>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now()
    var tripName by remember { mutableStateOf(initial?.name.orEmpty()) }
    var location by remember { mutableStateOf(initial?.location.orEmpty()) }
    var resortPlaceId by remember { mutableStateOf(initial?.resortPlaceId) }
    var locationConfirmed by remember { mutableStateOf(!initial?.location.isNullOrBlank()) }
    var startDate by remember {
        mutableStateOf(initial?.parsedStart()?.atZone(zone)?.toLocalDate() ?: today)
    }
    var endDate by remember {
        mutableStateOf(
            initial?.parsedEnd()?.atZone(zone)?.toLocalDate()
                ?: today.plusDays(3),
        )
    }
    var costText by remember {
        mutableStateOf(initial?.costPerPerson?.takeIf { it > 0 }?.let { it.toInt().toString() }.orEmpty())
    }
    var depositText by remember {
        mutableStateOf(initial?.deposit?.takeIf { it > 0 }?.let { it.toInt().toString() }.orEmpty())
    }
    var paymentLink by remember { mutableStateOf(initial?.paymentLink.orEmpty()) }
    var venmoHandle by remember { mutableStateOf(initial?.venmoHandle.orEmpty()) }
    var golfersNeeded by remember { mutableIntStateOf((initial?.golfersNeeded ?: 4).coerceAtLeast(2)) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var selectedPhones by remember { mutableStateOf(setOf<String>()) }
    var showFriendPicker by remember { mutableStateOf(false) }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

    val selectedFriends = remember(savedGolfers, friendGroups, selectedPhones) {
        val seen = mutableSetOf<String>()
        val combined = mutableListOf<Friend>()
        (friendGroups.flatMap { it.members } + savedGolfers).forEach { friend ->
            if (seen.add(friend.phone)) combined.add(friend)
        }
        combined.filter { it.phone in selectedPhones }
    }

    val canSubmit = tripName.trim().isNotEmpty() &&
        location.trim().isNotEmpty() &&
        !isSaving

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

    if (pickingStart || pickingEnd) {
        val current = if (pickingStart) startDate else endDate
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = current.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { pickingStart = false; pickingEnd = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            if (pickingStart) {
                                startDate = picked
                                if (endDate.isBefore(picked)) endDate = picked
                            } else {
                                endDate = if (picked.isBefore(startDate)) startDate else picked
                            }
                        }
                        pickingStart = false
                        pickingEnd = false
                    },
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { pickingStart = false; pickingEnd = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    fun submit() {
        if (!canSubmit) return
        val startInstant = startDate.atStartOfDay(zone).toInstant()
        val endInstant = endDate.atStartOfDay(zone).toInstant()
        onSubmit(
            TripDraft(
                name = tripName.trim(),
                location = location.trim(),
                startDate = startInstant,
                endDate = endInstant,
                golfersNeeded = golfersNeeded,
                costPerPerson = costText.trim().toDoubleOrNull()?.takeIf { it > 0 },
                deposit = depositText.trim().toDoubleOrNull()?.takeIf { it > 0 },
                notes = notes.trim().takeIf { it.isNotEmpty() },
                resortPlaceId = resortPlaceId?.takeIf { it.isNotBlank() },
                paymentLink = paymentLink.trim().takeIf { it.isNotEmpty() },
                venmoHandle = venmoHandle.trim().removePrefix("@").takeIf { it.isNotEmpty() },
            ),
            selectedFriends,
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = title, onBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    if (initial == null) "Create Golf Trip" else "Edit Golf Trip",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = LinksideColors.TextPrimary,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            item {
                FieldBlock("Trip Name") {
                    TripTextField(
                        value = tripName,
                        onValueChange = { tripName = it },
                        placeholder = "e.g. Pebble Beach Boys Trip",
                    )
                }
            }
            item {
                FieldBlock("Location") {
                TripTextField(
                    value = location,
                    onValueChange = {
                        location = it
                        resortPlaceId = null
                        locationConfirmed = false
                        val trimmed = it.trim()
                        if (trimmed.length >= 2) onSearchPlaces(trimmed) else onClearPlaceSearch()
                    },
                    placeholder = "Search resort or destination",
                    trailing = {
                        if (location.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    location = ""
                                    resortPlaceId = null
                                    locationConfirmed = false
                                    onClearPlaceSearch()
                                },
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = LinksideColors.TextSecondary)
                            }
                        }
                    },
                )
                if (isSearchingPlaces) {
                    Text(
                        "Searching…",
                        color = LinksideColors.TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                }
            }
            if (!locationConfirmed && placeResults.isNotEmpty()) {
                items(placeResults, key = { it.placeId }) { place ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(LinksideColors.Card)
                            .clickable {
                                location = listOfNotNull(place.name, place.address).joinToString(", ")
                                resortPlaceId = place.placeId
                                locationConfirmed = true
                                onClearPlaceSearch()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(place.name, fontWeight = FontWeight.Medium, color = LinksideColors.TextPrimary)
                        if (!place.address.isNullOrBlank()) {
                            Text(place.address, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                        }
                    }
                }
            }
            item {
                FieldBlock("Dates") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LinksideColors.Muted)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DateRow("Start", startDate.format(dateFormatter)) { pickingStart = true }
                    DateRow("End", endDate.format(dateFormatter)) { pickingEnd = true }
                }
                }
            }
            item {
                FieldBlock("Cost Per Person (optional)") {
                MoneyField(value = costText, onValueChange = { costText = it })
                }
            }
            item {
                FieldBlock("Deposit Required (optional)") {
                MoneyField(value = depositText, onValueChange = { depositText = it })
                }
            }
            item {
                FieldBlock("Resort Payment Link (optional)") {
                TripTextField(
                    value = paymentLink,
                    onValueChange = { paymentLink = it },
                    placeholder = "https://...",
                    keyboardType = KeyboardType.Uri,
                )
                }
            }
            item {
                FieldBlock("Venmo Handle (optional)") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LinksideColors.Muted),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("@", color = LinksideColors.TextSecondary, modifier = Modifier.padding(start = 14.dp))
                    OutlinedTextField(
                        value = venmoHandle.removePrefix("@"),
                        onValueChange = { venmoHandle = it.removePrefix("@") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("yourhandle", color = LinksideColors.TextTertiary) },
                        singleLine = true,
                        colors = tripFieldColors(),
                    )
                }
                }
            }
            item {
                FieldBlock("Golfers Needed") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LinksideColors.Muted)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { if (golfersNeeded > 2) golfersNeeded -= 1 }, enabled = golfersNeeded > 2) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Fewer golfers",
                            tint = if (golfersNeeded > 2) LinksideColors.AccentLabel else LinksideColors.TextTertiary,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text("$golfersNeeded golfers", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { golfersNeeded += 1 }) {
                        Icon(Icons.Default.Add, contentDescription = "More golfers", tint = LinksideColors.AccentLabel)
                    }
                }
                }
            }
            item {
                FieldBlock("Notes (optional)") {
                TripTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = "Hotel info, itinerary, packing list…",
                    singleLine = false,
                    minLines = 3,
                )
                }
            }
            if (showInvites) {
                item {
                    FieldBlock("Invite Golfers") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(LinksideColors.Muted)
                            .clickable { showFriendPicker = true }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            if (selectedPhones.isEmpty()) {
                                "Select golfers to invite"
                            } else {
                                "${selectedPhones.size} golfer${if (selectedPhones.size == 1) "" else "s"} selected"
                            },
                            color = if (selectedPhones.isEmpty()) LinksideColors.TextSecondary else LinksideColors.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = LinksideColors.TextTertiary,
                        )
                    }
                    }
                }
            }
            if (!errorMessage.isNullOrBlank()) {
                item {
                    Text(
                        errorMessage,
                        color = LinksideColors.Danger,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(LinksideColors.Danger.copy(alpha = 0.08f))
                            .padding(10.dp),
                    )
                }
            }
            item {
                PrimaryButton(
                    title = submitLabel,
                    onClick = { submit() },
                    enabled = canSubmit,
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FieldBlock(label: String, content: @Composable () -> Unit) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = LinksideColors.TextSecondary,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        content()
    }
}

@Composable
private fun DateRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = LinksideColors.TextSecondary, modifier = Modifier.weight(1f))
        Text(
            value,
            color = LinksideColors.AccentLabel,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable(onClick = onClick),
        )
    }
}

@Composable
private fun MoneyField(value: String, onValueChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LinksideColors.Muted),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("$", color = LinksideColors.TextSecondary, modifier = Modifier.padding(start = 14.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange(it.filter { ch -> ch.isDigit() || ch == '.' }) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("0", color = LinksideColors.TextTertiary) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = tripFieldColors(),
        )
    }
}

@Composable
private fun TripTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    trailing: @Composable (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = LinksideColors.TextTertiary) },
        trailingIcon = trailing,
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = tripFieldColors(),
    )
}

@Composable
private fun tripFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = LinksideColors.Muted,
    unfocusedContainerColor = LinksideColors.Muted,
    focusedBorderColor = LinksideColors.Muted,
    unfocusedBorderColor = LinksideColors.Muted,
    focusedTextColor = LinksideColors.TextPrimary,
    unfocusedTextColor = LinksideColors.TextPrimary,
)
