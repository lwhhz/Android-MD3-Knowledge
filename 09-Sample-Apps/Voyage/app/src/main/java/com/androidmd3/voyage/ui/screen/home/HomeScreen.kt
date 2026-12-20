package com.androidmd3.voyage.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.androidmd3.voyage.data.ServiceLocator
import com.androidmd3.voyage.data.SampleData
import com.androidmd3.voyage.data.ThemeMode
import com.androidmd3.voyage.data.TripsLoadState
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.data.model.TripStatus
import com.androidmd3.voyage.ui.components.DestinationCard
import com.androidmd3.voyage.ui.components.EmptyState
import com.androidmd3.voyage.ui.components.ErrorState
import com.androidmd3.voyage.ui.components.LoadingState
import com.androidmd3.voyage.ui.components.SectionHeader
import com.androidmd3.voyage.ui.components.TripCard
import com.androidmd3.voyage.ui.theme.LocalSpacing
import com.androidmd3.voyage.ui.theme.VoyageShapeTokens
import com.androidmd3.voyage.ui.theme.VoyageTheme
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenTrip: (String) -> Unit,
    onOpenTrips: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel { HomeViewModel(ServiceLocator.trips(context)) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = LocalSpacing.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("行迹") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "设置")
                    }
                },
                scrollBehavior = scrollBehavior,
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

            TripsLoadState.Content -> HomeContent(
                trips = state.trips,
                modifier = Modifier.padding(padding),
                onOpenTrip = onOpenTrip,
                onOpenTrips = onOpenTrips,
                onOpenDiscover = onOpenDiscover,
            )
        }
    }
}

@Composable
private fun HomeContent(
    trips: List<Trip>,
    modifier: Modifier,
    onOpenTrip: (String) -> Unit,
    onOpenTrips: () -> Unit,
    onOpenDiscover: () -> Unit,
) {
    val spacing = LocalSpacing.current
    val destinations = SampleData.destinations
    val today = LocalDate.now()
    val nextTrip = trips
        .filter { it.status(today) != TripStatus.Past }
        .minByOrNull { it.startDate }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = spacing.lg,
            end = spacing.lg,
            top = spacing.sm,
            bottom = spacing.xxxl,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.xl),
    ) {
        item(key = "greeting") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Text(
                    text = "下一站，去哪里？",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "${trips.size} 条行程 · ${destinations.size} 个目的地，示例数据全部在本地。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    onClick = onOpenDiscover,
                    shape = VoyageShapeTokens.full,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = spacing.lg),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "搜索目的地、季节或主题",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item(key = "upcoming-header") {
            SectionHeader(
                title = "即将出行",
                actionLabel = "全部行程",
                onAction = onOpenTrips,
            )
        }

        item(key = "upcoming") {
            if (nextTrip == null) {
                EmptyState(
                    title = "还没有排上日程的行程",
                    body = "从「行程」页新建一条，或者先看看推荐目的地。",
                    actionLabel = "新建行程",
                    onAction = onOpenTrips,
                )
            } else {
                val destination = destinations.firstOrNull { it.id == nextTrip.destinationId }
                if (destination != null) {
                    TripCard(
                        trip = nextTrip,
                        destination = destination,
                        onClick = { onOpenTrip(nextTrip.id) },
                    )
                }
            }
        }

        item(key = "inspiration-header") {
            SectionHeader(
                title = "灵感",
                actionLabel = "发现更多",
                onAction = onOpenDiscover,
            )
        }

        item(key = "inspiration") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                contentPadding = PaddingValues(end = spacing.lg),
            ) {
                items(destinations, key = { it.id }) { destination ->
                    DestinationCard(
                        destination = destination,
                        modifier = Modifier.width(244.dp),
                    )
                }
            }
        }

        item(key = "recommended-header") {
            SectionHeader(title = "为你推荐")
        }

        items(destinations.chunked(2), key = { row -> row.first().id }) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                row.forEach { destination ->
                    DestinationCard(
                        destination = destination,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Preview(name = "首页 · 浅色", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeContentLightPreview() {
    VoyageTheme(themeMode = ThemeMode.Light, dynamicColor = false) {
        Surface { HomeContent(SampleData.trips(), Modifier, {}, {}, {}) }
    }
}

@Preview(name = "首页 · 深色", showBackground = true, uiMode = 32, widthDp = 390, heightDp = 844)
@Composable
private fun HomeContentDarkPreview() {
    VoyageTheme(themeMode = ThemeMode.Dark, dynamicColor = false) {
        Surface { HomeContent(SampleData.trips(), Modifier, {}, {}, {}) }
    }
}

@Preview(name = "首页 · 200% 字体", showBackground = true, widthDp = 390, heightDp = 844, fontScale = 2f)
@Composable
private fun HomeContentLargeFontPreview() {
    VoyageTheme(themeMode = ThemeMode.Light, dynamicColor = false) {
        Surface { HomeContent(SampleData.trips(), Modifier, {}, {}, {}) }
    }
}
