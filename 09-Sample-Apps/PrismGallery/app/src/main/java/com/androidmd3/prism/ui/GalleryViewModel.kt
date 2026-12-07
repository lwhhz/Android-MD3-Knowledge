package com.androidmd3.prism.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.androidmd3.prism.data.FolderAccess
import com.androidmd3.prism.data.MediaFilter
import com.androidmd3.prism.data.MediaFolder
import com.androidmd3.prism.data.MediaItem
import com.androidmd3.prism.data.PrismPrefs
import com.androidmd3.prism.data.SafMediaRepository
import com.androidmd3.prism.data.SortMode
import com.androidmd3.prism.data.ThumbnailStore
import java.io.File
import java.util.Collections
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 内容区的四态（加载 / 空 / 错误 / 有内容）由 [ContentState] + 列表长度共同表达，避免平行 Boolean。 */
sealed interface ContentState {
    data object NoAccess : ContentState
    data class PermissionLost(val label: String) : ContentState
    data object Scanning : ContentState
    data class Loaded(val truncated: Boolean) : ContentState
    data class Failed(val reason: String) : ContentState
}

data class GalleryUiState(
    val access: FolderAccess = FolderAccess.None,
    val content: ContentState = ContentState.NoAccess,
    val allItems: List<MediaItem> = emptyList(),
    val visible: List<MediaItem> = emptyList(),
    val folders: List<MediaFolder> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val selected: Set<String> = emptySet(),
    val query: String = "",
    val filter: MediaFilter = MediaFilter.All,
    val activeFolderId: String? = null,
    val sort: SortMode = SortMode.Newest,
    /** 已落盘的缩略图：key -> cacheDir 下的文件。命中就不必再走 ContentProvider。 */
    val thumbnails: Map<String, File> = emptyMap(),
    val gridColumns: Int = 3,
    val dynamicColor: Boolean = true,
    val expressiveMotion: Boolean = true,
    val message: String? = null,
    val selectionActive: Boolean = false,
    /** 进入裁剪/旋转编辑的那张图；null = 编辑器关闭。 */
    val editorTarget: MediaItem? = null,
) {
    val selectionMode: Boolean get() = selectionActive

    val isEmpty: Boolean get() = content is ContentState.Loaded && visible.isEmpty()

    val favoriteCount: Int get() = allItems.count { favorites.contains(it.key) }
}

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PrismPrefs(application)
    private val repository = SafMediaRepository(application)
    private val thumbStore = ThumbnailStore(application)

    private val _state = MutableStateFlow(
        GalleryUiState(
            favorites = prefs.favorites,
            gridColumns = prefs.gridColumns,
            dynamicColor = prefs.dynamicColor,
            expressiveMotion = prefs.expressiveMotion,
            sort = prefs.sortMode,
        ).recomputed(),
    )
    val state: StateFlow<GalleryUiState> = _state.asStateFlow()

    private var scanJob: Job? = null

    /**
     * 缩略图按需生成：两个 worker 消费队列。
     *
     * 为什么不再「扫完就全量生成」：2302 张图意味着 2302 次 ContentProvider 打开 + 解码，
     * 真机上预热十几秒也只落了几张盘，等于把主线程之外的时间全浪费在用户看不到的图上。
     * 现在由网格在**首次显示某个格子时**请求，生成量天然与浏览行为对齐。
     */
    private val thumbQueue = Channel<MediaItem>(Channel.UNLIMITED)
    private val queuedThumbs = Collections.synchronizedSet(mutableSetOf<String>())
    private var thumbWorkers: List<Job> = emptyList()

    init {
        restoreAccess()
    }

    // ---------------------------------------------------------------- 授权

    /** 重新读取已保存的文件夹授权；App 启动、回到前台时都会走一次。 */
    fun restoreAccess() {
        val uri = prefs.treeUri
        if (uri == null) {
            _state.update { it.copy(access = FolderAccess.None, content = ContentState.NoAccess) }
            return
        }
        val label = prefs.folderLabel ?: uri.lastPathSegment ?: "已授权文件夹"
        if (!repository.hasPermission(uri)) {
            _state.update {
                it.copy(
                    access = FolderAccess.None,
                    content = ContentState.PermissionLost(label),
                )
            }
            return
        }
        val granted = FolderAccess.Granted(uri = uri, label = label, readOnly = prefs.readOnly)
        _state.update { it.copy(access = granted) }
        scan()
    }

    /** 系统文件夹选择器返回后调用。 */
    fun onFolderPicked(uri: Uri?) {
        if (uri == null) return
        val readOnly = repository.takePersistablePermission(uri)
        val label = repository.queryDisplayName(uri) ?: "已授权文件夹"
        prefs.treeUri = uri
        prefs.folderLabel = label
        prefs.readOnly = readOnly
        _state.update {
            it.copy(
                access = FolderAccess.Granted(uri = uri, label = label, readOnly = readOnly),
                selected = emptySet(),
                selectionActive = false,
                activeFolderId = null,
                content = ContentState.Scanning,
            )
        }
        scan()
    }

    fun revokeAccess() {
        val granted = (_state.value.access as? FolderAccess.Granted) ?: return
        repository.releasePersistablePermission(granted.uri)
        prefs.treeUri = null
        prefs.folderLabel = null
        scanJob?.cancel()
        queuedThumbs.clear()
        viewModelScope.launch { thumbStore.clear() }
        _state.update {
            it.copy(
                thumbnails = emptyMap(),
                access = FolderAccess.None,
                content = ContentState.NoAccess,
                allItems = emptyList(),
                visible = emptyList(),
                folders = emptyList(),
                selected = emptySet(),
                activeFolderId = null,
                message = "已撤销文件夹授权",
            )
        }
    }

    // ---------------------------------------------------------------- 扫描

    fun scan() {
        val granted = (_state.value.access as? FolderAccess.Granted) ?: return
        scanJob?.cancel()
        _state.update {
            it.copy(content = ContentState.Scanning, selected = emptySet(), selectionActive = false)
        }
        scanJob = viewModelScope.launch {
            try {
                val result = repository.scan(granted.uri) { found ->
                    _state.update { current ->
                        if (current.content is ContentState.Scanning) current else current
                    }
                }
                _state.update { current ->
                    current.copy(
                        allItems = result.items,
                        content = ContentState.Loaded(truncated = result.truncated),
                        message = if (result.truncated) "文件较多，仅载入前 4000 张" else current.message,
                    ).recomputed()
                }
                prewarmThumbnails(result.items)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: SecurityException) {
                _state.update {
                    it.copy(
                        content = ContentState.PermissionLost(granted.label),
                        access = FolderAccess.None,
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(content = ContentState.Failed(e.message ?: "读取失败"))
                }
            }
        }
    }

    /** 首屏只需要少量图，预热前 60 项即可，其余交给按需请求。 */
    private fun prewarmThumbnails(items: List<MediaItem>) {
        startThumbnailWorkers()
        val cached = items.take(PREWARM).mapNotNull { item ->
            thumbStore.cached(item)?.let { item.key to it }
        }
        if (cached.isNotEmpty()) {
            val map = cached.toMap()
            _state.update { it.copy(thumbnails = it.thumbnails + map) }
        }
        items.take(PREWARM).forEach { requestThumbnail(it) }
    }

    /** 网格首次显示某个格子时调用；已在缓存/排队中则直接返回。 */
    fun requestThumbnail(item: MediaItem) {
        // 视频不走这条链路：BitmapFactory 解不出帧，交给 Coil 的首帧解码即可，
        // 否则每次失败都会重新入队、白白打开一次 provider。
        if (item.isVideo) return
        thumbStore.cached(item)?.let { file ->
            if (_state.value.thumbnails[item.key] == null) {
                _state.update { it.copy(thumbnails = it.thumbnails + (item.key to file)) }
            }
            return
        }
        startThumbnailWorkers()
        if (!queuedThumbs.add(item.key)) return
        thumbQueue.trySend(item)
    }

    private fun startThumbnailWorkers() {
        if (thumbWorkers.isNotEmpty()) return
        thumbWorkers = List(THUMB_WORKERS) {
            viewModelScope.launch {
                var generated = 0
                for (item in thumbQueue) {
                    val file = thumbStore.generate(item)
                    queuedThumbs.remove(item.key)
                    if (file != null) {
                        _state.update { current ->
                            current.copy(thumbnails = current.thumbnails + (item.key to file))
                        }
                        generated++
                        if (generated % TRIM_EVERY == 0) thumbStore.trim()
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- 筛选与排序

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query).recomputed() }
    }

    fun onFilterChange(filter: MediaFilter) {
        _state.update { it.copy(filter = filter).recomputed() }
    }

    fun onFolderFilter(folderId: String?) {
        _state.update { it.copy(activeFolderId = folderId).recomputed() }
    }

    fun onSortChange(sort: SortMode) {
        prefs.sortMode = sort
        _state.update { it.copy(sort = sort).recomputed() }
    }

    // ---------------------------------------------------------------- 多选与收藏

    /** 进入多选模式（此时还没有选中任何项）。 */
    fun enterSelection() {
        _state.update { it.copy(selectionActive = true) }
    }

    fun toggleSelection(key: String) {
        _state.update { current ->
            val next = if (key in current.selected) current.selected - key else current.selected + key
            // 取消最后一项时不自动退出多选，避免误退；退出由 clearSelection 显式触发。
            current.copy(selected = next, selectionActive = true)
        }
    }

    fun clearSelection() {
        _state.update { it.copy(selected = emptySet(), selectionActive = false) }
    }

    fun selectAllVisible() {
        _state.update {
            it.copy(selected = it.visible.map { item -> item.key }.toSet(), selectionActive = true)
        }
    }

    fun toggleFavorite(key: String) {
        _state.update { current ->
            val next = if (key in current.favorites) current.favorites - key else current.favorites + key
            prefs.favorites = next
            current.copy(favorites = next).recomputed()
        }
    }

    /** 删除当前选中的条目（走 SAF 的 DocumentsContract.deleteDocument）。 */
    fun deleteSelected() {
        val granted = _state.value.access as? FolderAccess.Granted ?: return
        if (granted.readOnly) {
            _state.update { it.copy(message = "该文件夹只有读取权限，无法删除") }
            return
        }
        val targets = _state.value.allItems.filter { it.key in _state.value.selected }
        if (targets.isEmpty()) return
        viewModelScope.launch {
            val deletedKeys = mutableSetOf<String>()
            targets.forEach { item ->
                if (repository.delete(item.uri)) deletedKeys += item.key
            }
            _state.update { current ->
                val remaining = current.allItems.filterNot { it.key in deletedKeys }
                val favorites = (current.favorites - deletedKeys)
                prefs.favorites = favorites
                current.copy(
                    allItems = remaining,
                    favorites = favorites,
                    selected = current.selected - deletedKeys,
                    selectionActive = (current.selected - deletedKeys).isNotEmpty(),
                    message = when {
                        deletedKeys.isEmpty() -> "删除失败：系统拒绝了该操作"
                        deletedKeys.size < targets.size -> "已删除 ${deletedKeys.size} 项，${targets.size - deletedKeys.size} 项失败"
                        else -> "已删除 ${deletedKeys.size} 项"
                    },
                ).recomputed()
            }
        }
    }

    /** 回到前台时只校验授权是否还在，不重新扫描（扫描只在用户显式请求时发生）。 */
    fun checkPermissionOnResume() {
        val uri = prefs.treeUri ?: return
        if (_state.value.access !is FolderAccess.Granted) return
        if (!repository.hasPermission(uri)) {
            _state.update {
                it.copy(
                    access = FolderAccess.None,
                    content = ContentState.PermissionLost(prefs.folderLabel ?: "已授权文件夹"),
                )
            }
        }
    }

    /** 大图页里的单条删除。 */
    fun deleteItem(key: String) {
        val granted = _state.value.access as? FolderAccess.Granted ?: return
        if (granted.readOnly) {
            _state.update { it.copy(message = "该文件夹只有读取权限，无法删除") }
            return
        }
        val item = _state.value.allItems.firstOrNull { it.key == key } ?: return
        viewModelScope.launch {
            val deleted = repository.delete(item.uri)
            _state.update { current ->
                if (!deleted) {
                    current.copy(message = "删除失败：系统拒绝了该操作")
                } else {
                    val favorites = current.favorites - key
                    prefs.favorites = favorites
                    current.copy(
                        allItems = current.allItems.filterNot { it.key == key },
                        favorites = favorites,
                        selected = current.selected - key,
                        message = "已删除 1 项",
                    ).recomputed()
                }
            }
        }
    }

    // ---------------------------------------------------------------- 编辑

    fun openEditor(item: MediaItem) {
        _state.update { it.copy(editorTarget = item) }
    }

    fun closeEditor() {
        _state.update { it.copy(editorTarget = null) }
    }

    /** 把编辑结果作为**新文件**写进同一个文件夹（不覆盖原图）。 */
    fun saveEditedCopy(item: MediaItem, bitmap: android.graphics.Bitmap) {
        val granted = _state.value.access as? FolderAccess.Granted ?: return
        if (granted.readOnly) {
            _state.update { it.copy(message = "该文件夹只有读取权限，无法保存") }
            return
        }
        viewModelScope.launch {
            val name = buildEditedName(item.name)
            val created = repository.createEditedCopy(item, granted.uri, bitmap, name)
            _state.update {
                it.copy(
                    editorTarget = null,
                    message = if (created != null) "已保存编辑副本：$name" else "保存失败：无法写入文件夹",
                )
            }
            if (created != null) scan()
        }
    }

    private companion object {
        const val THUMB_WORKERS = 2
        const val PREWARM = 60
        const val TRIM_EVERY = 64
    }

    private fun buildEditedName(original: String): String {
        val dot = original.lastIndexOf('.')
        val base = if (dot > 0) original.substring(0, dot) else original
        val stamp = java.time.LocalTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("HHmmss"),
        )
        return "$base-edited-$stamp.jpg"
    }

    // ---------------------------------------------------------------- 偏好

    fun setGridColumns(columns: Int) {
        prefs.gridColumns = columns
        _state.update { it.copy(gridColumns = columns) }
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.dynamicColor = enabled
        _state.update { it.copy(dynamicColor = enabled) }
    }

    fun setExpressiveMotion(enabled: Boolean) {
        prefs.expressiveMotion = enabled
        _state.update { it.copy(expressiveMotion = enabled) }
    }

    fun showMessage(text: String) {
        _state.update { it.copy(message = text) }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    override fun onCleared() {
        super.onCleared()
        thumbQueue.close()
    }

    private fun GalleryUiState.recomputed(): GalleryUiState {
        val filtered = allItems.asSequence()
            .filter { activeFolderId == null || it.folderId == activeFolderId }
            .filter { filter != MediaFilter.Favorites || favorites.contains(it.key) }
            .filter { filter != MediaFilter.Videos || it.isVideo }
            .filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) }
            .let { sequence ->
                when (sort) {
                    SortMode.Newest -> sequence.sortedByDescending { it.lastModified }
                    SortMode.Oldest -> sequence.sortedBy { it.lastModified }
                    SortMode.Name -> sequence.sortedBy { it.name.lowercase() }
                }
            }
            .toList()

        val folders = allItems.groupBy { it.folderId }
            .map { (id, list) ->
                MediaFolder(
                    id = id,
                    name = list.first().folderName,
                    count = list.size,
                    cover = list.maxByOrNull { it.lastModified },
                )
            }
            .sortedByDescending { it.count }

        return copy(visible = filtered, folders = folders)
    }
}
