package com.androidmd3.prism.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.androidmd3.prism.data.MediaItem
import com.androidmd3.prism.data.dayHeaderLabel
import com.androidmd3.prism.data.groupByDay

/**
 * 按天分组的照片网格。时间线与收藏页共用，避免两处布局各写一份。
 *
 * LazyVerticalGrid 提供 key 与 contentType（P2），分组抬头用整行 span。
 */
@Composable
fun PhotoGrid(
    items: List<MediaItem>,
    thumbnails: Map<String, java.io.File>,
    onRequestThumbnail: (MediaItem) -> Unit,
    favorites: Set<String>,
    selected: Set<String>,
    selectionMode: Boolean,
    columns: Int,
    onOpenViewer: (MediaItem) -> Unit,
    onToggleSelection: (String) -> Unit,
    onLongPressSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    bottomInset: Dp = 0.dp,
) {
    val gridState = rememberLazyGridState()
    // 分组在 remember 里算一次：composition 阶段不做重活（P1）。
    val groups = remember(items) { groupByDay(items) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        state = gridState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 4.dp,
            bottom = bottomInset + 96.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        groups.forEach { (date, dayItems) ->
            item(
                key = "header-${date}",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "header",
            ) {
                SectionHeader(
                    title = dayHeaderLabel(date),
                    count = dayItems.size,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(
                items = dayItems,
                key = { it.key },
                contentType = { "photo" },
            ) { item ->
                PhotoTile(
                    item = item,
                    thumbnail = thumbnails[item.key],
                    onRequestThumbnail = onRequestThumbnail,
                    isFavorite = favorites.contains(item.key),
                    isSelected = selected.contains(item.key),
                    selectionMode = selectionMode,
                    onClick = {
                        if (selectionMode) onToggleSelection(item.key) else onOpenViewer(item)
                    },
                    onLongClick = { onLongPressSelect(item.key) },
                )
            }
        }
    }
}
