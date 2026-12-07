package com.androidmd3.prism.data

import android.net.Uri

/**
 * 一张/一段照片或视频。
 *
 * [uri] 是 SAF 的 document Uri（DocumentsContract.buildDocumentUriUsingTree 的结果），
 * Coil 可以直接用它加载缩略图，Intent 分享/删除也直接用它——都走系统授予的文件夹权限。
 */
data class MediaItem(
    val uri: Uri,
    val documentId: String,
    val name: String,
    val folderId: String,
    val folderName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val lastModified: Long,
) {
    val key: String get() = uri.toString()

    val isVideo: Boolean get() = mimeType.startsWith("video/")

    val isImage: Boolean get() = mimeType.startsWith("image/")

    /** 供界面展示的类型标签，不依赖 MIME 全表。 */
    val kindLabel: String
        get() = when {
            isVideo -> "视频"
            mimeType.contains("png") -> "PNG"
            mimeType.contains("jpeg") || mimeType.contains("jpg") -> "JPEG"
            mimeType.contains("webp") -> "WebP"
            mimeType.contains("gif") -> "GIF"
            mimeType.contains("heic") || mimeType.contains("heif") -> "HEIF"
            else -> "图片"
        }
}

/** 相册/文件夹视图的一个分组。 */
data class MediaFolder(
    val id: String,
    val name: String,
    val count: Int,
    val cover: MediaItem?,
)

/** 时间线上的筛选条件。 */
enum class MediaFilter(val label: String) {
    All("全部"),
    Favorites("收藏"),
    Videos("视频"),
}

/** 排序方式。 */
enum class SortMode(val label: String) {
    Newest("最新优先"),
    Oldest("最早优先"),
    Name("按名称"),
}

/** 一次扫描的结果。 */
data class ScanResult(
    val items: List<MediaItem>,
    val truncated: Boolean,
)

/** 文件夹访问授权的状态。 */
sealed interface FolderAccess {
    data object None : FolderAccess

    data class Granted(
        val uri: Uri,
        val label: String,
        val readOnly: Boolean,
    ) : FolderAccess
}
