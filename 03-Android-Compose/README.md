# Android Compose Implementation

主入口：https://developer.android.com/develop/ui/compose
Material 3：https://developer.android.com/develop/ui/compose/designsystems/material3
Release notes：https://developer.android.com/jetpack/androidx/releases/compose-material3

先看[目标项目的依赖](../07-Development-Rules/compose-coding-rules.md)，再用[当前快照](../00-Metadata/version-tracking.md#current)核对可选版本。迁移记录描述指定版本的行为，预发布变化单列在[12 月 16 日更新](compose-1-13.md#dec16)。

## 页面

| 文件 | 主题 |
|---|---|
| [material-theme.md](material-theme.md) | `MaterialTheme` / 动态色 / 形状 / 主题落地 |
| [color-scheme.md](color-scheme.md) | 配色方案与角色映射 |
| [typography.md](typography.md) | 字阶、行高、字体 |
| [navigation.md](navigation.md) | Navigation Compose 示例与 Navigation 3 选型 |
| [animations.md](animations.md) | 弹簧与转场 |
| [window-insets.md](window-insets.md) | edge-to-edge、IME、系统栏 |
| [adaptive-layout.md](adaptive-layout.md) | 断点、导航和多窗格适配 |
| [components-api.md](components-api.md) | 组件 API 对照 |
| [platforms.md](platforms.md) | 平台差异 |
| [compose-1-13.md](compose-1-13.md) | **Compose 1.13 / Material3 1.5.0 迁移**（2026-11-22 新增） |
| [a2ui.md](a2ui.md) | **A2UI：Agent-to-UI 渲染**（2026-11-22 新增，Alpha） |
| [implementation-deltas.md](implementation-deltas.md) | **设计值 vs Compose 实现差异清单**（2026-11-22 新增） |
