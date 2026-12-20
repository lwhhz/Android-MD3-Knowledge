package com.androidmd3.voyage.ui.screen.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.androidmd3.voyage.data.DateUtils
import com.androidmd3.voyage.data.model.ItineraryItem
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.data.model.TripDay
import com.androidmd3.voyage.ui.components.EmptyState
import com.androidmd3.voyage.ui.theme.LocalSpacing
import java.time.LocalDate

// ModalBottomSheet / SwipeToDismissBox 仍需实验性 opt-in（R1）。
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripScheduleTab(
    trip: Trip,
    onToggleItem: (String) -> Unit,
    onDeleteItem: (ItineraryItem) -> Unit,
    onAddToDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    var detailItem by remember { mutableStateOf<ItineraryItem?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = spacing.lg,
            end = spacing.lg,
            top = spacing.sm,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        if (trip.days.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    title = "还没有日程",
                    body = "先给第一天加一个地点，之后可以随时调整。",
                    actionLabel = "添加第一天",
                    onAction = { onAddToDay(trip.startDate) },
                )
            }
        } else {
            trip.days.forEachIndexed { index, day ->
                item(key = "day-${day.date}") {
                    DayHeader(
                        index = index,
                        day = day,
                        onAdd = { onAddToDay(day.date) },
                    )
                }
                items(day.items, key = { it.id }) { item ->
                    ScheduleItemRow(
                        item = item,
                        onToggle = { onToggleItem(item.id) },
                        onOpen = { detailItem = item },
                        onDelete = { onDeleteItem(item) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }

    detailItem?.let { item ->
        ItemDetailSheet(
            item = item,
            onDismiss = { detailItem = null },
            onToggle = {
                onToggleItem(item.id)
                detailItem = null
            },
            onDelete = {
                detailItem = null
                onDeleteItem(item)
            },
        )
    }
}

@Composable
private fun DayHeader(index: Int, day: TripDay, onAdd: () -> Unit) {
    val spacing = LocalSpacing.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = spacing.md, bottom = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "第 ${index + 1} 天",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = DateUtils.formatDayHeader(day.date),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onAdd) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "给 ${DateUtils.formatDate(day.date)} 添加日程",
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleItemRow(
    item: ItineraryItem,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val dismissState = rememberSwipeToDismissBoxState(
        // confirmValueChange 在 material3 1.5.0 标记弃用；替代方案需要动态锚点，
        // 首版保留该重载并把迁移列为 BOM 升级检查项（R2）。
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = spacing.xl),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
        modifier = modifier,
    ) {
        // 矩形 Surface 盖住 ListItem 的圆角，否则滑动背景会在四角透出红边。
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            ListItem(
                onClick = onOpen,
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
                leadingContent = {
                    Text(
                        text = item.time,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(48.dp),
                    )
                },
                supportingContent = {
                    Text(
                        text = buildString {
                            append(item.category.label)
                            if (item.note.isNotBlank()) append(" · ${item.note}")
                        },
                        maxLines = 1,
                    )
                },
                trailingContent = {
                    Checkbox(
                        checked = item.done,
                        onCheckedChange = { onToggle() },
                    )
                },
            ) {
                Text(
                    text = item.title,
                    textDecoration = if (item.done) TextDecoration.LineThrough else null,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemDetailSheet(
    item: ItineraryItem,
    onDismiss: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    val spacing = LocalSpacing.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // material3 1.5.0 起 rememberModalBottomSheetState 标记弃用；替代是 rememberBottomSheetState。
        // 这里保留旧重载以维持 skipPartiallyExpanded 语义，BOM 升级时迁移（R2）。
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = spacing.xl, end = spacing.xl, bottom = spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Text(text = item.title, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "${item.time} · ${item.category.label}${if (item.done) " · 已完成" else ""}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = item.note.ifBlank { "没有备注" },
                style = MaterialTheme.typography.bodyLarge,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                TextButton(onClick = onDelete) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onToggle) {
                    Text(if (item.done) "标记未完成" else "标记完成")
                }
            }
        }
    }
}
