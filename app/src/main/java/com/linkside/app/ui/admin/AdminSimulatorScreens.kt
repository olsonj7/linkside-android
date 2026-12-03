package com.linkside.app.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.linkside.app.data.model.SimulatorBooking
import com.linkside.app.data.model.formatSimulatorClock
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors
import com.linkside.app.viewmodel.AdminViewModel
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSimulatorBookingsScreen(
    viewModel: AdminViewModel,
    onBack: () -> Unit,
    onOpenBooking: (SimulatorBooking) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.loadBookings() }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Simulator", onBack = onBack) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isLoading && state.bookings.isNotEmpty(),
            onRefresh = { viewModel.loadBookings() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                state.isLoading && state.bookings.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LinksideColors.Accent)
                    }
                }
                state.bookings.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("No bookings", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                        Text(
                            "Simulator bookings will show here for on-site delivery and signature.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LinksideColors.TextSecondary,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        state.bookings.forEach { booking ->
                            AdminBookingRow(booking, onClick = { onOpenBooking(booking) })
                        }
                        if (!state.errorMessage.isNullOrBlank()) {
                            Text(state.errorMessage.orEmpty(), color = LinksideColors.Danger, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBookingRow(booking: SimulatorBooking, onClick: () -> Unit) {
    val location = listOf(booking.city, booking.state).mapNotNull { it?.takeIf { v -> v.isNotBlank() } }.joinToString(", ")
    val subtitle = listOf(booking.packageSlug.replaceFirstChar { it.uppercase() }, booking.eventDate, location)
        .filter { it.isNotBlank() }
        .joinToString(" · ")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("${booking.firstName} ${booking.lastName}".trim(), fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(booking.statusLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = LinksideColors.AccentLabel)
            if (booking.deliverySignedAt != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = LinksideColors.SuccessLabel, modifier = Modifier.height(14.dp))
                    Text("Signed", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = LinksideColors.SuccessLabel)
                }
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = LinksideColors.TextTertiary)
    }
}

@Composable
fun AdminSimulatorBookingDetailScreen(
    bookingId: String,
    viewModel: AdminViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showHandoff by remember { mutableStateOf(false) }
    LaunchedEffect(bookingId) { viewModel.loadBooking(bookingId) }
    val booking = state.selectedBooking?.takeIf { it.id == bookingId }

    if (showHandoff && booking != null) {
        DeliveryHandoffSheet(
            booking = booking,
            isSubmitting = state.isSubmitting,
            errorMessage = state.errorMessage,
            onDismiss = { showHandoff = false },
            onSubmit = { dataUrl, name ->
                viewModel.submitDeliverySignature(booking.id, dataUrl, name) {
                    showHandoff = false
                }
            },
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Delivery", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when {
                booking != null -> {
                    Text(
                        "${booking.firstName} ${booking.lastName}".trim(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = LinksideColors.TextPrimary,
                    )
                    Text(
                        "${booking.packageSlug.replaceFirstChar { it.uppercase() }} · ${booking.eventDate}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LinksideColors.TextSecondary,
                    )
                    DetailCard(booking)
                    DeliveryCard(booking, onHandoff = { showHandoff = true })
                }
                !state.errorMessage.isNullOrBlank() -> Text(state.errorMessage.orEmpty(), color = LinksideColors.Danger)
                else -> Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LinksideColors.Accent)
                }
            }
        }
    }
}

@Composable
private fun DetailCard(booking: SimulatorBooking) {
    val location = listOf(booking.venueName, booking.address, booking.city, booking.state, booking.zip)
        .mapNotNull { it?.takeIf { v -> v.isNotBlank() } }
        .joinToString(", ")
        .ifBlank { "—" }
    val start = booking.startTime
    val end = booking.endTime
    val time = if (!start.isNullOrBlank() && !end.isNullOrBlank()) {
        "${formatSimulatorClock(start, upper = true)}–${formatSimulatorClock(end, upper = true)}"
    } else null
    val addons = booking.addons.orEmpty().joinToString(", ") { addon ->
        addon.label.ifBlank { addon.key } + if (addon.quantity > 1) " ×${addon.quantity}" else ""
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DetailRow("Event", booking.eventName?.ifBlank { null } ?: "—")
        DetailRow("Location", location)
        booking.guestCount?.let { DetailRow("Guests", "$it") }
        if (time != null) DetailRow("Time", time)
        if (addons.isNotBlank()) DetailRow("Add-ons", addons)
        booking.phone?.takeIf { it.isNotBlank() }?.let { DetailRow("Phone", it) }
    }
}

@Composable
private fun DetailRow(key: String, value: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            key,
            style = MaterialTheme.typography.bodySmall,
            color = LinksideColors.TextTertiary,
            modifier = Modifier.fillMaxWidth(0.28f),
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, color = LinksideColors.TextPrimary)
    }
}

@Composable
private fun DeliveryCard(booking: SimulatorBooking, onHandoff: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Delivery handoff", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        val signedAt = booking.deliverySignedAt
        if (signedAt != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = LinksideColors.SuccessLabel)
                Text(
                    "Signed by ${booking.deliverySignedName ?: "customer"}",
                    fontWeight = FontWeight.SemiBold,
                    color = LinksideColors.SuccessLabel,
                )
            }
            Text(
                "Completed ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(signedAt.toLong()))}",
                style = MaterialTheme.typography.bodySmall,
                color = LinksideColors.TextSecondary,
            )
            booking.deliverySignatureUrl?.takeIf { it.isNotBlank() }?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = "Signature",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(androidx.compose.ui.graphics.Color.White),
                )
            }
            Text(
                "Re-capture signature",
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.AccentLabel,
                modifier = Modifier.clickable(onClick = onHandoff),
            )
        } else {
            Text(
                "Walk the customer through equipment care and responsibility, confirm condition, then capture their signature.",
                style = MaterialTheme.typography.bodySmall,
                color = LinksideColors.TextSecondary,
            )
            PrimaryButton(title = "Begin delivery handoff", onClick = onHandoff)
        }
    }
}
