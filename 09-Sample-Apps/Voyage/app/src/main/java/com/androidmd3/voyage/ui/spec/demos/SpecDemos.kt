package com.androidmd3.voyage.ui.spec.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.androidmd3.voyage.ui.components.DestinationArt
import com.androidmd3.voyage.ui.theme.LocalSpacing
import kotlinx.coroutines.launch

/**
 * 18 个深做组件的活示例。
 * 每个示例只用官方组件；实验性 API 在各自页面注明，不在这里偷偷替代。
 * 本文件的 @OptIn 只覆盖 ModalBottomSheet / DatePicker / TimePicker 等仍标实验性的演示。
 */
@Composable
fun SpecDemo(key: String, modifier: Modifier = Modifier) {
    when (key) {
        "app-bars" -> AppBarsDemo(modifier)
        "navigation-bar" -> NavigationBarDemo(modifier)
        "navigation-rail" -> NavigationRailDemo(modifier)
        "buttons" -> ButtonsDemo(modifier)
        "icon-buttons" -> IconButtonsDemo(modifier)
        "fab" -> FabDemo(modifier)
        "cards" -> CardsDemo(modifier)
        "chips" -> ChipsDemo(modifier)
        "lists" -> ListsDemo(modifier)
        "tabs" -> TabsDemo(modifier)
        "text-fields" -> TextFieldsDemo(modifier)
        "search" -> SearchDemo(modifier)
        "dialogs" -> DialogsDemo(modifier)
        "bottom-sheets" -> BottomSheetsDemo(modifier)
        "date-pickers" -> DatePickersDemo(modifier)
        "time-pickers" -> TimePickersDemo(modifier)
        "snackbar" -> SnackbarDemo(modifier)
        "carousel" -> CarouselDemo(modifier)
        else -> Text("示例准备中", modifier = modifier)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppBarsDemo(modifier: Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        TopAppBar(
            title = { Text("行程详情") },
            navigationIcon = {
                IconButton(onClick = {}) {
                    Icon(Icons.Outlined.Luggage, contentDescription = "返回")
                }
            },
            actions = {
                IconButton(onClick = {}) {
                    Icon(Icons.Outlined.Search, contentDescription = "搜索")
                }
            },
            windowInsets = WindowInsets(0),
        )
    }
}

@Composable
private fun NavigationBarDemo(modifier: Modifier) {
    var selected by remember { mutableIntStateOf(0) }
    NavigationBar(modifier = modifier, windowInsets = WindowInsets(0)) {
        listOf("首页" to Icons.Outlined.Home, "行程" to Icons.Outlined.Luggage, "发现" to Icons.Outlined.Explore)
            .forEachIndexed { index, (label, icon) ->
                NavigationBarItem(
                    selected = selected == index,
                    onClick = { selected = index },
                    icon = { Icon(icon, contentDescription = null) },
                    label = { Text(label) },
                )
            }
    }
}

@Composable
private fun NavigationRailDemo(modifier: Modifier) {
    var selected by remember { mutableIntStateOf(0) }
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        NavigationRail(windowInsets = WindowInsets(0), modifier = Modifier.height(240.dp)) {
            listOf("首页" to Icons.Outlined.Home, "行程" to Icons.Outlined.Luggage, "发现" to Icons.Outlined.Explore)
                .forEachIndexed { index, (label, icon) ->
                    NavigationRailItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(icon, contentDescription = null) },
                        label = { Text(label) },
                    )
                }
        }
    }
}

@Composable
private fun ButtonsDemo(modifier: Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {}) { Text("主操作") }
            FilledTonalButton(onClick = {}) { Text("次要") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {}) { Text("描边") }
            TextButton(onClick = {}) { Text("文本") }
        }
    }
}

@Composable
private fun IconButtonsDemo(modifier: Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(onClick = {}) { Icon(Icons.Outlined.Search, contentDescription = "搜索") }
        FilledIconButton(onClick = {}) { Icon(Icons.Filled.Add, contentDescription = "添加") }
        FilledTonalIconButton(onClick = {}) { Icon(Icons.Filled.Favorite, contentDescription = "收藏") }
        OutlinedIconButton(onClick = {}) { Icon(Icons.Outlined.Edit, contentDescription = "编辑") }
    }
}

@Composable
private fun FabDemo(modifier: Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        FloatingActionButton(onClick = {}) {
            Icon(Icons.Filled.Add, contentDescription = "新建行程")
        }
        ExtendedFloatingActionButton(
            onClick = {},
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("新建行程") },
        )
    }
}

@Composable
private fun CardsDemo(modifier: Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Text("Elevated card", modifier = Modifier.padding(16.dp))
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            Text("Filled card", modifier = Modifier.padding(16.dp))
        }
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Text("Outlined card", modifier = Modifier.padding(16.dp))
        }
    }
}

@Composable
private fun ChipsDemo(modifier: Modifier) {
    var selected by remember { mutableStateOf(true) }
    LazyRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { AssistChip(onClick = {}, label = { Text("辅助") }) }
        item {
            FilterChip(
                selected = selected,
                onClick = { selected = !selected },
                label = { Text("筛选") },
            )
        }
        item {
            InputChip(
                selected = false,
                onClick = {},
                label = { Text("输入") },
                trailingIcon = { Icon(Icons.Outlined.Delete, contentDescription = "移除", modifier = Modifier.size(18.dp)) },
            )
        }
        item { SuggestionChip(onClick = {}, label = { Text("建议") }) }
    }
}

@Composable
private fun ListsDemo(modifier: Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        ListItem(
            leadingContent = { Icon(Icons.Outlined.Home, contentDescription = null) },
            trailingContent = { Checkbox(checked = true, onCheckedChange = {}) },
        ) {
            Text("单行列表")
        }
        ListItem(
            leadingContent = { Icon(Icons.Outlined.Edit, contentDescription = null) },
            supportingContent = { Text("支持文本说明") },
        ) {
            Text("双行列表")
        }
    }
}

@Composable
private fun TabsDemo(modifier: Modifier) {
    var selected by remember { mutableIntStateOf(0) }
    Column(modifier = modifier.fillMaxWidth()) {
        PrimaryTabRow(selectedTabIndex = selected) {
            listOf("日程", "清单", "备注").forEachIndexed { index, label ->
                Tab(
                    selected = selected == index,
                    onClick = { selected = index },
                    text = { Text(label) },
                )
            }
        }
        Text(
            text = "当前：${listOf("日程", "清单", "备注")[selected]}",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun TextFieldsDemo(modifier: Modifier) {
    val state = rememberTextFieldState()
    var filled by remember { mutableStateOf("") }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            state = state,
            label = { Text("Outlined") },
            placeholder = { Text("输入内容") },
            lineLimits = TextFieldLineLimits.SingleLine,
            modifier = Modifier.fillMaxWidth(),
        )
        TextField(
            value = filled,
            onValueChange = { filled = it },
            label = { Text("Filled") },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SearchDemo(modifier: Modifier) {
    OutlinedTextField(
        value = "",
        onValueChange = {},
        placeholder = { Text("搜索目的地") },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        singleLine = true,
        shape = CircleShape,
        modifier = modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogsDemo(modifier: Modifier) {
    var show by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        FilledTonalButton(onClick = { show = true }) { Text("打开对话框") }
        if (show) {
            AlertDialog(
                onDismissRequest = { show = false },
                title = { Text("删除这条行程？") },
                text = { Text("删除后不可恢复。") },
                confirmButton = {
                    TextButton(onClick = { show = false }) {
                        Text("删除", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { show = false }) { Text("取消") }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomSheetsDemo(modifier: Modifier) {
    var show by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        FilledTonalButton(onClick = { show = true }) { Text("打开底部面板") }
        if (show) {
            ModalBottomSheet(
                onDismissRequest = { show = false },
                // 迁移备注：1.5.0 起 rememberModalBottomSheetState 已弃用，替代为 rememberBottomSheetState（R2）。
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("日程详情", style = MaterialTheme.typography.headlineSmall)
                    Text("清水寺 · 08:00 · 景点")
                    TextButton(onClick = { show = false }) { Text("关闭") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickersDemo(modifier: Modifier) {
    var show by remember { mutableStateOf(false) }
    val state = rememberDatePickerState()
    Column(modifier = modifier) {
        FilledTonalButton(onClick = { show = true }) { Text("选择日期") }
        if (show) {
            DatePickerDialog(
                onDismissRequest = { show = false },
                confirmButton = {
                    TextButton(onClick = { show = false }) { Text("确定") }
                },
                dismissButton = {
                    TextButton(onClick = { show = false }) { Text("取消") }
                },
            ) {
                DatePicker(state = state)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickersDemo(modifier: Modifier) {
    var show by remember { mutableStateOf(false) }
    val state = rememberTimePickerState(initialHour = 9, initialMinute = 0, is24Hour = true)
    Column(modifier = modifier) {
        FilledTonalButton(onClick = { show = true }) { Text("选择时间") }
        if (show) {
            AlertDialog(
                onDismissRequest = { show = false },
                title = { Text("选择时间") },
                text = { TimePicker(state = state) },
                confirmButton = {
                    TextButton(onClick = { show = false }) { Text("确定") }
                },
                dismissButton = {
                    TextButton(onClick = { show = false }) { Text("取消") }
                },
            )
        }
    }
}

@Composable
private fun SnackbarDemo(modifier: Modifier) {
    val hostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    Box(modifier = modifier.fillMaxWidth()) {
        Column {
            FilledTonalButton(
                onClick = {
                    scope.launch { hostState.showSnackbar("已保存到本机") }
                },
            ) {
                Text("显示 Snackbar")
            }
            SnackbarHost(hostState = hostState)
        }
    }
}

@Composable
private fun CarouselDemo(modifier: Modifier) {
    val spacing = LocalSpacing.current
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "官方 Carousel API 在 material3 1.5.0 仍标实验性；这里用 LazyRow 演示同一种横向浏览布局。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(
            modifier = Modifier.padding(top = spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 16.dp),
        ) {
            items(listOf(1, 2, 3), key = { it }) { seed ->
                Card(
                    modifier = Modifier
                        .width(180.dp)
                        .height(110.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                ) {
                    DestinationArt(seed = seed, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
