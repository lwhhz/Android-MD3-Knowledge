package com.androidmd3.voyage.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import com.androidmd3.voyage.data.ThemeMode

/**
 * 应用主题：全局唯一入口（compose-coding-rules.md C1）。
 *
 * 颜色三条路径（D2）：
 * 1. 动态取色开启且 API 31+ → dynamicLight/DarkColorScheme
 * 2. 浅色 → lightColorScheme()（官方 baseline，不手写十六进制）
 * 3. 深色 → darkColorScheme()
 *
 * 刻意不用 MaterialExpressiveTheme：本 App 的规范页要展示组件的真实默认值。
 * Expressive 组件按需显式使用，动效方案可切换。
 */
@Composable
fun VoyageTheme(
    themeMode: ThemeMode = ThemeMode.System,
    dynamicColor: Boolean = true,
    expressiveMotion: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val context = LocalContext.current
    val colorScheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)

        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = VoyageShapes,
        typography = Typography(),
        motionScheme = if (expressiveMotion) MotionScheme.expressive() else MotionScheme.standard(),
    ) {
        CompositionLocalProvider(LocalSpacing provides Spacing()) {
            content()
        }
    }
}
