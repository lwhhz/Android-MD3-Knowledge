package com.androidmd3.voyage.ui.screen.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.ui.theme.LocalSpacing

@Composable
fun TripNotesTab(
    trip: Trip,
    onSave: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    var notes by rememberSaveable(trip.id) { mutableStateOf(trip.notes) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("行程备注") },
            placeholder = { Text("写点只有自己看得懂的提醒…") },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "只保存在本机示例数据里",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            FilledTonalButton(
                onClick = { onSave(notes) },
                enabled = notes != trip.notes,
            ) {
                Text("保存备注")
            }
        }
    }
}
