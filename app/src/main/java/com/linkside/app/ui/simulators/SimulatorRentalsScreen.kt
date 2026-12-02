package com.linkside.app.ui.simulators

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.theme.LinksideColors
import com.linkside.app.viewmodel.SimulatorRentalUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulatorRentalsScreen(
    state: SimulatorRentalUiState,
    onLoad: () -> Unit,
    onBook: (packageSlug: String) -> Unit,
    onMyBookings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onLoad() }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = "Simulator Rentals",
                actions = {
                    IconButton(onClick = onMyBookings) {
                        Icon(
                            Icons.AutoMirrored.Filled.ListAlt,
                            contentDescription = "My Bookings",
                            tint = LinksideColors.AccentLabel,
                        )
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.isLoadingCatalog && state.catalog == null -> {
                Box(
                    Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator(color = LinksideColors.AccentLabel) }
            }
            state.catalog == null -> {
                Column(
                    Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        state.errorMessage ?: "Couldn’t load the catalog.",
                        color = LinksideColors.Danger,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            else -> {
                val catalog = state.catalog
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        "Bring the simulator to your event",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = LinksideColors.TextPrimary,
                    )
                    Text(
                        "Parties, fundraisers, corporate outings and more. Reserve your date with a deposit — the balance is charged 24–48 hours before your event.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LinksideColors.TextSecondary,
                    )
                    Text(
                        "Now serving parts of the Twin Cities metro area — enter your event ZIP to check availability.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = LinksideColors.AccentLabel,
                    )
                    Text(
                        "Choose your simulator",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = LinksideColors.TextPrimary,
                    )
                    catalog.sortedPackages.forEach { pkg ->
                        SimulatorPackageCard(
                            pkg = pkg,
                            depositPercent = catalog.depositPercent,
                            onClick = { onBook(pkg.slug) },
                            modifier = if (pkg.isComingSoon) Modifier.fillMaxWidth() else Modifier,
                        )
                    }
                    Text(
                        catalog.cancellationPolicy.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = LinksideColors.TextTertiary,
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}
