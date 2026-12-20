# 官方资料入口

按问题选择证据。上次核验的版本见[当前快照](../00-Metadata/version-tracking.md#current)。供脚本读取的来源及检查频率见 [sources.yaml](../00-Metadata/sources.yaml)。

| 要确认的问题 | 来源 | 使用时注意 |
|---|---|---|
| 设计规则与组件规格 | [Material Design](https://m3.material.io/) · [Android 设计](https://developer.android.com/design) | 从[站点映射](../00-Metadata/site-map.md)定位对应页面。Figma Kit 从官方资源入口进入 |
| Compose 如何实现 | [Compose 指南](https://developer.android.com/develop/ui/compose) · [Material 3 主题](https://developer.android.com/develop/ui/compose/designsystems/material3) · [Kotlin API](https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary) | 按工程版本查重载与注解 |
| 自适应与无障碍 | [自适应布局](https://developer.android.com/develop/ui/compose/layouts/adaptive) · [无障碍](https://developer.android.com/develop/ui/compose/accessibility) | 结合窗口、输入方式及辅助技术实测 |
| 发布阶段 | [Material 3](https://developer.android.com/jetpack/androidx/releases/compose-material3) · [Compose UI](https://developer.android.com/jetpack/androidx/releases/compose-ui) · [Navigation 3](https://developer.android.com/jetpack/androidx/releases/navigation3) | 发布表确认版本，正文确认具体改动 |
| 依赖约束 | [BOM 指南](https://developer.android.com/develop/ui/compose/bom) · [映射表](https://developer.android.com/develop/ui/compose/bom/bom-mapping) | 必要时查对应 BOM 的 POM，再对照工程实际解析结果 |
| 默认值和内部行为 | [AndroidX Material3 源码](https://github.com/androidx/androidx/tree/androidx-main/compose/material3) | 主分支可用于定位，已发布版本查相应 sources.jar |
| 实际用法 | [Compose Samples](https://github.com/android/compose-samples) · [Now in Android](https://github.com/android/nowinandroid) | 记录参考的提交，示例做法不等于官方要求 |
