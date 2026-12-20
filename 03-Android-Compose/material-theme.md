# MaterialTheme 主题

- 官方指南：https://developer.android.com/develop/ui/compose/designsystems/material3
- 核验日期：2026-11-14 ｜ 版本相关：material3 1.5.0 线新增 expressive 主题入口，见文末

## 单一入口原则

应用层统一配置主题。单个组件改色优先使用 `Surface` 或组件的 `colors` 参数。确需局部主题时限定作用域，检查子树继承的颜色、形状与字阶。

```kotlin
// ui/theme/Theme.kt
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
```

应用入口：

```kotlin
setContent {
    AppTheme {
        AppNavHost()
    }
}
```

## 三个系统各自的入口

| 系统 | 主题属性 | 自定义方式 |
|---|---|---|
| 颜色 | `MaterialTheme.colorScheme` | `lightColorScheme(...)` / `darkColorScheme(...)` 或 Theme Builder 导出 |
| 字体 | `MaterialTheme.typography` | `Typography(...)` 逐档覆盖 |
| 形状 | `MaterialTheme.shapes` | [Shapes 映射](../01-Foundations/shape-system.md)，1.5.0 可配置八档 |

组件读取时一律走 `MaterialTheme.xxx`，不写死值。

## 自定义令牌用 CompositionLocal

M3 没有覆盖到的品牌级令牌（间距、自定义语义色），用 `CompositionLocal` 提供，不要做成全局单例：

```kotlin
data class Spacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }
```

在 `AppTheme` 里 `CompositionLocalProvider(LocalSpacing provides Spacing()) { content() }`。

用 `staticCompositionLocalOf` 是因为间距不会中途变化——一旦变化会触发整棵子树重组，所以只在真的需要动态变化时才改用 `compositionLocalOf`。

## Preview 也要包主题

```kotlin
@Preview(name = "浅色", showBackground = true)
@Preview(name = "深色", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ButtonPreview() {
    AppTheme(dynamicColor = false) {
        Surface { /* 组件 */ }
    }
}
```

Preview 里**不要**开 dynamic color（Studio 预览环境的系统色不可控），固定用 `LightColorScheme` / `DarkColorScheme`。

## 常见错误

1. 在局部主题内重置未打算覆盖的属性，导致局部颜色与全局不一致。
2. 只在 `MainActivity` 里 `setContent` 时算一次主题颜色，配置变更后不更新——用 `isSystemInDarkTheme()` 而不是读一次系统状态。
3. 主题参数写成全局 `var`，Compose 观察不到变化。
4. 没有在主题内通过 `Surface`、`Scaffold` 或显式背景绘制目标表面色。
5. Preview 不包主题，渲染出来的颜色和真机不一致。

## Expressive 主题（1.5.0 线）

```kotlin
MaterialExpressiveTheme(
    colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else expressiveLightColorScheme(),
    typography = AppTypography,
    shapes = AppShapes
) { AppContent() }
```

2026-12-20 核对 1.5.0 和 1.6.0-alpha03 的 `ColorScheme.kt` 与 `MaterialTheme.kt`。首次进入 `MaterialExpressiveTheme` 且省略配色时采用 `expressiveLightColorScheme()`。深色时显式传入已验证的深色方案。这里用 `darkColorScheme()` 作为示例，应用内也可复用品牌方案。回归动效、字阶和组件状态，见 [Expressive 组件](../02-Components/expressive-components.md)。

## 检查项

- [ ] 主题入口明确，局部覆盖范围可解释
- [ ] 在主题内绘制背景或表面色
- [ ] 已验证浅色和深色，启用动态色的项目也已验证回退
- [ ] Preview 包了主题，且覆盖深浅色
- [ ] 组件内无裸色值、裸字号、裸圆角
