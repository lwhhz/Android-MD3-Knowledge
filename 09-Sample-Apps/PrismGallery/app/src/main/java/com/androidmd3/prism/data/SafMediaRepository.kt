package com.androidmd3.prism.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

/**
 * 通过 Storage Access Framework 读取照片的唯一入口。
 *
 * 关键点（为什么不用 MediaStore）：
 * - ACTION_OPEN_DOCUMENT_TREE 由**系统选择器**让用户指定一个文件夹，系统授予该文件夹的持久读写权限；
 * - 应用不需要 READ_MEDIA_IMAGES / READ_EXTERNAL_STORAGE / MANAGE_EXTERNAL_STORAGE，
 *   权限边界就是用户挑中的那一棵目录树（见 AndroidManifest.xml 的注释）；
 * - 权限可持久化（takePersistableUriPermission），重启后仍然有效；用户撤销或卸载即失效。
 *
 * 扫描用 DocumentsContract 的 Cursor 查询逐层 BFS，而不是 DocumentFile.listFiles()：
 * DocumentFile 每个方法都要单独查一次 ContentProvider，几百张图会明显变慢；
 * Cursor 一次拿回一个目录的全部子项列（文档 id / 名称 / MIME / 大小 / 修改时间）。
 */
class SafMediaRepository(private val context: Context) {

    private val resolver = context.contentResolver

    /** 记录系统授予的持久权限。返回 readOnly 是否成立。 */
    fun takePersistablePermission(treeUri: Uri): Boolean {
        val readWrite = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        return try {
            resolver.takePersistableUriPermission(treeUri, readWrite)
            false
        } catch (e: SecurityException) {
            // 某些选择器只给读权限；降级成只读，功能上仅禁掉「删除」。
            try {
                resolver.takePersistableUriPermission(treeUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                true
            } catch (e2: SecurityException) {
                Log.w(TAG, "无法持久化文件夹权限", e2)
                false
            }
        }
    }

    fun releasePersistablePermission(treeUri: Uri) {
        runCatching { resolver.releasePersistableUriPermission(treeUri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        runCatching { resolver.releasePersistableUriPermission(treeUri, Intent.FLAG_GRANT_WRITE_URI_PERMISSION) }
    }

    /** 校验上次保存的授权是否还在（用户可能在系统设置里撤销）。 */
    fun hasPermission(treeUri: Uri): Boolean =
        resolver.persistedUriPermissions.any { it.uri == treeUri && it.isReadPermission }

    /** 读文件夹显示名；失败时退回 Uri 最后一段。 */
    fun queryDisplayName(treeUri: Uri): String? = runCatching {
        val docId = DocumentsContract.getTreeDocumentId(treeUri)
        val uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        resolver.query(uri, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    }.getOrNull() ?: runCatching { treeUri.lastPathSegment }.getOrNull()

    suspend fun scan(
        treeUri: Uri,
        onProgress: (found: Int) -> Unit = {},
    ): ScanResult = withContext(Dispatchers.IO) {
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            DocumentsContract.Document.COLUMN_SIZE,
        )

        val rootId = DocumentsContract.getTreeDocumentId(treeUri)
        val rootName = queryDisplayName(treeUri) ?: "已授权文件夹"

        val items = ArrayList<MediaItem>(256)
        val queue = ArrayDeque<Pair<String, String>>()
        queue.addLast(rootId to rootName)
        var visitedDirs = 0
        var truncated = false

        while (queue.isNotEmpty()) {
            coroutineContext.ensureActive()
            if (visitedDirs >= MAX_DIRS || items.size >= MAX_ITEMS) {
                truncated = true
                break
            }
            val (docId, folderName) = queue.removeFirst()
            visitedDirs++

            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
            runCatching {
                resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    val idIdx = cursor.getColumnIndexOrThrow(projection[0])
                    val nameIdx = cursor.getColumnIndexOrThrow(projection[1])
                    val mimeIdx = cursor.getColumnIndexOrThrow(projection[2])
                    val modifiedIdx = cursor.getColumnIndexOrThrow(projection[3])
                    val sizeIdx = cursor.getColumnIndexOrThrow(projection[4])

                    while (cursor.moveToNext()) {
                        val childId = cursor.getString(idIdx) ?: continue
                        val name = cursor.getString(nameIdx) ?: "(未命名)"
                        val mime = cursor.getString(mimeIdx) ?: ""
                        if (name.startsWith(".")) continue

                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            queue.addLast(childId to name)
                        } else if (mime.startsWith("image/") || mime.startsWith("video/")) {
                            val modified = if (cursor.isNull(modifiedIdx)) 0L else cursor.getLong(modifiedIdx)
                            val size = if (cursor.isNull(sizeIdx)) 0L else cursor.getLong(sizeIdx)
                            items.add(
                                MediaItem(
                                    uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId),
                                    documentId = childId,
                                    name = name,
                                    folderId = docId,
                                    folderName = folderName,
                                    mimeType = mime,
                                    sizeBytes = size,
                                    lastModified = modified,
                                ),
                            )
                            if (items.size % 64 == 0) onProgress(items.size)
                            if (items.size >= MAX_ITEMS) {
                                truncated = true
                                break
                            }
                        }
                    }
                }
            }.onFailure { Log.w(TAG, "扫描目录失败: $folderName", it) }

            onProgress(items.size)
        }

        ScanResult(
            items = items.sortedByDescending { it.lastModified },
            truncated = truncated,
        )
    }

    /**
     * 把编辑后的位图作为新文档写进原图所在目录，返回新文档 Uri。
     *
     * 为什么不用 DocumentsContract.deleteDocument + 重建同名文件：
     * 覆盖原图是不可逆的破坏性操作，且会让用户的照片「凭空变成裁剪版」。
     * 这里一律生成 `xxx-edited-HHmmss.jpg` 副本，原图不动。
     */
    suspend fun createEditedCopy(
        item: MediaItem,
        treeUri: Uri,
        bitmap: android.graphics.Bitmap,
        displayName: String,
    ): Uri? = withContext(Dispatchers.IO) {
        runCatching {
            val parent = DocumentsContract.buildDocumentUriUsingTree(treeUri, item.folderId)
            val created = DocumentsContract.createDocument(
                resolver,
                parent,
                "image/jpeg",
                displayName,
            ) ?: return@runCatching null
            val written = resolver.openOutputStream(created)?.use { output ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, output)
            } ?: false
            if (written) created else null
        }.onFailure { Log.w(TAG, "写入编辑副本失败", it) }.getOrNull()
    }

    /** 删除单个文档；返回是否成功。需要写权限，否则系统会抛 SecurityException。 */
    suspend fun delete(documentUri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching { DocumentsContract.deleteDocument(resolver, documentUri) }
            .onFailure { Log.w(TAG, "删除失败", it) }
            .getOrDefault(false)
    }

    private companion object {
        const val TAG = "SafMediaRepository"
        const val MAX_DIRS = 400
        const val MAX_ITEMS = 4000
    }
}
