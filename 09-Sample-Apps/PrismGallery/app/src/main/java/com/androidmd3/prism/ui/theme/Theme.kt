package com.androidmd3.prism.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * 应用主题。
 *
 * 决策链（都可在设置页里改）：
 * 1. 动态取色开启且 API 31+ → dynamicLight/DarkColorScheme（既跟随系统，也天然满足 D2 的回退要求）
 * 2. 浅色 → expressiveLightColorScheme()（官方 expressive 主题入口，material3 1.5.0）
 * 3. 深色 → prismDarkFallback()（官方未提供 expressiveDarkColorScheme，见 Color.kt 注释）
 *
 * 动效：默认 MotionScheme.expressive()，可在设置页切回 standard()。
 * 依据 knowledge-base/02-Components/expressive-components.md「接入方式」。
 */
@Composable
fun PrismTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    expressiveMotion: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)

        darkTheme -> prismDarkFallback()
        else -> expressiveLightColorScheme()
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = if (expressiveMotion) MotionScheme.expressive() else MotionScheme.standard(),
        shapes = PrismShapes,
        content = content,
    )
}
