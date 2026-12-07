package com.androidmd3.prism.ui.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.androidmd3.prism.data.MediaItem
import com.androidmd3.prism.ui.components.AppEmptyState
import com.androidmd3.prism.ui.components.PhotoGrid

/**
 * 收藏页：与时间线共用同一套网格，数据源换成 favorites 过滤后的列表。
 * 收藏是本地标记（SharedPreferences），不写回 SAF 文档本身。
 */
@Composable
fun FavoritesScreen(
    favoriteItems: List<MediaItem>,
    thumbnails: Map<String, java.io.File>,
    onRequestThumbnail: (MediaItem) -> Unit,
    favorites: Set<String>,
    selected: Set<String>,
    selectionMode: Boolean,
    columns: Int,
    onOpenViewer: (MediaItem) -> Unit,
    onToggleSelection: (String) -> Unit,
    onLongPressSelect: (String) -> Unit,
    onGoTimeline: () -> Unit,
    modifier: Modifier = Modifier,
    bottomInset: Dp = 0.dp,
) {
    if (favoriteItems.isEmpty()) {
        AppEmptyState(
            modifier = modifier.fillMaxSize(),
            title = "还没有收藏",
            description = "在时间线里长按照片进入多选，或在大图页点收藏。收藏只记录在本机。",
            actionLabel = "去时间线",
            onAction = onGoTimeline,
        )
        return
    }

    PhotoGrid(
        items = favoriteItems,
        thumbnails = thumbnails,
        onRequestThumbnail = onRequestThumbnail,
        favorites = favorites,
        selected = selected,
        selectionMode = selectionMode,
        columns = columns,
        onOpenViewer = onOpenViewer,
        onToggleSelection = onToggleSelection,
        onLongPressSelect = onLongPressSelect,
        modifier = modifier,
        bottomInset = bottomInset,
    )
}
