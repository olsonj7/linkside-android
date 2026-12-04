package com.linkside.app.ui.simulators

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.linkside.app.data.model.SimulatorBooking
import com.linkside.app.data.model.SimulatorMoney
import com.linkside.app.data.model.SimulatorWeather
import com.linkside.app.data.model.simulatorBookingSlotText
import com.linkside.app.data.repository.LinksideRepository
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulatorBookingDetailScreen(
    bookingId: String,
    repository: LinksideRepository,
    isConfirmation: Boolean,
    onBack: () -> Unit,
    onFinish: () -> Unit,
    onViewMyBookings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var booking by remember { mutableStateOf<SimulatorBooking?>(null) }
    var weather by remember { mutableStateOf<SimulatorWeather?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var payingBalance by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }

    suspend fun reload() {
        loading = true
        try {
            booking = repository.fetchSimulatorBooking(bookingId)
            errorMessage = null
            val zip = booking?.zip
            val date = booking?.eventDate
            if (!zip.isNullOrBlank() && !date.isNullOrBlank()) {
                weather = repository.fetchSimulatorWeather(zip, date)
            }
        } catch (e: Exception) {
            if (booking == null) errorMessage = e.message
        }
        loading = false
    }

    LaunchedEffect(bookingId) { reload() }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, bookingId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                scope.launch { reload() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = "Booking",
                onBack = if (isConfirmation) null else onBack,
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = loading && booking != null,
            onRefresh = { scope.launch { reload() } },
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            val b = booking
            when {
                b != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            if (b.depositPaid) "You're booked!" else "Request received",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = LinksideColors.TextPrimary,
                        )
                        Text(
                            "${b.packageSlug.replaceFirstChar { it.uppercase() }} · ${b.eventDate}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LinksideColors.TextSecondary,
                        )
                        DetailCard(b)
                        weather?.takeIf { it.available }?.let { WeatherCard(it) }
                        PriceCard(b)
                        if (b.depositPaid && !b.balancePaid && b.balanceCents > 0) {
                            BalanceDueCard(
                                booking = b,
                                paying = payingBalance,
                                error = errorMessage,
                                onPay = {
                                    scope.launch {
                                        payingBalance = true
                                        errorMessage = null
                                        try {
                                            val url = repository.simulatorBalanceCheckoutUrl(bookingId)
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        } catch (e: Exception) {
                                            errorMessage = e.message
                                        }
                                        payingBalance = false
                                    }
                                },
                            )
                        } else if (b.balancePaid) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LinksideColors.SuccessLabel)
                                Spacer(Modifier.padding(4.dp))
                                Text(
                                    "Balance paid in full — you're all set.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LinksideColors.SuccessLabel,
                                )
                            }
                        }
                        if (isConfirmation) {
                            Spacer(Modifier.height(4.dp))
                            PrimaryButton(title = "Back to Linkside", onClick = onFinish)
                            TextButton(onClick = onViewMyBookings, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    "View My Bookings",
                                    fontWeight = FontWeight.SemiBold,
                                    color = LinksideColors.AccentLabel,
                                )
                            }
                        }
                    }
                }
                errorMessage != null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(errorMessage ?: "", color = LinksideColors.Danger)
                    }
                }
                else -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LinksideColors.AccentLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailCard(b: SimulatorBooking) {
    val location = listOfNotNull(b.venueName, b.city, b.state)
        .filter { it.isNotBlank() }
        .joinToString(", ")
        .ifBlank { "—" }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DetailRow("Event", b.eventName?.ifBlank { null } ?: "—")
        b.slot?.let { DetailRow("Time", simulatorBookingSlotText(b).ifBlank { it }) }
        DetailRow("Location", location)
        b.guestCount?.let { DetailRow("Guests", it.toString()) }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row {
        Text(
            label,
            modifier = Modifier.padding(end = 12.dp),
            style = MaterialTheme.typography.labelMedium,
            color = LinksideColors.TextTertiary,
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, color = LinksideColors.TextPrimary)
    }
}

@Composable
private fun WeatherCard(w: SimulatorWeather) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Default.WbSunny, contentDescription = null, tint = LinksideColors.AccentLabel)
        Column {
            val hi = w.highF
            val lo = w.lowF
            if (hi != null && lo != null) {
                Text(
                    "Forecast: ${hi.toInt()}° / ${lo.toInt()}°",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = LinksideColors.TextPrimary,
                )
            }
            w.summary?.let {
                Text(it, style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun PriceCard(b: SimulatorBooking) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(16.dp),
    ) {
        SimulatorPriceLine("Package", b.basePriceCents)
        if (b.addonsTotalCents > 0) SimulatorPriceLine("Add-ons", b.addonsTotalCents)
        b.travelCents?.takeIf { it > 0 }?.let { SimulatorPriceLine("Travel fee", it) }
        b.discountCents?.takeIf { it > 0 }?.let { SimulatorPriceLine("Discount", -it) }
        b.taxCents?.takeIf { it > 0 }?.let { SimulatorPriceLine("Sales tax", it) }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = LinksideColors.CardBorder)
        SimulatorPriceLine("Total", b.totalPriceCents, bold = true)
        SimulatorPriceLine("Deposit ${if (b.depositPaid) "paid" else "due"}", b.depositCents)
        b.balancePrepaidCents?.takeIf { it > 0 }?.let { SimulatorPriceLine("Paid earlier", it) }
        SimulatorPriceLine(
            if (b.balancePaid) "Balance remaining" else "Balance (charged 24–48 hrs before)",
            if (b.balancePaid) 0 else b.balanceCents,
        )
    }
}

@Composable
private fun BalanceDueCard(
    booking: SimulatorBooking,
    paying: Boolean,
    error: String?,
    onPay: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.AccentChipBackground)
            .border(1.dp, LinksideColors.Accent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            "Balance due: ${SimulatorMoney.usd(booking.balanceCents, showCents = true)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = LinksideColors.TextPrimary,
        )
        Text(
            "Pay now, or we'll charge your card 24–48 hours before your event.",
            style = MaterialTheme.typography.labelMedium,
            color = LinksideColors.TextSecondary,
        )
        error?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = LinksideColors.Danger) }
        if (paying) {
            Box(Modifier.fillMaxWidth().height(56.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LinksideColors.AccentLabel, strokeWidth = 2.dp)
            }
        } else {
            PrimaryButton(title = "Pay balance", onClick = onPay)
        }
    }
}
