package com.androidmd3.voyage.ui.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.androidmd3.voyage.data.ThemeMode
import com.androidmd3.voyage.data.VoyageSettings
import com.androidmd3.voyage.ui.components.SelectableFilterChip
import com.androidmd3.voyage.ui.theme.LocalSpacing
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: VoyageSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onExpressiveMotionChange: (Boolean) -> Unit,
    onSimulateFailureChange: (Boolean) -> Unit,
    onResetData: () -> Unit,
    onBack: () -> Unit,
) {
    val spacing = LocalSpacing.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showResetDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = spacing.xxl),
        ) {
            item(key = "appearance-title") {
                SectionTitle("外观")
            }
            item(key = "theme-mode") {
                Column(modifier = Modifier.padding(horizontal = spacing.lg)) {
                    Text(
                        text = "主题",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = spacing.sm),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            SelectableFilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = mode.label,
                            )
                        }
                    }
                }
            }
            item(key = "dynamic") {
                ListItem(
                    headlineContent = { Text("动态取色") },
                    supportingContent = { Text("API 31+ 跟随系统壁纸；关闭后用官方 baseline 配色") },
                    trailingContent = {
                        Switch(
                            checked = settings.dynamicColor,
                            onCheckedChange = onDynamicColorChange,
                        )
                    },
                )
            }
            item(key = "motion") {
                ListItem(
                    headlineContent = { Text("表现力动效") },
                    supportingContent = { Text("在 spring standard / expressive 之间切换") },
                    trailingContent = {
                        Switch(
                            checked = settings.expressiveMotion,
                            onCheckedChange = onExpressiveMotionChange,
                        )
                    },
                )
            }

            item(key = "demo-title") {
                SectionTitle("演示")
            }
            item(key = "failure") {
                ListItem(
                    headlineContent = { Text("模拟加载失败") },
                    supportingContent = { Text("打开后首页与行程页会显示错误态，可点重试恢复") },
                    trailingContent = {
                        Switch(
                            checked = settings.simulateFailure,
                            onCheckedChange = onSimulateFailureChange,
                        )
                    },
                )
            }
            item(key = "reset") {
                ListItem(
                    modifier = Modifier.clickable { showResetDialog = true },
                    leadingContent = { Icon(Icons.Outlined.Delete, contentDescription = null) },
                    headlineContent = { Text("重置示例数据") },
                    supportingContent = { Text("恢复到内置的 4 条行程与全部日程") },
                )
            }

            item(key = "about-title") {
                SectionTitle("关于")
            }
            item(key = "about") {
                Column(
                    modifier = Modifier.padding(horizontal = spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text(text = "行迹 Voyage 1.0.0", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "本范例不联网、不申请权限；行程、清单与备注只保存在本机示例数据里。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "设计依据：m3.material.io 与 developer.android.com；知识库快照核验日期 2026-12-07。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "组件规范页的数值与来源见「规范」页；版本号只从知识库快照读取，不猜测。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item(key = "divider") {
                HorizontalDivider(modifier = Modifier.padding(vertical = spacing.md))
            }
            item(key = "license") {
                Text(
                    text = "示例代码用于演示 Material 3 规范；素材与插画由主题色生成。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = spacing.lg),
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("重置示例数据？") },
            text = { Text("当前新建或修改的行程会被清除，恢复到内置的 4 条行程。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetData()
                        scope.launch { snackbarHostState.showSnackbar("示例数据已重置") }
                    },
                ) {
                    Text("重置", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("取消")
                }
            },
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    val spacing = LocalSpacing.current
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = spacing.lg, end = spacing.lg, top = spacing.lg, bottom = spacing.sm),
    )
}
