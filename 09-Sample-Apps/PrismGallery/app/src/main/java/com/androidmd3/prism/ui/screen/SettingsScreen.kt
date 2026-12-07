package com.androidmd3.prism.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.androidmd3.prism.data.FolderAccess
import com.androidmd3.prism.ui.GalleryUiState
import com.androidmd3.prism.ui.components.AppEmptyState

/**
 * 设置：授权管理 + 外观偏好 + 关于。
 * 外观开关直接改变 PrismTheme 的入参（见 MainActivity），所以改动立刻可见。
 */
@Composable
fun SettingsScreen(
    state: GalleryUiState,
    onPickFolder: () -> Unit,
    onRevoke: () -> Unit,
    onRescan: () -> Unit,
    onDynamicColor: (Boolean) -> Unit,
    onExpressiveMotion: (Boolean) -> Unit,
    onGridColumns: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val granted = state.access as? FolderAccess.Granted

    LazyColumn(modifier = modifier.fillMaxSize()) {
        item(key = "sec-access") { SettingsSectionTitle("文件夹访问") }

        item(key = "access-row") {
            ListItem(
                headlineContent = {
                    Text(granted?.label ?: "未授权任何文件夹")
                },
                supportingContent = {
                    Text(
                        when {
                            granted == null -> "点右侧按钮用系统选择器挑一个照片文件夹"
                            granted.readOnly -> "已授予读取权限（不含删除），可随时在系统设置里撤销"
                            else -> "已授予读写权限，可在这里删除照片"
                        },
                    )
                },
                leadingContent = { Icon(Icons.Outlined.Folder, contentDescription = null) },
                trailingContent = {
                    OutlinedButton(onClick = onPickFolder) {
                        Text(if (granted == null) "选择" else "更换")
                    }
                },
            )
        }

        item(key = "access-note") {
            ListItem(
                headlineContent = { Text("这个 App 没有申请存储权限") },
                supportingContent = {
                    Text(
                        "照片访问完全走 Storage Access Framework：权限边界就是你选中的那棵文件夹树，" +
                            "记录在系统的持久授权里。撤销授权或卸载后立即失效。",
                    )
                },
                leadingContent = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            )
        }

        if (granted != null) {
            item(key = "access-actions") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(onClick = onRescan) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null)
                        Text("重新扫描", modifier = Modifier.padding(start = 8.dp))
                    }
                    TextButton(onClick = onRevoke) { Text("撤销授权") }
                }
            }
        }

        item(key = "divider-1") { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }
        item(key = "sec-appearance") { SettingsSectionTitle("外观") }

        item(key = "dynamic-color") {
            ListItem(
                headlineContent = { Text("动态取色") },
                supportingContent = {
                    Text("API 31+ 跟随系统壁纸配色；关闭后使用 Expressive 官方默认配色")
                },
                trailingContent = {
                    Switch(checked = state.dynamicColor, onCheckedChange = onDynamicColor)
                },
            )
        }

        item(key = "expressive-motion") {
            ListItem(
                headlineContent = { Text("Expressive 动效") },
                supportingContent = {
                    Text("MotionScheme.expressive() 的弹簧参数更夸张（damping 0.8/0.6，stiffness 380/800）")
                },
                trailingContent = {
                    Switch(checked = state.expressiveMotion, onCheckedChange = onExpressiveMotion)
                },
            )
        }

        item(key = "columns") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = "网格列数",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(2, 3, 4, 5).forEach { columns ->
                        ToggleButton(
                            checked = state.gridColumns == columns,
                            onCheckedChange = { onGridColumns(columns) },
                        ) {
                            Text("$columns 列")
                        }
                    }
                }
            }
        }

        item(key = "divider-2") { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }
        item(key = "sec-data") { SettingsSectionTitle("数据") }

        item(key = "counts") {
            ListItem(
                headlineContent = { Text("已索引 ${state.allItems.size} 项") },
                supportingContent = {
                    Text("收藏 ${state.favoriteCount} 项 · 相册 ${state.folders.size} 个")
                },
                leadingContent = { Icon(Icons.Outlined.PhotoLibrary, contentDescription = null) },
            )
        }

        item(key = "favorites-note") {
            ListItem(
                headlineContent = { Text("收藏只存在本机") },
                supportingContent = {
                    Text("收藏是 Prism 自己的标记，不会写回照片文件，也不会同步到云端。")
                },
                leadingContent = { Icon(Icons.Outlined.StarBorder, contentDescription = null) },
            )
        }

        item(key = "divider-3") { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }
        item(key = "sec-about") { SettingsSectionTitle("关于") }

        item(key = "about") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Prism 相册 1.0.0", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Material 3 Expressive 示例相册。主题为 MaterialExpressiveTheme，" +
                        "组件全部来自 androidx.compose.material3 1.5.0，图片解码使用 Coil 3。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        item(key = "footer-spacer") { Column(Modifier.padding(bottom = 32.dp)) {} }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}
