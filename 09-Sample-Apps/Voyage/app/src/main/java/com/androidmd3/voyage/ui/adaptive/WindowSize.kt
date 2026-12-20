package com.androidmd3.voyage.ui.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

/**
 * 五个断点，左闭右开（01-Foundations/layout.md / 03-Android-Compose/adaptive-layout.md）：
 * Compact <600 / Medium 600–839 / Expanded 840–1199 / Large 1200–1599 / Extra-large ≥1600。
 *
 * 只判断窗口宽度，不判断设备型号（D3）。全部收敛在这一个文件，
 * 若后续改用 material3-adaptive 的 WindowSizeClass，只需替换这里。
 */
enum class WidthClass {
    Compact,
    Medium,
    Expanded,
    Large,
    ExtraLarge;

    val isAtLeastMedium: Boolean get() = this != Compact
    val isAtLeastExpanded: Boolean get() = this == Expanded || this == Large || this == ExtraLarge
}

@Composable
fun rememberWidthClass(): WidthClass {
    val density = LocalDensity.current
    val widthPx = LocalWindowInfo.current.containerSize.width
    val width = with(density) { widthPx.toDp() }
    return when {
        width < 600.dp -> WidthClass.Compact
        width < 840.dp -> WidthClass.Medium
        width < 1200.dp -> WidthClass.Expanded
        width < 1600.dp -> WidthClass.Large
        else -> WidthClass.ExtraLarge
    }
}
