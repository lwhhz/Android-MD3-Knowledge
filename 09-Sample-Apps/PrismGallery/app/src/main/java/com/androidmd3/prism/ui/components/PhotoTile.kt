package com.androidmd3.prism.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.androidmd3.prism.data.MediaItem

/**
 * 网格里的一个缩略图。
 *
 * 状态：默认 / 选中 / 收藏 / 视频。
 * 无障碍：选中状态同时用勾选图标（非颜色信号，F2）和 stateDescription 表达。
 */
@Composable
fun PhotoTile(
    item: MediaItem,
    thumbnail: java.io.File?,
    onRequestThumbnail: (MediaItem) -> Unit,
    isFavorite: Boolean,
    isSelected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 只在该格子真的被组合出来（= 用户看得到）时才请求缩略图，把生成量跟浏览行为对齐。
    LaunchedEffect(item.key, thumbnail) {
        if (thumbnail == null) onRequestThumbnail(item)
    }

    val shape = MaterialTheme.shapes.medium
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(colorScheme.surfaceVariant)
            .semantics {
                stateDescription = when {
                    selectionMode && isSelected -> "已选中"
                    selectionMode -> "未选中"
                    isFavorite -> "已收藏"
                    else -> "未选中"
                }
            }
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        AsyncImage(
            // 优先用落盘缩略图；还没生成时回退到 content Uri（Coil 会自己解码）。
            model = thumbnail ?: item.uri,
            contentDescription = item.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // 视频角标
        if (item.isVideo) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "视频",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        // 收藏角标
        if (isFavorite && !selectionMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "已收藏",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        if (selectionMode && isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colorScheme.primary.copy(alpha = 0.32f)),
            )
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "已选中",
                tint = colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .size(22.dp),
            )
        }
    }
}
