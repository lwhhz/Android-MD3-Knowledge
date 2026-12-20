package com.androidmd3.voyage.ui.screen.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.androidmd3.voyage.data.DateUtils
import com.androidmd3.voyage.data.model.ItineraryCategory
import com.androidmd3.voyage.data.model.ItineraryItem
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.ui.components.SelectableFilterChip
import com.androidmd3.voyage.ui.theme.LocalSpacing
import java.time.LocalDate

private val TIME_PATTERN = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

// ModalBottomSheet 在 material3 1.5.0 仍需 @ExperimentalMaterial3Api（R1）。
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripAddItemSheet(
    trip: Trip,
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (LocalDate, ItineraryItem) -> Unit,
) {
    val spacing = LocalSpacing.current
    val titleState = rememberTextFieldState()
    val timeState = rememberTextFieldState(initialText = "09:00")
    val noteState = rememberTextFieldState()
    var selectedEpochDay by rememberSaveable { mutableLongStateOf(initialDate.toEpochDay()) }
    var category by rememberSaveable { mutableStateOf(ItineraryCategory.Sight) }
    var attempted by remember { mutableStateOf(false) }

    val selectedDate = LocalDate.ofEpochDay(selectedEpochDay)
    val dayOptions = (trip.days.map { it.date } + initialDate).distinct().sorted()
    val title = titleState.text.toString().trim()
    val time = timeState.text.toString().trim()
    val timeValid = TIME_PATTERN.matches(time)
    val canSave = title.isNotEmpty() && timeValid

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // 迁移备注：material3 1.5.0 起 rememberModalBottomSheetState 已弃用，
        // 替代为 rememberBottomSheetState；当前保留旧重载以维持 skipPartiallyExpanded（R2）。
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(start = spacing.xl, end = spacing.xl, bottom = spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            Text(text = "添加日程", style = MaterialTheme.typography.headlineSmall)

            Text(text = "日期", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                items(dayOptions) { date ->
                    SelectableFilterChip(
                        selected = date == selectedDate,
                        onClick = { selectedEpochDay = date.toEpochDay() },
                        label = DateUtils.formatDate(date),
                    )
                }
            }

            OutlinedTextField(
                state = titleState,
                label = { Text("标题") },
                placeholder = { Text("例如：清水寺") },
                lineLimits = TextFieldLineLimits.SingleLine,
                isError = attempted && title.isEmpty(),
                supportingText = if (attempted && title.isEmpty()) {
                    { Text("标题不能为空") }
                } else {
                    null
                },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                state = timeState,
                label = { Text("时间") },
                placeholder = { Text("HH:mm") },
                lineLimits = TextFieldLineLimits.SingleLine,
                isError = attempted && !timeValid,
                supportingText = if (attempted && !timeValid) {
                    { Text("时间格式应为 HH:mm，例如 09:30") }
                } else {
                    { Text("24 小时制") }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Text(text = "类别", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                items(ItineraryCategory.entries) { option ->
                    SelectableFilterChip(
                        selected = category == option,
                        onClick = { category = option },
                        label = option.label,
                    )
                }
            }

            OutlinedTextField(
                state = noteState,
                label = { Text("备注（可选）") },
                lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 5),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
                Button(
                    onClick = {
                        if (canSave) {
                            onSave(
                                selectedDate,
                                ItineraryItem(
                                    id = "item-${System.currentTimeMillis()}",
                                    time = time,
                                    title = title,
                                    category = category,
                                    note = noteState.text.toString().trim(),
                                ),
                            )
                        } else {
                            attempted = true
                        }
                    },
                ) {
                    Text("保存")
                }
            }
        }
    }
}
