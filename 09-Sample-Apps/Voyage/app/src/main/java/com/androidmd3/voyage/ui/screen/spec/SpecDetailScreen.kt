package com.androidmd3.voyage.ui.screen.spec

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.androidmd3.voyage.ui.components.EmptyState
import com.androidmd3.voyage.ui.spec.SpecApiStatus
import com.androidmd3.voyage.ui.spec.SpecCatalog
import com.androidmd3.voyage.ui.spec.SpecCoverage
import com.androidmd3.voyage.ui.spec.SpecEntry
import com.androidmd3.voyage.ui.spec.SpecRow
import com.androidmd3.voyage.ui.spec.SpecSource
import com.androidmd3.voyage.ui.spec.demos.SpecDemo
import com.androidmd3.voyage.ui.theme.LocalSpacing
import com.androidmd3.voyage.ui.theme.VoyageShapeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecDetailScreen(
    specId: String,
    onBack: () -> Unit,
    onOpenRoute: (String) -> Unit,
) {
    val entry = SpecCatalog.byId[specId]
    val spacing = LocalSpacing.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(entry?.nameZh ?: "规范") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { padding ->
        if (entry == null) {
            EmptyState(
                title = "没有这个组件",
                body = "可能是一个失效的链接。",
                actionLabel = "返回目录",
                onAction = onBack,
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.xl),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Text(text = entry.nameZh, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = entry.nameEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    StatusBadge(entry.status)
                    SpecBadge(entry.coverage.label, MaterialTheme.colorScheme.secondaryContainer)
                    if (entry.apiStatus != SpecApiStatus.NotApplicable) {
                        SpecBadge(entry.apiStatus.label, apiStatusContainer(entry))
                    }
                }
                Text(text = entry.summary, style = MaterialTheme.typography.bodyLarge)
            }

            if (entry.coverage == SpecCoverage.Deep && entry.demoKey != null) {
                Section("可交互示例") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SpecDemo(
                            key = entry.demoKey,
                            modifier = Modifier.padding(spacing.lg),
                        )
                    }
                }
            }

            if (entry.specs.isNotEmpty()) {
                Section("关键规格") {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        entry.specs.forEachIndexed { index, row ->
                            SpecTableRow(row)
                            if (index != entry.specs.lastIndex) {
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }

            if (entry.dos.isNotEmpty() || entry.donts.isNotEmpty()) {
                Section("用法") {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                        if (entry.dos.isNotEmpty()) {
                            AdviceCard(
                                title = "推荐",
                                items = entry.dos,
                                icon = Icons.Outlined.Check,
                                container = MaterialTheme.colorScheme.secondaryContainer,
                                content = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        if (entry.donts.isNotEmpty()) {
                            AdviceCard(
                                title = "避免",
                                items = entry.donts,
                                icon = Icons.Outlined.Close,
                                container = MaterialTheme.colorScheme.errorContainer,
                                content = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }
            }

            if (entry.a11y.isNotEmpty()) {
                Section("无障碍") {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        entry.a11y.forEach { item ->
                            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                                Icon(
                                    imageVector = Icons.Outlined.Accessibility,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                                Text(text = item, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            if (entry.usedInRoute != null) {
                FilledTonalButton(onClick = { onOpenRoute(entry.usedInRoute) }) {
                    Text("在范例中查看：${entry.usedInLabel.orEmpty()}")
                }
            }

            if (entry.coverage == SpecCoverage.Listed) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "首版只收录条目：给出定位、状态与官方链接，未做活示例。后续可补规格表与演示。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(spacing.lg),
                    )
                }
            }

            Section("来源") {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    entry.sources.forEach { source -> SourceRow(source) }
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    val spacing = LocalSpacing.current
    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        content()
    }
}

@Composable
private fun SpecTableRow(row: SpecRow) {
    val spacing = LocalSpacing.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.xxs),
    ) {
        Text(
            text = row.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = row.design, style = MaterialTheme.typography.bodyLarge)
        if (row.compose != null) {
            Text(
                text = "Compose：${row.compose}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun AdviceCard(
    title: String,
    items: List<String>,
    icon: ImageVector,
    container: Color,
    content: Color,
) {
    val spacing = LocalSpacing.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = container,
        contentColor = content,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            items.forEach { item ->
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    Text(text = item, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun SourceRow(source: SpecSource) {
    val uriHandler = LocalUriHandler.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = source.title, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "核验日期：${source.checkedDate}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = { uriHandler.openUri(source.url) }) {
            Icon(Icons.Outlined.Link, contentDescription = null)
            Text("打开", modifier = Modifier.padding(start = 4.dp))
        }
    }
}

@Composable
private fun SpecBadge(text: String, container: Color) {
    Surface(shape = VoyageShapeTokens.full, color = container) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun apiStatusContainer(entry: SpecEntry): Color = when (entry.apiStatus) {
    SpecApiStatus.Stable -> MaterialTheme.colorScheme.secondaryContainer
    SpecApiStatus.Experimental, SpecApiStatus.ExperimentalExpressive -> MaterialTheme.colorScheme.tertiaryContainer
    SpecApiStatus.NotApplicable -> MaterialTheme.colorScheme.surfaceContainerHighest
}
