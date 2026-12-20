package com.androidmd3.voyage.ui.screen.spec

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.androidmd3.voyage.ui.components.SelectableFilterChip
import com.androidmd3.voyage.ui.spec.SpecCategory
import com.androidmd3.voyage.ui.spec.SpecCoverage
import com.androidmd3.voyage.ui.spec.SpecEntry
import com.androidmd3.voyage.ui.spec.SpecStatus
import com.androidmd3.voyage.ui.theme.LocalSpacing
import com.androidmd3.voyage.ui.theme.VoyageShapeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecCatalogScreen(
    onOpenSpec: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val viewModel: SpecCatalogViewModel = viewModel { SpecCatalogViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = LocalSpacing.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("组件规范") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "设置")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Text(
                text = "${state.total} 个官方组件 · ${state.deep} 深做 / ${state.brief} 简版 / ${state.listed} 收录",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.sm),
            )

            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                placeholder = { Text("搜索组件，例如「按钮」或「Tabs」") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setQuery("") }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "清空搜索")
                        }
                    }
                },
                singleLine = true,
                shape = VoyageShapeTokens.full,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.lg),
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = spacing.lg, vertical = spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                item(key = "all") {
                    SelectableFilterChip(
                        selected = state.category == null,
                        onClick = { viewModel.setCategory(null) },
                        label = "全部",
                    )
                }
                items(SpecCategory.entries, key = { it.name }) { category ->
                    SelectableFilterChip(
                        selected = state.category == category,
                        onClick = { viewModel.setCategory(category) },
                        label = category.label,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = spacing.xxl),
            ) {
                state.groups.forEach { (category, entries) ->
                    item(key = "header-${category.name}") {
                        Text(
                            text = "${category.label} · ${entries.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(
                                start = spacing.lg,
                                end = spacing.lg,
                                top = spacing.lg,
                                bottom = spacing.xs,
                            ),
                        )
                    }
                    items(entries, key = { it.id }) { entry ->
                        SpecCatalogRow(entry = entry, onClick = { onOpenSpec(entry.id) })
                        HorizontalDivider(modifier = Modifier.padding(horizontal = spacing.lg))
                    }
                }
                if (state.groups.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            text = "没有匹配的组件，换个关键词试试。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(spacing.xl),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecCatalogRow(entry: SpecEntry, onClick: () -> Unit) {
    val spacing = LocalSpacing.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.lg, vertical = spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.xxs),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text(text = entry.nameZh, style = MaterialTheme.typography.titleMedium)
                StatusBadge(entry.status)
            }
            Text(
                text = entry.nameEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = entry.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = coverageLabel(entry.coverage),
                style = MaterialTheme.typography.labelSmall,
                color = when (entry.coverage) {
                    SpecCoverage.Deep -> MaterialTheme.colorScheme.primary
                    SpecCoverage.Brief -> MaterialTheme.colorScheme.tertiary
                    SpecCoverage.Listed -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun StatusBadge(status: SpecStatus) {
    val container = when (status) {
        SpecStatus.Stable -> MaterialTheme.colorScheme.secondaryContainer
        SpecStatus.Expressive -> MaterialTheme.colorScheme.tertiaryContainer
        SpecStatus.NotRecommended -> MaterialTheme.colorScheme.surfaceContainerHighest
        SpecStatus.Deprecated -> MaterialTheme.colorScheme.errorContainer
        SpecStatus.ComposeUnavailable -> MaterialTheme.colorScheme.errorContainer
    }
    Surface(shape = VoyageShapeTokens.full, color = container) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

private fun coverageLabel(coverage: SpecCoverage): String = when (coverage) {
    SpecCoverage.Deep -> "深做 · 活示例 + 规格 + 来源"
    SpecCoverage.Brief -> "简版 · 规格 + 来源"
    SpecCoverage.Listed -> "收录 · 首版未覆盖"
}
