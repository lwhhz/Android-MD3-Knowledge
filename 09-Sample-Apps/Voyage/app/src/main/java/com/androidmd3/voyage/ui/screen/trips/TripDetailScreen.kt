package com.androidmd3.voyage.ui.screen.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.androidmd3.voyage.data.DateUtils
import com.androidmd3.voyage.data.SampleData
import com.androidmd3.voyage.data.ServiceLocator
import com.androidmd3.voyage.data.TripsLoadState
import com.androidmd3.voyage.data.model.ItineraryItem
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.ui.components.DestinationArt
import com.androidmd3.voyage.ui.components.EmptyState
import com.androidmd3.voyage.ui.components.ErrorState
import com.androidmd3.voyage.ui.components.LoadingState
import com.androidmd3.voyage.ui.theme.LocalSpacing
import com.androidmd3.voyage.ui.theme.VoyageShapeTokens
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    tripId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
) {
    val context = LocalContext.current
    val viewModel: TripDetailViewModel = viewModel {
        TripDetailViewModel(ServiceLocator.trips(context), tripId)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = LocalSpacing.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    var menuOpen by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var addSheetDate by remember { mutableStateOf<LocalDate?>(null) }

    val trip = state.trip

    if (trip == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("行程") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                        }
                    },
                )
            },
        ) { padding ->
            when (val load = state.load) {
                TripsLoadState.Loading -> Box(
                    Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) { LoadingState() }

                is TripsLoadState.Error -> Box(
                    Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) { ErrorState(load.message, viewModel::retry) }

                TripsLoadState.Content -> EmptyState(
                    title = "行程不存在",
                    body = "它可能已经被删除了。",
                    actionLabel = "返回行程列表",
                    onAction = onBack,
                    modifier = Modifier.padding(padding),
                )
            }
        }
        return
    }

    val destination = SampleData.destinations.firstOrNull { it.id == trip.destinationId }
    val deleteWithUndo: (ItineraryItem) -> Unit = { item ->
        val before = viewModel.deleteItem(item.id)
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = "已删除「${item.title}」",
                actionLabel = "撤销",
            )
            if (result == SnackbarResult.ActionPerformed) {
                before?.let(viewModel::restore)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = trip.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::toggleFavorite) {
                        Icon(
                            imageVector = if (trip.favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,                            contentDescription = if (trip.favorite) "取消收藏" else "收藏行程",
                            tint = if (trip.favorite) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Outlined.MoreVert, contentDescription = "更多操作")
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("编辑行程") },
                                leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    onEdit(trip.id)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("删除行程") },
                                onClick = {
                                    menuOpen = false
                                    showDeleteDialog = true
                                },
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (tabIndex == 0 && addSheetDate == null) {
                ExtendedFloatingActionButton(
                    onClick = {
                        addSheetDate = trip.days.firstOrNull()?.date ?: trip.startDate
                    },
                    icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                    text = { Text("添加日程") },
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            TripHeader(
                trip = trip,
                destinationName = destination?.name.orEmpty(),
                artSeed = destination?.artSeed ?: 1,
            )

            PrimaryTabRow(selectedTabIndex = tabIndex) {
                listOf("日程", "清单", "备注").forEachIndexed { index, label ->
                    Tab(
                        selected = tabIndex == index,
                        onClick = { tabIndex = index },
                        text = { Text(label) },
                    )
                }
            }

            when (tabIndex) {
                0 -> TripScheduleTab(
                    trip = trip,
                    onToggleItem = viewModel::toggleItem,
                    onDeleteItem = deleteWithUndo,
                    onAddToDay = { date -> addSheetDate = date },
                    modifier = Modifier.weight(1f),
                )

                1 -> TripChecklistTab(
                    trip = trip,
                    onToggle = viewModel::toggleChecklistItem,
                    onAdd = viewModel::addChecklistItem,
                    modifier = Modifier.weight(1f),
                )

                else -> TripNotesTab(
                    trip = trip,
                    onSave = { notes ->
                        viewModel.saveNotes(notes)
                        scope.launch { snackbarHostState.showSnackbar("备注已保存") }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    addSheetDate?.let { initialDate ->
        TripAddItemSheet(
            trip = trip,
            initialDate = initialDate,
            onDismiss = { addSheetDate = null },
            onSave = { date, item ->
                viewModel.addItem(date, item)
                addSheetDate = null
                scope.launch {
                    snackbarHostState.showSnackbar("已添加到 ${DateUtils.formatDate(date)}")
                }
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("删除这条行程？") },
            text = { Text("行程里的日程与清单会一起删除，此操作不可撤销。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteTrip()
                        onBack()
                    },
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("取消")
                }
            },
        )
    }
}

@Composable
private fun TripHeader(trip: Trip, destinationName: String, artSeed: Int) {
    val spacing = LocalSpacing.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = spacing.lg, end = spacing.lg, top = spacing.sm, bottom = spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        DestinationArt(
            seed = artSeed,
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clip(VoyageShapeTokens.largeIncreased),
        )
        if (destinationName.isNotBlank()) {
            Text(
                text = destinationName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            InfoItem(
                icon = Icons.Outlined.CalendarMonth,
                label = DateUtils.formatRange(trip.startDate, trip.endDate),
                modifier = Modifier.weight(1f),
            )
            InfoItem(
                icon = Icons.Outlined.People,
                label = "${trip.travelers} 人 · ${trip.dayCount} 天",
                modifier = Modifier.weight(1f),
            )
            InfoItem(
                icon = Icons.Outlined.Checklist,
                label = "${trip.doneItems}/${trip.totalItems} 项",
                modifier = Modifier.weight(1f),
            )
        }
        LinearProgressIndicator(
            progress = { trip.progress },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun InfoItem(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
