package com.androidmd3.prism.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * 品牌色回退（fallback）。
 *
 * 为什么需要：知识库 07-Development-Rules/android-ui-rules.md D2 要求
 * 「Dynamic color 必须有 fallback」——API 31 以下或用户关闭主题色时，界面仍要完整可用。
 *
 * 这些常量只在主题层出现；组件层仍然只使用语义角色（C1）。
 */
private val PrismPrimaryLight = Color(0xFF6650A4)
private val PrismOnPrimaryLight = Color(0xFFFFFFFF)
private val PrismPrimaryContainerLight = Color(0xFFEADDFF)
private val PrismOnPrimaryContainerLight = Color(0xFF21005D)
private val PrismSecondaryContainerLight = Color(0xFFE8DEF8)
private val PrismOnSecondaryContainerLight = Color(0xFF1D192B)
private val PrismTertiaryContainerLight = Color(0xFFFFD8E4)
private val PrismOnTertiaryContainerLight = Color(0xFF31111D)
private val PrismSurfaceLight = Color(0xFFFFFBFE)
private val PrismOnSurfaceLight = Color(0xFF1C1B1F)
private val PrismSurfaceVariantLight = Color(0xFFE7E0EC)
private val PrismOnSurfaceVariantLight = Color(0xFF49454F)
private val PrismOutlineLight = Color(0xFF79747E)

private val PrismPrimaryDark = Color(0xFFD0BCFF)
private val PrismOnPrimaryDark = Color(0xFF381E72)
private val PrismPrimaryContainerDark = Color(0xFF4F378B)
private val PrismOnPrimaryContainerDark = Color(0xFFEADDFF)
private val PrismSecondaryContainerDark = Color(0xFF4A4458)
private val PrismOnSecondaryContainerDark = Color(0xFFE8DEF8)
private val PrismTertiaryContainerDark = Color(0xFF633B48)
private val PrismOnTertiaryContainerDark = Color(0xFFFFD8E4)
private val PrismSurfaceDark = Color(0xFF141218)
private val PrismOnSurfaceDark = Color(0xFFE6E1E5)
private val PrismSurfaceVariantDark = Color(0xFF49454F)
private val PrismOnSurfaceVariantDark = Color(0xFFCAC4D0)
private val PrismOutlineDark = Color(0xFF938F99)

/**
 * 深色回退配色。
 *
 * 事实说明（源码实证，2026-11-23）：material3 1.5.0 **只提供** `expressiveLightColorScheme()`，
 * 不存在 `expressiveDarkColorScheme()`（material3-android-1.5.0-sources.jar 的 ColorScheme.kt 全量搜索无此符号）。
 * 因此深色走 darkColorScheme 的语义角色，再按 expressive 浅色的思路对齐 container 层级。
 */
internal fun prismLightFallback() = lightColorScheme(
    primary = PrismPrimaryLight,
    onPrimary = PrismOnPrimaryLight,
    primaryContainer = PrismPrimaryContainerLight,
    onPrimaryContainer = PrismOnPrimaryContainerLight,
    secondaryContainer = PrismSecondaryContainerLight,
    onSecondaryContainer = PrismOnSecondaryContainerLight,
    tertiaryContainer = PrismTertiaryContainerLight,
    onTertiaryContainer = PrismOnTertiaryContainerLight,
    surface = PrismSurfaceLight,
    onSurface = PrismOnSurfaceLight,
    surfaceVariant = PrismSurfaceVariantLight,
    onSurfaceVariant = PrismOnSurfaceVariantLight,
    outline = PrismOutlineLight,
)

internal fun prismDarkFallback() = darkColorScheme(
    primary = PrismPrimaryDark,
    onPrimary = PrismOnPrimaryDark,
    primaryContainer = PrismPrimaryContainerDark,
    onPrimaryContainer = PrismOnPrimaryContainerDark,
    secondaryContainer = PrismSecondaryContainerDark,
    onSecondaryContainer = PrismOnSecondaryContainerDark,
    tertiaryContainer = PrismTertiaryContainerDark,
    onTertiaryContainer = PrismOnTertiaryContainerDark,
    surface = PrismSurfaceDark,
    onSurface = PrismOnSurfaceDark,
    surfaceVariant = PrismSurfaceVariantDark,
    onSurfaceVariant = PrismOnSurfaceVariantDark,
    outline = PrismOutlineDark,
)
