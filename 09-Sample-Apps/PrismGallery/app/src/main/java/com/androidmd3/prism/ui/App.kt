package com.androidmd3.prism.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.androidmd3.prism.data.FolderAccess
import com.androidmd3.prism.data.MediaItem
import com.androidmd3.prism.ui.screen.EditorScreen
import com.androidmd3.prism.ui.screen.FavoritesScreen
import com.androidmd3.prism.ui.screen.FoldersScreen
import com.androidmd3.prism.ui.screen.SettingsScreen
import com.androidmd3.prism.ui.screen.TimelineScreen
import com.androidmd3.prism.ui.screen.ViewerScreen

object Destinations {
    const val TIMELINE = "timeline"
    const val FOLDERS = "folders"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
}

private data class TabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val tabs = listOf(
    TabItem(Destinations.TIMELINE, "时间线", Icons.Outlined.PhotoLibrary),
    TabItem(Destinations.FOLDERS, "相册", Icons.Outlined.Folder),
    TabItem(Destinations.FAVORITES, "收藏", Icons.Outlined.StarBorder),
    TabItem(Destinations.SETTINGS, "设置", Icons.Outlined.Settings),
)

/**
 * App 外壳：底部导航 + 每个页面的顶栏 + 全屏大图覆盖层。
 *
 * 为什么用覆盖层而不是把大图做成一个导航目的地：
 * 大图需要盖住底部导航栏、且返回时应该原样回到网格位置。
 * 覆盖层天然满足这两点，还省掉一整套路由参数的编解码。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrismApp(
    state: GalleryUiState,
    viewModel: GalleryViewModel,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: Destinations.TIMELINE

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var viewerKey by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmBatchDelete by remember { mutableStateOf(false) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri -> viewModel.onFolderPicked(uri) }

    val favoriteItems = remember(state.allItems, state.favorites) {
        state.allItems.filter { state.favorites.contains(it.key) }
    }
    val viewerItems = if (route == Destinations.FAVORITES) favoriteItems else state.visible
    val canDelete = (state.access as? FolderAccess.Granted)?.readOnly == false

    LaunchedEffect(state.message) {
        val message = state.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeMessage()
        }
    }

    val onShare: (MediaItem) -> Unit = { item ->
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = item.mimeType
            putExtra(Intent.EXTRA_STREAM, item.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "分享照片"))
        }.onFailure { viewModel.showMessage("没有可用的分享应用") }
    }

    // 返回键优先级：编辑器 → 大图 → 多选 → 最后才交给系统退出 App。
    // 不接这些，多选状态下按返回会直接退出应用（真机验证发现的缺陷）。
    BackHandler(enabled = state.editorTarget == null && viewerKey != null) { viewerKey = null }
    BackHandler(enabled = state.editorTarget == null && viewerKey == null && state.selectionMode) {
        viewModel.clearSelection()
    }
    BackHandler(enabled = state.editorTarget != null) { viewModel.closeEditor() }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                if (state.selectionMode) {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = { viewModel.clearSelection() }) {
                                Icon(Icons.Outlined.Close, contentDescription = "退出多选")
                            }
                        },
                        title = { Text("已选 ${state.selected.size} 项") },
                        actions = {
                            IconButton(onClick = { viewModel.selectAllVisible() }) {
                                Icon(Icons.Outlined.SelectAll, contentDescription = "全选当前列表")
                            }
                            IconButton(
                                onClick = { confirmBatchDelete = true },
                                enabled = canDelete && state.selected.isNotEmpty(),
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "删除所选")
                            }
                        },
                    )
                } else {
                    TopAppBar(
                        title = {
                            Text(
                                text = when (route) {
                                    Destinations.FOLDERS -> "相册"
                                    Destinations.FAVORITES -> "收藏"
                                    Destinations.SETTINGS -> "设置"
                                    else -> "Prism 相册"
                                },
                            )
                        },
                        actions = {
                            if (route == Destinations.TIMELINE &&
                                state.content is ContentState.Loaded
                            ) {
                                IconButton(onClick = { viewModel.scan() }) {
                                    Icon(Icons.Outlined.Refresh, contentDescription = "重新扫描文件夹")
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                    )
                }
            },
            bottomBar = {
                if (!state.selectionMode && viewerKey == null) {
                    NavigationBar {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = route == tab.route,
                                onClick = {
                                    if (route != tab.route) {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = null) },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                // 只在「已经有照片」时给多选入口。没有照片时，空态里已经有「选择照片文件夹」按钮，
                // 这里再放一个 FAB 就是两个同级强调（android-ui-rules B2）。
                if (route == Destinations.TIMELINE &&
                    !state.selectionMode &&
                    state.allItems.isNotEmpty()
                ) {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.enterSelection() },
                        icon = { Icon(Icons.Outlined.CheckCircle, contentDescription = null) },
                        text = { Text("多选") },
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Destinations.TIMELINE,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                composable(Destinations.TIMELINE) {
                    TimelineScreen(
                        state = state,
                        onPickFolder = { folderPicker.launch(null) },
                        onOpenViewer = { item -> viewerKey = item.key },
                        onToggleSelection = viewModel::toggleSelection,
                        onLongPressSelect = viewModel::toggleSelection,
                        onRequestThumbnail = viewModel::requestThumbnail,
                        onQueryChange = viewModel::onQueryChange,
                        onFilterChange = viewModel::onFilterChange,
                        onSortChange = viewModel::onSortChange,
                        onRescan = viewModel::scan,
                        onClearFilters = {
                            viewModel.onQueryChange("")
                            viewModel.onFilterChange(com.androidmd3.prism.data.MediaFilter.All)
                            viewModel.onFolderFilter(null)
                        },
                        bottomInset = 0.dp,
                    )
                }

                composable(Destinations.FOLDERS) {
                    FoldersScreen(
                        folders = state.folders,
                        totalCount = state.allItems.size,
                        activeFolderId = state.activeFolderId,
                        onFolderSelected = { folderId ->
                            viewModel.onFolderFilter(folderId)
                            navController.navigate(Destinations.TIMELINE) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onPickFolder = { folderPicker.launch(null) },
                    )
                }

                composable(Destinations.FAVORITES) {
                    FavoritesScreen(
                        favoriteItems = favoriteItems,
                        thumbnails = state.thumbnails,
                        favorites = state.favorites,
                        selected = state.selected,
                        selectionMode = state.selectionMode,
                        columns = state.gridColumns,
                        onOpenViewer = { item -> viewerKey = item.key },
                        onToggleSelection = viewModel::toggleSelection,
                        onLongPressSelect = viewModel::toggleSelection,
                        onRequestThumbnail = viewModel::requestThumbnail,
                        onGoTimeline = {
                            navController.navigate(Destinations.TIMELINE) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }

                composable(Destinations.SETTINGS) {
                    SettingsScreen(
                        state = state,
                        onPickFolder = { folderPicker.launch(null) },
                        onRevoke = viewModel::revokeAccess,
                        onRescan = viewModel::scan,
                        onDynamicColor = viewModel::setDynamicColor,
                        onExpressiveMotion = viewModel::setExpressiveMotion,
                        onGridColumns = viewModel::setGridColumns,
                    )
                }
            }
        }

        val currentViewerKey = viewerKey
        if (currentViewerKey != null) {
            ViewerScreen(
                items = viewerItems,
                initialKey = currentViewerKey,
                favorites = state.favorites,
                canDelete = canDelete,
                onClose = { viewerKey = null },
                onToggleFavorite = viewModel::toggleFavorite,
                onEdit = { item -> viewModel.openEditor(item) },
                onShare = onShare,
                onDelete = { item ->
                    viewerKey = null
                    viewModel.deleteItem(item.key)
                },
            )
        }

        // 编辑器必须在大图**之后**组合，否则会被全屏大图盖住（真机验证发现的层级 bug）。
        val editorTarget = state.editorTarget
        if (editorTarget != null) {
            EditorScreen(
                item = editorTarget,
                onClose = viewModel::closeEditor,
                onSave = { bitmap ->
                    // 保存后回到网格：保存会触发重新扫描，新副本作为新条目出现。
                    viewerKey = null
                    viewModel.saveEditedCopy(editorTarget, bitmap)
                },
            )
        }
    }

    if (confirmBatchDelete) {
        AlertDialog(
            onDismissRequest = { confirmBatchDelete = false },
            title = { Text("删除所选的 ${state.selected.size} 项？") },
            text = { Text("会从授权文件夹里永久删除这些文件，无法撤销。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmBatchDelete = false
                        viewModel.deleteSelected()
                    },
                ) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { confirmBatchDelete = false }) { Text("取消") }
            },
        )
    }
}
