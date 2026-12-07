package com.androidmd3.prism.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

/**
 * 缩略图落盘缓存。
 *
 * 为什么需要：SAF 的 `content://` 每次冷启动都要重新向 DocumentsProvider 要数据流、
 * 重新解码 + 读 EXIF。几百张图的目录首屏会明显卡顿（这是第一版留下的已知限制）。
 * 这里把 360px 的缩略图写成 JPEG 落到 `cacheDir/thumbs`，Coil 之后直接读本地文件。
 *
 * 缓存键 = document Uri + 修改时间 + 大小。文件被替换后键变化，自然失效，不需要手动清理。
 * 容量按 LRU 上限 96 MB 裁剪，发生在每批生成结束之后（不在主线程）。
 */
class ThumbnailStore(private val context: Context) {

    private val dir: File = File(context.cacheDir, DIR_NAME).apply { mkdirs() }

    fun fileFor(item: MediaItem): File = File(dir, nameOf(item))

    /** 已经生成过就直接返回，不碰 ContentProvider。 */
    fun cached(item: MediaItem): File? = fileFor(item).takeIf { it.isFile && it.length() > 0L }

    /** 生成（或复用）一张缩略图；失败返回 null，界面回退到原始 Uri。 */
    suspend fun generate(item: MediaItem, targetPx: Int = THUMB_PX): File? =
        withContext(Dispatchers.IO) {
            cached(item)?.let { return@withContext it }
            runCatching {
                val bitmap = ImageDecoding.decode(context, item.uri, targetPx) ?: return@withContext null
                val output = fileFor(item)
                output.outputStream().use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, stream)
                }
                bitmap.recycle()
                if (output.length() > 0L) output else null
            }.onFailure { Log.w(TAG, "缩略图生成失败: ${item.name}", it) }.getOrNull()
        }

    /** 按最后修改时间裁剪到 [maxBytes] 以内。 */
    suspend fun trim(maxBytes: Long = MAX_BYTES) = withContext(Dispatchers.IO) {
        val files = dir.listFiles() ?: return@withContext
        var total = files.sumOf { it.length() }
        if (total <= maxBytes) return@withContext
        files.sortedBy { it.lastModified() }.forEach { file ->
            if (total <= maxBytes) return@forEach
            val size = file.length()
            if (file.delete()) total -= size
        }
    }

    /** 撤销授权时清空，避免留下读不到的旧图。 */
    suspend fun clear() = withContext(Dispatchers.IO) {
        dir.listFiles()?.forEach { it.delete() }
    }

    private fun nameOf(item: MediaItem): String {
        val raw = "${item.key}|${item.lastModified}|${item.sizeBytes}"
        val digest = MessageDigest.getInstance("MD5").digest(raw.toByteArray())
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte) } + ".jpg"
    }

    private companion object {
        const val TAG = "ThumbnailStore"
        const val DIR_NAME = "thumbs"
        const val THUMB_PX = 360
        const val QUALITY = 82
        const val MAX_BYTES = 96L * 1024 * 1024
    }
}
