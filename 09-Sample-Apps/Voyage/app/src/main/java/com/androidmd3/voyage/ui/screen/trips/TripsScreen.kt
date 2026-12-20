package com.androidmd3.voyage.ui.screen.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.androidmd3.voyage.data.SampleData
import com.androidmd3.voyage.data.ServiceLocator
import com.androidmd3.voyage.data.ThemeMode
import com.androidmd3.voyage.data.TripsLoadState
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.data.model.TripFilter
import com.androidmd3.voyage.data.model.TripSort
import com.androidmd3.voyage.ui.components.EmptyState
import com.androidmd3.voyage.ui.components.ErrorState
import com.androidmd3.voyage.ui.components.LoadingState
import com.androidmd3.voyage.ui.components.SelectableFilterChip
import com.androidmd3.voyage.ui.components.TripCard
import com.androidmd3.voyage.ui.theme.LocalSpacing
import com.androidmd3.voyage.ui.theme.VoyageTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsScreen(
    onOpenTrip: (String) -> Unit,
    onNewTrip: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: TripsViewModel = viewModel { TripsViewModel(ServiceLocator.trips(context)) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = LocalSpacing.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的行程") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "设置")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewTrip,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("新建行程") },
            )
        },
    ) { padding ->
        when (val load = state.load) {
            TripsLoadState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { LoadingState() }

            is TripsLoadState.Error -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorState(message = load.message, onRetry = viewModel::retry) }

            TripsLoadState.Content -> TripsContent(
                trips = state.trips,
                filter = state.filter,
                sort = state.sort,
                onFilter = viewModel::setFilter,
                onSort = viewModel::setSort,
                onOpenTrip = onOpenTrip,
                onNewTrip = onNewTrip,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun TripsContent(
    trips: List<Trip>,
    filter: TripFilter,
    sort: TripSort,
    onFilter: (TripFilter) -> Unit,
    onSort: (TripSort) -> Unit,
    onOpenTrip: (String) -> Unit,
    onNewTrip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    var sortMenuOpen by remember { mutableStateOf(false) }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 340.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = spacing.lg,
            end = spacing.lg,
            top = spacing.sm,
            bottom = 96.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        item(key = "filters", span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    items(TripFilter.entries, key = { it.name }) { item ->
                        SelectableFilterChip(
                            selected = filter == item,
                            onClick = { onFilter(item) },
                            label = item.label,
                        )
                    }
                }
                Box {
                    IconButton(onClick = { sortMenuOpen = true }) {
                        Icon(Icons.AutoMirrored.Outlined.Sort, contentDescription = "排序：${sort.label}")
                    }
                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { sortMenuOpen = false },
                    ) {
                        TripSort.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    onSort(option)
                                    sortMenuOpen = false
                                },
                            )
                        }
                    }
                }
            }
        }

        if (trips.isEmpty()) {
            item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(
                    title = if (filter == TripFilter.All) "还没有行程" else "这个筛选下没有行程",
                    body = if (filter == TripFilter.All) {
                        "新建一条行程，把想去的日子先占上。"
                    } else {
                        "换一个筛选条件，或者新建一条行程。"
                    },
                    actionLabel = "新建行程",
                    onAction = onNewTrip,
                )
            }
        } else {
            items(trips, key = { it.id }) { trip ->
                val destination = SampleData.destinations.firstOrNull { it.id == trip.destinationId }
                if (destination != null) {
                    TripCard(
                        trip = trip,
                        destination = destination,
                        onClick = { onOpenTrip(trip.id) },
                    )
                }
            }
        }
    }
}

@Preview(name = "行程 · 浅色", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun TripsContentLightPreview() {
    VoyageTheme(themeMode = ThemeMode.Light, dynamicColor = false) {
        Surface {
            TripsContent(
                trips = SampleData.trips(),
                filter = TripFilter.All,
                sort = TripSort.StartDate,
                onFilter = {},
                onSort = {},
                onOpenTrip = {},
                onNewTrip = {},
            )
        }
    }
}

@Preview(name = "行程 · 深色", showBackground = true, uiMode = 32, widthDp = 390, heightDp = 844)
@Composable
private fun TripsContentDarkPreview() {
    VoyageTheme(themeMode = ThemeMode.Dark, dynamicColor = false) {
        Surface {
            TripsContent(
                trips = SampleData.trips(),
                filter = TripFilter.All,
                sort = TripSort.StartDate,
                onFilter = {},
                onSort = {},
                onOpenTrip = {},
                onNewTrip = {},
            )
        }
    }
}
