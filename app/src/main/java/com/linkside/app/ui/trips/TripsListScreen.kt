package com.linkside.app.ui.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.GolfTrip
import com.linkside.app.data.model.TripListFilter
import com.linkside.app.data.model.User
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.Tier
import com.linkside.app.ui.components.TierUpsellSheet
import com.linkside.app.ui.components.hasTier
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsListScreen(
    trips: List<GolfTrip>,
    user: User?,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onTripClick: (String) -> Unit,
    onCreateTrip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by rememberSaveable { mutableStateOf(TripListFilter.Upcoming.name) }
    val selected = TripListFilter.entries.firstOrNull { it.name == filter } ?: TripListFilter.Upcoming
    val visible = trips.filter { it.matchesListFilter(selected, user) }
        .let { list ->
            if (selected == TripListFilter.Upcoming) {
                list.sortedBy { it.parsedStart() }
            } else {
                list.sortedByDescending { it.parsedStart() }
            }
        }
    var showUpsell by rememberSaveable { mutableStateOf(false) }
    if (showUpsell) {
        TierUpsellSheet(Tier.Silver) { showUpsell = false }
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = "Golf Trips",
                actions = {
                    IconButton(
                        onClick = {
                            if (user.hasTier(Tier.Silver)) onCreateTrip() else showUpsell = true
                        },
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Create trip", tint = LinksideColors.TextPrimary)
                    }
                },
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                    ) {
                        TripListFilter.entries.forEach { option ->
                            FilterChip(
                                selected = option == selected,
                                onClick = { filter = option.name },
                                label = { Text(option.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LinksideColors.Accent,
                                    selectedLabelColor = LinksideColors.OnGold,
                                ),
                            )
                        }
                    }
                }
                if (isLoading && trips.isEmpty()) {
                    item { CircularProgressIndicator(color = LinksideColors.Accent, modifier = Modifier.padding(16.dp)) }
                } else if (visible.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                Icons.Default.Flight,
                                contentDescription = null,
                                tint = LinksideColors.TextSecondary,
                            )
                            Text(
                                when (selected) {
                                    TripListFilter.Upcoming -> "No upcoming golf trips."
                                    TripListFilter.Past -> "No past golf trips."
                                    TripListFilter.Declined -> "No declined golf trips."
                                },
                                color = LinksideColors.TextSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                            if (selected == TripListFilter.Upcoming && user?.hasTier(Tier.Silver) != true) {
                                Text(
                                    "Upgrade to Linkside Plus to plan and host trips.",
                                    color = LinksideColors.TextSecondary,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(visible, key = { it.id }) { trip ->
                        TripCard(trip = trip, onClick = { onTripClick(trip.id) })
                    }
                }
            }
        }
    }
}
