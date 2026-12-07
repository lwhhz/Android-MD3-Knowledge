package com.androidmd3.prism.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.androidmd3.prism.data.MediaFilter
import com.androidmd3.prism.data.MediaItem
import com.androidmd3.prism.data.SortMode
import com.androidmd3.prism.ui.ContentState
import com.androidmd3.prism.ui.GalleryUiState
import com.androidmd3.prism.ui.components.AppEmptyState
import com.androidmd3.prism.ui.components.AppErrorState
import com.androidmd3.prism.ui.components.AppLoadingState
import com.androidmd3.prism.ui.components.PhotoGrid
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/**
 * 时间线：搜索 + 筛选 + 按天分组的网格。
 * 屏幕级 Composable 只接收 UiState 与事件 lambda（S2/S4）。
 */
@Composable
fun TimelineScreen(
    state: GalleryUiState,
    onPickFolder: () -> Unit,
    onOpenViewer: (MediaItem) -> Unit,
    onToggleSelection: (String) -> Unit,
    onLongPressSelect: (String) -> Unit,
    onRequestThumbnail: (MediaItem) -> Unit,
    onQueryChange: (String) -> Unit,
    onFilterChange: (MediaFilter) -> Unit,
    onSortChange: (SortMode) -> Unit,
    onRescan: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
    bottomInset: Dp = 0.dp,
) {
    Column(modifier = modifier.fillMaxSize()) {
        SearchRow(
            query = state.query,
            sort = state.sort,
            onQueryChange = onQueryChange,
            onSortChange = onSortChange,
        )
        FilterRow(filter = state.filter, onFilterChange = onFilterChange)

        Box(modifier = Modifier.fillMaxSize()) {
            when (val content = state.content) {
                ContentState.NoAccess -> AppEmptyState(
                    title = "还没有授权照片文件夹",
                    description = "Prism 不申请存储权限。你选择一个文件夹，系统授予它读取权限后，照片就会出现。",
                    actionLabel = "选择照片文件夹",
                    onAction = onPickFolder,
                )

                is ContentState.PermissionLost -> AppErrorState(
                    title = "文件夹授权已失效",
                    reason = "「${content.label}」的访问权限被撤销了（可能来自系统设置）。重新授权后可继续浏览。",
                    onRetry = onPickFolder,
                )

                ContentState.Scanning -> AppLoadingState(label = "正在读取文件夹里的照片…")

                is ContentState.Failed -> AppErrorState(
                    title = "读取失败",
                    reason = content.reason,
                    onRetry = onRescan,
                )

                is ContentState.Loaded -> when {
                    state.allItems.isEmpty() -> AppEmptyState(
                        title = "这个文件夹里没有照片",
                        description = "Prism 只读取你选中的那棵文件夹树。换一个目录，或把照片放进去后重新扫描。",
                        actionLabel = "重新扫描",
                        onAction = onRescan,
                    )

                    state.visible.isEmpty() -> AppEmptyState(
                        title = "没有匹配的结果",
                        description = "当前搜索词或筛选条件下没有照片。",
                        actionLabel = "清除筛选",
                        onAction = onClearFilters,
                    )

                    else -> PhotoGrid(
                        items = state.visible,
                        thumbnails = state.thumbnails,
                        onRequestThumbnail = onRequestThumbnail,
                        favorites = state.favorites,
                        selected = state.selected,
                        selectionMode = state.selectionMode,
                        columns = state.gridColumns,
                        onOpenViewer = onOpenViewer,
                        onToggleSelection = onToggleSelection,
                        onLongPressSelect = onLongPressSelect,
                        bottomInset = bottomInset,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchRow(
    query: String,
    sort: SortMode,
    onQueryChange: (String) -> Unit,
    onSortChange: (SortMode) -> Unit,
) {
    val searchState = rememberTextFieldState(initialText = query)
    var sortMenuOpen by rememberSaveable { mutableStateOf(false) }

    // 输入去抖：collectLatest + delay 等价于 debounce，且不依赖 @FlowPreview API。
    LaunchedEffect(searchState) {
        snapshotFlow { searchState.text.toString() }
            .collectLatest { value ->
                delay(200)
                onQueryChange(value)
            }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextField(
            state = searchState,
            modifier = Modifier.weight(1f),
            placeholder = { Text("搜索文件名") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (searchState.text.isNotEmpty()) {
                    IconButton(onClick = { searchState.edit { replace(0, length, "") } }) {
                        Icon(Icons.Outlined.Close, contentDescription = "清除搜索")
                    }
                }
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = MaterialTheme.shapes.extraLarge,
            // 胶囊形搜索框不需要 filled TextField 的下划线指示器，置透明；
            // 容器色单独指定为 surfaceContainerHigh，保证在 surface 背景上有可辨识的层级（C5）。
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
            ),
        )

        Box {
            IconButton(onClick = { sortMenuOpen = true }) {
                Icon(Icons.Outlined.Sort, contentDescription = "排序方式（当前${sort.label}）")
            }
            DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { sortMenuOpen = false }) {
                SortMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = { Text(mode.label) },
                        onClick = {
                            sortMenuOpen = false
                            onSortChange(mode)
                        },
                    )
                }
            }
        }
    }
}

/**
 * 筛选用 expressive 的 ToggleButton（material3 1.5.0 已转正，无实验注解）。
 * 这里不用 ButtonGroup 的 connected 形态：3 个短标签在常见宽度下不会溢出，
 * 而 ButtonGroup 的 overflowIndicator 必须自带溢出菜单，属于本屏不需要的复杂度。
 */
@Composable
private fun FilterRow(
    filter: MediaFilter,
    onFilterChange: (MediaFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MediaFilter.entries.forEach { entry ->
            ToggleButton(
                checked = filter == entry,
                onCheckedChange = { onFilterChange(entry) },
            ) {
                Text(entry.label)
            }
        }
    }
}
