package com.linkside.app.ui.simulators

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.SimulatorAddon
import com.linkside.app.data.model.SimulatorMoney
import com.linkside.app.data.model.SimulatorPackage
import com.linkside.app.data.model.SimulatorSlot
import com.linkside.app.data.model.formatFeet
import com.linkside.app.data.model.formatSimulatorClock
import com.linkside.app.data.model.isSimulatorSlotTaken
import com.linkside.app.data.model.simulatorSlotWindowText
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.payments.rememberStripePaymentPresenter
import com.linkside.app.ui.theme.LinksideColors
import com.linkside.app.viewmodel.SimulatorBookingUiState

private val locationTypes = listOf(
    "indoor" to "Indoor",
    "outdoor" to "Outdoor",
    "garage" to "Garage",
    "not_sure" to "Not sure",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SimulatorBookingScreen(
    state: SimulatorBookingUiState,
    onBack: () -> Unit,
    onPackageChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onSlotChange: (String) -> Unit,
    onExtraHours: (Int) -> Unit,
    onFullDayStart: (String) -> Unit,
    onToggleAddon: (String) -> Unit,
    onAddonQty: (String, Int) -> Unit,
    onField: ((SimulatorBookingUiState) -> SimulatorBookingUiState) -> Unit,
    onHomeChanged: ((SimulatorBookingUiState) -> SimulatorBookingUiState) -> Unit,
    onEventLocationChanged: ((SimulatorBookingUiState) -> SimulatorBookingUiState) -> Unit,
    onSameAsHome: (Boolean) -> Unit,
    onToggleExperience: (String) -> Unit,
    onApplyDiscount: () -> Unit,
    onReserve: () -> Unit,
    onPaymentCompleted: () -> Unit,
    onPaymentCanceled: () -> Unit,
    onPaymentFailed: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val presentPayment = rememberStripePaymentPresenter(
        onCompleted = onPaymentCompleted,
        onCanceled = onPaymentCanceled,
        onFailed = onPaymentFailed,
    )
    LaunchedEffect(state.pendingPayment) {
        val pending = state.pendingPayment ?: return@LaunchedEffect
        presentPayment(pending.clientSecret, pending.publishableKey)
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Book a Simulator", onBack = onBack) },
    ) { padding ->
        if (state.catalog == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LinksideColors.AccentLabel)
            }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PackageSection(state, onPackageChange)
            DateSlotSection(state, onDateChange, onSlotChange, onExtraHours, onFullDayStart, onToggleAddon)
            ContactSection(state, onField)
            LocationSection(state, onHomeChanged, onEventLocationChanged, onSameAsHome)
            AddonsSection(state, onToggleAddon, onAddonQty)
            SetupSection(state, onField, onToggleExperience)
            DiscountSection(state, onField, onApplyDiscount)
            AgreementSection(state, onField)
            PriceSection(state)
            state.errorMessage?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = LinksideColors.Danger)
            }
            if (state.submitting) {
                Box(Modifier.fillMaxWidth().height(56.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LinksideColors.AccentLabel)
                }
            } else {
                PrimaryButton(
                    title = state.reserveTitle,
                    onClick = onReserve,
                    enabled = state.canSubmit,
                    icon = Icons.Default.CheckCircle,
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PackageSection(
    state: SimulatorBookingUiState,
    onPackageChange: (String) -> Unit,
) {
    val catalog = state.catalog ?: return
    val pkg = state.selectedPackage
    SimulatorSectionCard("Package") {
        SimulatorImage(url = pkg?.imageUrl, height = 140.dp)
        Spacer(Modifier.height(10.dp))
        PackageMenu(
            packages = catalog.sortedPackages,
            selected = pkg,
            onSelect = onPackageChange,
        )
        pkg?.let { p ->
            if (p.isComingSoon) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "This simulator is coming soon — please choose an available one.",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = LinksideColors.Danger,
                )
            }
            if (p.subtitle.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(p.subtitle, style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
            }
            Text(
                "Starting at ${SimulatorMoney.usd(p.basePriceCents)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = LinksideColors.AccentLabel,
            )
            SpecRows(p)
            p.recommendedFor?.takeIf { it.isNotEmpty() }?.let {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Best for: ${it.take(4).joinToString(", ")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = LinksideColors.TextSecondary,
                )
            }
            p.features.take(6).forEach { feature ->
                Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, null, tint = LinksideColors.TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(feature, style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun PackageMenu(
    packages: List<SimulatorPackage>,
    selected: SimulatorPackage?,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(LinksideColors.Muted)
                .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(10.dp))
                .clickable { expanded = true }
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                selected?.name ?: "Choose a package",
                modifier = Modifier.weight(1f),
                color = LinksideColors.TextPrimary,
            )
            Text("▾", color = LinksideColors.TextTertiary)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            packages.forEach { p ->
                DropdownMenuItem(
                    text = { Text(if (p.isComingSoon) "${p.name} — coming soon" else p.name) },
                    onClick = {
                        expanded = false
                        onSelect(p.slug)
                    },
                    enabled = !p.isComingSoon,
                )
            }
        }
    }
}

@Composable
private fun SpecRows(p: SimulatorPackage) {
    val w = p.minWidthFt
    val d = p.minDepthFt
    val h = p.minHeightFt
    val setting = listOfNotNull(
        if (p.indoorAllowed == true) "Indoor" else null,
        if (p.outdoorAllowed == true) "Outdoor" else null,
    ).joinToString(" + ")
    if (w == null && d == null && setting.isEmpty() && p.enclosure.isNullOrBlank()) return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(LinksideColors.Muted)
            .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(10.dp))
            .padding(10.dp),
    ) {
        if (w != null && d != null && h != null) {
            SpecRow("Space", "${formatFeet(w)} × ${formatFeet(d)} × ${formatFeet(h)} ft")
        }
        if (setting.isNotEmpty()) SpecRow("Setting", setting)
        p.enclosure?.takeIf { it.isNotBlank() }?.let { SpecRow("Enclosure", it) }
    }
}

@Composable
private fun SpecRow(key: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(key, style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextTertiary, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
    }
}

@Composable
private fun DateSlotSection(
    state: SimulatorBookingUiState,
    onDateChange: (String) -> Unit,
    onSlotChange: (String) -> Unit,
    onExtraHours: (Int) -> Unit,
    onFullDayStart: (String) -> Unit,
    onToggleAddon: (String) -> Unit,
) {
    val catalog = state.catalog ?: return
    SimulatorSectionCard("Date & time") {
        SimulatorAvailabilityCalendar(
            selectedDate = state.eventDate,
            takenByDate = state.takenByDate,
            minDate = state.earliestBookableDate ?: java.time.LocalDate.now().toString(),
            onSelect = onDateChange,
        )
        val days = state.minLeadDays
        if (days != null && days > 0) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Online bookings need at least $days days' notice. Need it sooner? Give us a call.",
                style = MaterialTheme.typography.labelMedium,
                color = LinksideColors.TextSecondary,
            )
        }
        WeatherRow(state, onToggleAddon)
        Spacer(Modifier.height(10.dp))
        Text(
            "Choose your time slot",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = LinksideColors.TextPrimary,
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.slotDefs.forEach { sl ->
                SlotButton(
                    slot = sl,
                    selected = state.slot == sl.key,
                    taken = isSimulatorSlotTaken(sl.key, state.takenSlotsForDate),
                    extraHours = if (state.slot == sl.key) state.extraHours else 0,
                    onClick = { onSlotChange(sl.key) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        if (state.isSelectedSlotTaken) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, null, tint = LinksideColors.Danger, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "That slot is already booked. Choose another.",
                    style = MaterialTheme.typography.labelMedium,
                    color = LinksideColors.Danger,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        if (state.isFullDay) {
            FullDayStartPicker(state, onFullDayStart)
        } else {
            val max = catalog.maxExtraHours ?: 2
            val rate = catalog.extraHourCents ?: 12500
            val note = if (state.slot == "morning") "earlier start" else "later end"
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Add hours ($note) — ${SimulatorMoney.usd(rate)}/hr",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LinksideColors.TextPrimary,
                )
                IconButton(onClick = { onExtraHours(state.extraHours - 1) }, enabled = state.extraHours > 0) {
                    Icon(Icons.Default.Remove, contentDescription = "Fewer hours", tint = LinksideColors.AccentLabel)
                }
                Text("${state.extraHours}", color = LinksideColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { onExtraHours(state.extraHours + 1) }, enabled = state.extraHours < max) {
                    Icon(Icons.Default.Add, contentDescription = "More hours", tint = LinksideColors.AccentLabel)
                }
            }
        }
    }
}

@Composable
private fun FullDayStartPicker(state: SimulatorBookingUiState, onFullDayStart: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val hours = state.catalog?.fullDayHours ?: 8
    val end = formatSimulatorClock(
        com.linkside.app.data.model.addSimulatorHours(state.fullDayStart, hours),
        compact = true,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Start time", style = MaterialTheme.typography.bodyMedium, color = LinksideColors.TextSecondary, modifier = Modifier.weight(1f))
        Box {
            Text(
                "${formatSimulatorClock(state.fullDayStart, compact = true)}–$end",
                modifier = Modifier.clickable { expanded = true },
                color = LinksideColors.AccentLabel,
                fontWeight = FontWeight.SemiBold,
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                state.fullDayOptions.forEach { t ->
                    DropdownMenuItem(
                        text = { Text(formatSimulatorClock(t, compact = true)) },
                        onClick = {
                            expanded = false
                            onFullDayStart(t)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SlotButton(
    slot: SimulatorSlot,
    selected: Boolean,
    taken: Boolean,
    extraHours: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val note = when {
        taken -> "Booked"
        slot.key == "full_day" -> "8 hrs · 10% off"
        else -> simulatorSlotWindowText(slot, extraHours)
    }
    Column(
        modifier = modifier
            .alpha(if (taken) 0.5f else 1f)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) LinksideColors.Accent.copy(alpha = 0.15f) else LinksideColors.Muted)
            .border(1.5.dp, if (selected) LinksideColors.Accent else LinksideColors.CardBorder, RoundedCornerShape(10.dp))
            .clickable(enabled = !taken, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            slot.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) LinksideColors.AccentLabel else LinksideColors.TextPrimary,
        )
        Text(
            note,
            style = MaterialTheme.typography.labelSmall,
            color = if (taken) LinksideColors.Danger else LinksideColors.TextSecondary,
        )
    }
}

@Composable
private fun WeatherRow(state: SimulatorBookingUiState, onToggleAddon: (String) -> Unit) {
    Spacer(Modifier.height(8.dp))
    when {
        state.loadingWeather -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp, color = LinksideColors.AccentLabel)
                Spacer(Modifier.width(6.dp))
                Text("Checking the forecast…", style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextTertiary)
            }
        }
        state.weather?.available == true -> {
            val w = state.weather
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(LinksideColors.Muted)
                    .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                w.summary?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                }
                val parts = buildList {
                    w.highF?.let { add("High ${it.toInt()}°") }
                    w.lowF?.let { add("Low ${it.toInt()}°") }
                    w.wind?.let { add("Wind ${it.toInt()} mph") }
                    w.rain?.let { add("${it.toInt()}% rain") }
                }
                if (parts.isNotEmpty()) {
                    Text(parts.joinToString(" · "), style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
                }
                val hi = w.highF
                val heater = state.catalog?.addons?.firstOrNull { it.key == "heaters" }
                if (hi != null && hi <= 50 && heater != null) {
                    val added = (state.selectedAddons["heaters"] ?: 0) > 0
                    Spacer(Modifier.height(6.dp))
                    if (added) {
                        Text(
                            "Heaters added to keep everyone warm",
                            style = MaterialTheme.typography.labelMedium,
                            color = LinksideColors.Success,
                        )
                    } else {
                        Text(
                            "Chilly day — add a heater (${SimulatorMoney.usd(heater.priceCents)}/${heater.unitLabel ?: "unit"})",
                            modifier = Modifier.clickable { onToggleAddon("heaters") },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = LinksideColors.AccentLabel,
                        )
                    }
                }
            }
        }
        state.weather?.reason == "too_far" -> {
            Text(
                "Forecast will be available closer to your date.",
                style = MaterialTheme.typography.labelMedium,
                color = LinksideColors.TextTertiary,
            )
        }
    }
}

@Composable
private fun ContactSection(
    state: SimulatorBookingUiState,
    onField: ((SimulatorBookingUiState) -> SimulatorBookingUiState) -> Unit,
) {
    SimulatorSectionCard("Your details") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SimulatorField(state.firstName, { onField { s -> s.copy(firstName = it) } }, "First name", modifier = Modifier.weight(1f))
            SimulatorField(state.lastName, { onField { s -> s.copy(lastName = it) } }, "Last name", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        SimulatorField(state.email, { onField { s -> s.copy(email = it) } }, "Email", keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(8.dp))
        SimulatorField(state.phone, { onField { s -> s.copy(phone = it) } }, "Phone", keyboardType = KeyboardType.Phone)
        Spacer(Modifier.height(8.dp))
        SimulatorField(state.eventName, { onField { s -> s.copy(eventName = it) } }, "Event name (optional)")
        val types = state.catalog?.eventTypes.orEmpty()
        if (types.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            EventTypeMenu(state, types, onField)
        }
        Spacer(Modifier.height(8.dp))
        SimulatorField(
            state.guestCount,
            { onField { s -> s.copy(guestCount = it.filter { ch -> ch.isDigit() }) } },
            "Estimated guests (optional)",
            keyboardType = KeyboardType.Number,
        )
        Spacer(Modifier.height(8.dp))
        SimulatorField(state.notes, { onField { s -> s.copy(notes = it) } }, "Notes (optional)", singleLine = false)
    }
}

@Composable
private fun EventTypeMenu(
    state: SimulatorBookingUiState,
    types: List<com.linkside.app.data.model.SimulatorEventType>,
    onField: ((SimulatorBookingUiState) -> SimulatorBookingUiState) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val label = types.firstOrNull { it.key == state.eventType }?.label ?: "Event type (optional)"
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(LinksideColors.Muted)
                .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(10.dp))
                .clickable { expanded = true }
                .padding(10.dp),
        ) {
            Text(
                label,
                modifier = Modifier.weight(1f),
                color = if (state.eventType.isEmpty()) LinksideColors.TextTertiary else LinksideColors.TextPrimary,
            )
            Text("▾", color = LinksideColors.TextTertiary)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("Select…") }, onClick = {
                expanded = false
                onField { it.copy(eventType = "") }
            })
            types.forEach { t ->
                DropdownMenuItem(text = { Text(t.label) }, onClick = {
                    expanded = false
                    onField { it.copy(eventType = t.key) }
                })
            }
        }
    }
}

@Composable
private fun LocationSection(
    state: SimulatorBookingUiState,
    onHomeChanged: ((SimulatorBookingUiState) -> SimulatorBookingUiState) -> Unit,
    onEventLocationChanged: ((SimulatorBookingUiState) -> SimulatorBookingUiState) -> Unit,
    onSameAsHome: (Boolean) -> Unit,
) {
    SimulatorSectionCard("Location") {
        Text("Your home address", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        Spacer(Modifier.height(8.dp))
        SimulatorField(state.homeAddress, { onHomeChanged { s -> s.copy(homeAddress = it) } }, "Street address")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SimulatorField(state.homeCity, { onHomeChanged { s -> s.copy(homeCity = it) } }, "City", modifier = Modifier.weight(1f))
            SimulatorField(state.homeState, { onHomeChanged { s -> s.copy(homeState = it) } }, "State", modifier = Modifier.width(90.dp))
        }
        Spacer(Modifier.height(8.dp))
        SimulatorField(state.homeZip, { onHomeChanged { s -> s.copy(homeZip = it) } }, "ZIP", keyboardType = KeyboardType.Number)
        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = LinksideColors.CardBorder)
        Text("Event location", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (state.homeAddressFilled) "Same as my home address"
                else "Same as my home address (fill in your home address first)",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                color = LinksideColors.TextPrimary,
            )
            Switch(
                checked = state.sameAsHome,
                onCheckedChange = onSameAsHome,
                enabled = state.homeAddressFilled,
                colors = SwitchDefaults.colors(checkedThumbColor = LinksideColors.OnGold, checkedTrackColor = LinksideColors.Accent),
            )
        }
        if (!state.sameAsHome) {
            SimulatorField(state.venueName, { onEventLocationChanged { s -> s.copy(venueName = it) } }, "Venue / place name (optional)")
            Spacer(Modifier.height(8.dp))
            SimulatorField(state.address, { onEventLocationChanged { s -> s.copy(address = it) } }, "Street address")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SimulatorField(state.city, { onEventLocationChanged { s -> s.copy(city = it) } }, "City", modifier = Modifier.weight(1f))
                SimulatorField(state.stateField, { onEventLocationChanged { s -> s.copy(stateField = it) } }, "State", modifier = Modifier.width(90.dp))
            }
            Spacer(Modifier.height(8.dp))
            SimulatorField(state.zip, { onEventLocationChanged { s -> s.copy(zip = it) } }, "ZIP", keyboardType = KeyboardType.Number)
        }
        Spacer(Modifier.height(8.dp))
        when {
            state.checkingArea -> Text("Checking service area…", style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextTertiary)
            state.areaMessage != null -> Text(
                state.areaMessage,
                style = MaterialTheme.typography.labelMedium,
                color = if (state.serviceable) LinksideColors.TextSecondary else LinksideColors.Danger,
            )
        }
    }
}

@Composable
private fun AddonsSection(
    state: SimulatorBookingUiState,
    onToggleAddon: (String) -> Unit,
    onAddonQty: (String, Int) -> Unit,
) {
    val catalog = state.catalog ?: return
    if (catalog.addons.isEmpty()) return
    SimulatorSectionCard("Add-ons (optional)") {
        catalog.addons.forEachIndexed { index, addon ->
            AddonRow(state, addon, onToggleAddon, onAddonQty)
            if (index != catalog.addons.lastIndex) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = LinksideColors.CardBorder)
            }
        }
    }
}

@Composable
private fun AddonRow(
    state: SimulatorBookingUiState,
    addon: SimulatorAddon,
    onToggleAddon: (String) -> Unit,
    onAddonQty: (String, Int) -> Unit,
) {
    val included = state.selectedPackage?.includedAddons.orEmpty().contains(addon.key)
    val qty = state.selectedAddons[addon.key] ?: 0
    val isOn = qty > 0
    Row(verticalAlignment = Alignment.Top) {
        if (!addon.imageUrl.isNullOrBlank()) {
            SimulatorImage(url = addon.imageUrl, height = 44.dp, cornerRadius = 8.dp, modifier = Modifier.width(60.dp))
            Spacer(Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(addon.label, style = MaterialTheme.typography.bodyMedium, color = LinksideColors.TextPrimary)
            if (addon.description.isNotBlank()) {
                Text(addon.description, style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextTertiary)
            }
        }
        if (included) {
            Text("Included", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = LinksideColors.AccentLabel)
        } else {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    SimulatorMoney.usd(addon.priceCents) + if (addon.perUnit) "/${addon.unitLabel ?: "unit"}" else "",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isOn) FontWeight.Bold else FontWeight.Normal,
                    color = if (isOn) LinksideColors.AccentLabel else LinksideColors.TextSecondary,
                )
                if (addon.perUnit) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onAddonQty(addon.key, qty - 1) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "Fewer", tint = LinksideColors.AccentLabel, modifier = Modifier.size(16.dp))
                        }
                        Text("$qty", color = LinksideColors.TextPrimary, style = MaterialTheme.typography.labelMedium)
                        IconButton(onClick = { onAddonQty(addon.key, (qty + 1).coerceAtMost(24)) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "More", tint = LinksideColors.AccentLabel, modifier = Modifier.size(16.dp))
                        }
                    }
                } else {
                    Text(
                        if (isOn) "Added" else "Add",
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isOn) LinksideColors.Accent else LinksideColors.Accent.copy(alpha = 0.15f))
                            .clickable { onToggleAddon(addon.key) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isOn) Color(0xFF04120B) else LinksideColors.AccentLabel,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SetupSection(
    state: SimulatorBookingUiState,
    onField: ((SimulatorBookingUiState) -> SimulatorBookingUiState) -> Unit,
    onToggleExperience: (String) -> Unit,
) {
    SimulatorSectionCard("Space & experience") {
        Text(
            "Tell us your space and what you'd like to play so we can set everything up for you.",
            style = MaterialTheme.typography.labelMedium,
            color = LinksideColors.TextSecondary,
        )
        Spacer(Modifier.height(8.dp))
        Text("Setting", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            locationTypes.forEach { (key, label) ->
                SimulatorChip(
                    label = label,
                    selected = state.locationType == key,
                    onClick = { onField { s -> s.copy(locationType = if (s.locationType == key) "" else key) } },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("I don't know my dimensions yet", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextPrimary)
            Switch(
                checked = state.dimensionsUnknown,
                onCheckedChange = { onField { s -> s.copy(dimensionsUnknown = it) } },
                colors = SwitchDefaults.colors(checkedThumbColor = LinksideColors.OnGold, checkedTrackColor = LinksideColors.Accent),
            )
        }
        if (!state.dimensionsUnknown) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SimulatorField(state.spaceWidth, { onField { s -> s.copy(spaceWidth = it) } }, "Width ft", modifier = Modifier.weight(1f), keyboardType = KeyboardType.Decimal)
                SimulatorField(state.spaceDepth, { onField { s -> s.copy(spaceDepth = it) } }, "Depth ft", modifier = Modifier.weight(1f), keyboardType = KeyboardType.Decimal)
                SimulatorField(state.spaceHeight, { onField { s -> s.copy(spaceHeight = it) } }, "Height ft", modifier = Modifier.weight(1f), keyboardType = KeyboardType.Decimal)
            }
        }
        val exps = state.catalog?.experiences.orEmpty()
        if (exps.isNotEmpty()) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = LinksideColors.CardBorder)
            Text("What would you like to play?", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                exps.forEach { exp ->
                    SimulatorChip(
                        label = exp.label,
                        selected = state.experiences.contains(exp.key),
                        onClick = { onToggleExperience(exp.key) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscountSection(
    state: SimulatorBookingUiState,
    onField: ((SimulatorBookingUiState) -> SimulatorBookingUiState) -> Unit,
    onApplyDiscount: () -> Unit,
) {
    SimulatorSectionCard("Discount code") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SimulatorField(
                state.discountInput,
                { onField { s -> s.copy(discountInput = it.uppercase()) } },
                "Enter code",
                modifier = Modifier.weight(1f),
                capitalization = KeyboardCapitalization.Characters,
            )
            if (state.applyingDiscount) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = LinksideColors.AccentLabel)
            } else {
                TextButton(onClick = onApplyDiscount, enabled = state.discountInput.isNotBlank()) {
                    Text("Apply", fontWeight = FontWeight.SemiBold, color = LinksideColors.AccentLabel)
                }
            }
        }
        state.discountMessage?.let {
            Spacer(Modifier.height(6.dp))
            Text(
                it,
                style = MaterialTheme.typography.labelMedium,
                color = if (state.appliedDiscountCode != null) LinksideColors.Success else LinksideColors.Danger,
            )
        }
    }
}

@Composable
private fun AgreementSection(
    state: SimulatorBookingUiState,
    onField: ((SimulatorBookingUiState) -> SimulatorBookingUiState) -> Unit,
) {
    SimulatorSectionCard("Agreement") {
        state.catalog?.cancellationPolicy?.summary?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
            Spacer(Modifier.height(8.dp))
        }
        SimulatorField(state.signatureName, { onField { s -> s.copy(signatureName = it) } }, "Type your full name to sign")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "I authorize charges for documented damages to the equipment.",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                color = LinksideColors.TextPrimary,
            )
            Switch(
                checked = state.damageAuthorized,
                onCheckedChange = { onField { s -> s.copy(damageAuthorized = it) } },
                colors = SwitchDefaults.colors(checkedThumbColor = LinksideColors.OnGold, checkedTrackColor = LinksideColors.Accent),
            )
        }
    }
}

@Composable
private fun PriceSection(state: SimulatorBookingUiState) {
    val e = state.estimate ?: return
    SimulatorSectionCard("Price") {
        SimulatorPriceLine("Package", e.baseCents)
        if (e.extraHoursCents > 0) SimulatorPriceLine("Extra hours", e.extraHoursCents)
        if (e.addonsCents > 0) SimulatorPriceLine("Add-ons", e.addonsCents)
        if (e.travelCents > 0) SimulatorPriceLine("Travel fee", e.travelCents)
        if (e.discountCents > 0) SimulatorPriceLine("Discount", -e.discountCents)
        if (e.taxCents > 0) SimulatorPriceLine("Sales tax", e.taxCents)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = LinksideColors.CardBorder)
        SimulatorPriceLine("Total", e.totalCents, bold = true)
        SimulatorPriceLine("Deposit due today", e.depositCents, emphasize = true)
        SimulatorPriceLine("Balance (charged 24–48 hrs before)", e.balanceCents)
        if (!state.areaChecked) {
            Spacer(Modifier.height(4.dp))
            Text(
                "Confirm the event location to include travel & tax.",
                style = MaterialTheme.typography.labelSmall,
                color = LinksideColors.TextTertiary,
            )
        }
    }
}
