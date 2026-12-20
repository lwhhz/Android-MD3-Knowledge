package com.androidmd3.voyage.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.androidmd3.voyage.data.DateUtils
import com.androidmd3.voyage.data.SampleData
import com.androidmd3.voyage.data.ThemeMode
import com.androidmd3.voyage.data.model.Destination
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.data.model.TripStatus
import com.androidmd3.voyage.ui.theme.LocalSpacing
import com.androidmd3.voyage.ui.theme.VoyageShapeTokens
import com.androidmd3.voyage.ui.theme.VoyageTheme

@Composable
fun TripCard(
    trip: Trip,
    destination: Destination,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(148.dp)) {
                DestinationArt(
                    seed = destination.artSeed,
                    modifier = Modifier.matchParentSize(),
                )
                Surface(
                    shape = VoyageShapeTokens.full,
                    color = statusContainer(trip.status()),
                    modifier = Modifier.align(Alignment.TopEnd).padding(spacing.md),
                ) {
                    Text(
                        text = trip.status().label,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.xs),
                    )
                }
                if (trip.favorite) {
                    Surface(
                        shape = VoyageShapeTokens.full,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.align(Alignment.TopStart).padding(spacing.md),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "已收藏",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(spacing.xs).size(18.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text(text = trip.title, style = MaterialTheme.typography.titleLarge)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = DateUtils.formatRange(trip.startDate, trip.endDate),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.People,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "${trip.travelers} 人 · ${trip.dayCount} 天 · ${destination.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    LinearProgressIndicator(
                        progress = { trip.progress },
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${trip.doneItems}/${trip.totalItems}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun statusContainer(status: TripStatus): Color = when (status) {
    TripStatus.Upcoming -> MaterialTheme.colorScheme.primaryContainer
    TripStatus.Ongoing -> MaterialTheme.colorScheme.tertiaryContainer
    TripStatus.Past -> MaterialTheme.colorScheme.surfaceContainerHighest
}

@Preview(name = "行程卡片 · 浅色", showBackground = true, widthDp = 390)
@Composable
private fun TripCardPreview() {
    VoyageTheme(themeMode = ThemeMode.Light, dynamicColor = false) {
        TripCard(
            trip = SampleData.trips().first(),
            destination = SampleData.destinations.first(),
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(name = "行程卡片 · 深色", showBackground = true, uiMode = 32, widthDp = 390)
@Composable
private fun TripCardDarkPreview() {
    VoyageTheme(themeMode = ThemeMode.Dark, dynamicColor = false) {
        TripCard(
            trip = SampleData.trips().first(),
            destination = SampleData.destinations.first(),
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
