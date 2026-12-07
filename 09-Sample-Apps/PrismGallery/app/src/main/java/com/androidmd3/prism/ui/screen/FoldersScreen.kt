package com.androidmd3.prism.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.androidmd3.prism.data.MediaFolder
import com.androidmd3.prism.ui.components.AppEmptyState

/**
 * 相册（= 授权树里的文件夹分组）。
 * 点一行回到时间线并加上该文件夹的筛选；
 * 顶部「全部照片」用来取消筛选。
 */
@Composable
fun FoldersScreen(
    folders: List<MediaFolder>,
    totalCount: Int,
    activeFolderId: String?,
    onFolderSelected: (String?) -> Unit,
    onPickFolder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (folders.isEmpty()) {
        AppEmptyState(
            modifier = modifier.fillMaxSize(),
            title = "还没有可浏览的相册",
            description = "先授权一个照片文件夹，Prism 会按子目录把它们整理成相册。",
            actionLabel = "选择照片文件夹",
            onAction = onPickFolder,
        )
        return
    }

    LazyColumn(modifier = modifier.fillMaxSize()) {
        item(key = "all") {
            ListItem(
                headlineContent = { Text("全部照片") },
                supportingContent = { Text("授权树内全部 $totalCount 项") },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onFolderSelected(null) },
                tonalElevation = if (activeFolderId == null) 2.dp else 0.dp,
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }

        items(items = folders, key = { it.id }) { folder ->
            ListItem(
                headlineContent = { Text(folder.name) },
                supportingContent = { Text("${folder.count} 项") },
                leadingContent = {
                    if (folder.cover != null) {
                        AsyncImage(
                            model = folder.cover.uri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                    } else {
                        Icon(Icons.Outlined.Folder, contentDescription = null)
                    }
                },
                trailingContent = {
                    if (activeFolderId == folder.id) {
                        Text(
                            text = "筛选中",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onFolderSelected(folder.id) },
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }

        item(key = "footer") {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    text = "相册按文件夹划分，不做自动分类。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
