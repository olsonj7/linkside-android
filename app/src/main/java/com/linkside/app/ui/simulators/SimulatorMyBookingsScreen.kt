package com.linkside.app.ui.simulators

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
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.SimulatorBooking
import com.linkside.app.data.model.SimulatorMoney
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.theme.LinksideColors
import com.linkside.app.viewmodel.SimulatorRentalUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulatorMyBookingsScreen(
    state: SimulatorRentalUiState,
    onLoad: () -> Unit,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onLoad() }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "My Bookings", onBack = onBack) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isLoadingBookings,
            onRefresh = onLoad,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            when {
                state.isLoadingBookings && state.myBookings.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LinksideColors.AccentLabel)
                    }
                }
                state.myBookings.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Default.EventAvailable,
                            contentDescription = null,
                            tint = LinksideColors.TextTertiary,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                        Text(
                            "No bookings yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = LinksideColors.TextPrimary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Book a simulator for your next event and it'll show up here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LinksideColors.TextSecondary,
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
                        state.myBookings.forEach { booking ->
                            SimulatorBookingRow(booking = booking, onClick = { onOpen(booking.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimulatorBookingRow(booking: SimulatorBooking, onClick: () -> Unit) {
    val place = listOfNotNull(booking.city, booking.state).filter { it.isNotBlank() }.joinToString(", ")
    val meta = listOf(booking.eventDate, place).filter { it.isNotBlank() }.joinToString(" · ")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                booking.packageSlug.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.TextPrimary,
            )
            Text(meta, style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "Rental ${SimulatorMoney.usd(booking.basePriceCents)}",
                style = MaterialTheme.typography.labelSmall,
                color = LinksideColors.TextSecondary,
            )
            Text(
                SimulatorMoney.usd(booking.totalPriceCents),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.TextPrimary,
            )
            Text(
                booking.statusLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (booking.status == "cancelled") LinksideColors.Danger else LinksideColors.AccentLabel,
            )
            if (booking.depositPaid && !booking.balancePaid && booking.balanceCents > 0) {
                Text(
                    "Balance due ${SimulatorMoney.usd(booking.balanceCents)}",
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(LinksideColors.Accent)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = LinksideColors.OnGold,
                )
            }
        }
    }
}
