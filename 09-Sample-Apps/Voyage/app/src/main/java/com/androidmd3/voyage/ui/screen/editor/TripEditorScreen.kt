package com.androidmd3.voyage.ui.screen.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.androidmd3.voyage.data.DateUtils
import com.androidmd3.voyage.data.ServiceLocator
import com.androidmd3.voyage.ui.theme.LocalSpacing
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

// DatePickerDialog / DateRangePicker / ExposedDropdownMenuBox 仍需实验性 opt-in（R1）。
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripEditorScreen(
    tripId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: TripEditorViewModel = viewModel {
        TripEditorViewModel(ServiceLocator.trips(context), tripId)
    }
    val form by viewModel.form.collectAsStateWithLifecycle()
    val spacing = LocalSpacing.current
    val isDirty = form != viewModel.initialForm

    var showDatePicker by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(false) }
    var destinationMenuOpen by remember { mutableStateOf(false) }

    val destination = viewModel.destinations.firstOrNull { it.id == form.destinationId }
    val dayCount = DateUtils.dateRange(form.startDate, form.endDate).size

    BackHandler(enabled = isDirty) { showDiscardDialog = true }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "编辑行程" else "新建行程") },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (isDirty) showDiscardDialog = true else onBack()
                        },
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            Text(text = "基本信息", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = form.title,
                onValueChange = viewModel::setTitle,
                label = { Text("行程名称") },
                placeholder = { Text("例如：京都赏枫五日") },
                singleLine = true,
                isError = attempted && viewModel.titleError,
                supportingText = if (attempted && viewModel.titleError) {
                    { Text("给行程起个名字") }
                } else {
                    null
                },
                modifier = Modifier.fillMaxWidth(),
            )

            ExposedDropdownMenuBox(
                expanded = destinationMenuOpen,
                onExpandedChange = { destinationMenuOpen = !destinationMenuOpen },
            ) {
                OutlinedTextField(
                    value = destination?.let { "${it.name} · ${it.region}" }.orEmpty(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("目的地") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = destinationMenuOpen)
                    },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                )
                ExposedDropdownMenu(
                    expanded = destinationMenuOpen,
                    onDismissRequest = { destinationMenuOpen = false },
                ) {
                    viewModel.destinations.forEach { option ->
                        DropdownMenuItem(
                            text = { Text("${option.name} · ${option.region}") },
                            onClick = {
                                viewModel.setDestination(option.id)
                                destinationMenuOpen = false
                            },
                        )
                    }
                }
            }

            Text(text = "日期", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
                Text(
                    text = DateUtils.formatRange(form.startDate, form.endDate),
                    modifier = Modifier.padding(start = spacing.sm),
                )
            }
            Text(
                text = "共 $dayCount 天",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(text = "同行人数", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.setTravelers(form.travelers - 1) },
                    enabled = form.travelers > 1,
                ) {
                    Icon(Icons.Outlined.Remove, contentDescription = "减少一位同行者")
                }
                Text(
                    text = "${form.travelers} 人",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = spacing.lg),
                )
                IconButton(
                    onClick = { viewModel.setTravelers(form.travelers + 1) },
                    enabled = form.travelers < 12,
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "增加一位同行者")
                }
            }

            OutlinedTextField(
                value = form.notes,
                onValueChange = viewModel::setNotes,
                label = { Text("备注（可选）") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = {
                    attempted = true
                    if (viewModel.save()) onSaved()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("保存行程")
            }
        }
    }

    if (showDatePicker) {
        val dateRangeState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = form.startDate.toUtcMillis(),
            initialSelectedEndDateMillis = form.endDate.toUtcMillis(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val start = dateRangeState.selectedStartDateMillis?.toLocalDate()
                        val end = dateRangeState.selectedEndDateMillis?.toLocalDate()
                        if (start != null) {
                            viewModel.setDates(start, end ?: start)
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("取消")
                }
            },
        ) {
            DateRangePicker(
                state = dateRangeState,
                // 默认 headline 会把「2026年12月17日 – 12月20日」在 360dp 对话框里折成多行；
                // 这里用一句短标题，具体日期在表单按钮上展示（D5 边界验证发现）。
                headline = { Text("选择开始与结束日期") },
                modifier = Modifier.height(500.dp),
            )
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("放弃修改？") },
            text = { Text("未保存的内容会丢失。") },
            confirmButton = {
                TextButton(onClick = onBack) {
                    Text("放弃", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("继续编辑")
                }
            },
        )
    }
}

private fun LocalDate.toUtcMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
