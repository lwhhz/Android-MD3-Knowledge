# Android MD3 Knowledge Base

面向 Android 原生应用的中文 Material Design 3 知识库。按任务查设计规范、Jetpack Compose 实现和版本依据，也可以让 AI 用同一套资料写页面、查 API、做评审。

[接入 AI](接入教程.md) · [AI 指令](AI-INSTRUCTIONS.md) · [注意事项](注意事项.md) · [版本快照](00-Metadata/version-tracking.md#current) · [更新记录](CHANGELOG.md)

## 从一个问题开始

| 你想做什么 | 第一步 | 接着看 |
|---|---|---|
| 设计一个新页面 | [界面决策规则](07-Development-Rules/android-ui-rules.md) | [设计原则](01-Foundations/design-principles.md) → [组件选型](02-Components/README.md) |
| 用 Compose 实现 | [编码规则](07-Development-Rules/compose-coding-rules.md) | [组件 API](03-Android-Compose/components-api.md) → [主题](03-Android-Compose/material-theme.md) |
| 审查截图或代码 | [评审清单](07-Development-Rules/ui-review-checklist.md) | [无障碍](01-Foundations/accessibility.md) · [交互状态](01-Foundations/interaction-states.md) |
| 定配色、字号、圆角、间距 | [颜色角色](01-Foundations/color-system.md) · [字阶](01-Foundations/typography.md) | [形状](01-Foundations/shape-system.md) · [间距](01-Foundations/spacing.md) · [令牌](05-Design-Tokens/README.md) |
| 从 Figma 还原页面 | [设计稿到 Compose](06-Figma-Resources/figma-to-compose.md) | [实现差异](03-Android-Compose/implementation-deltas.md) · [视觉回归](03-Android-Compose/ui-testing.md) |
| 做表单或自定义控件 | [状态式输入](03-Android-Compose/text-input.md) · [自定义组件](03-Android-Compose/custom-components.md) | [自动化测试](03-Android-Compose/ui-testing.md) |
| 排查列表卡顿 | [性能与测量](03-Android-Compose/performance.md) | [编码规则](07-Development-Rules/compose-coding-rules.md) |
| 处理键盘、系统栏和返回 | [窗口边衬与 IME](03-Android-Compose/window-insets.md) | [Navigation 2](03-Android-Compose/navigation.md) · [Navigation 3](03-Android-Compose/navigation3.md) |
| 适配平板或折叠屏 | [布局断点](01-Foundations/layout.md) | [Compose 自适应](03-Android-Compose/adaptive-layout.md) |
| 选用 Expressive | [表现力组件](02-Components/expressive-components.md) | [动效](01-Foundations/motion.md) · [动画实现](03-Android-Compose/animations.md) |
| 查文案、手表或 XR | [内容设计](01-Foundations/content-design.md) | [手表](01-Foundations/watches.md) · [XR](01-Foundations/xr.md) |
| 确认依赖、弃用或实验状态 | [当前快照](00-Metadata/version-tracking.md#current) | [一手来源](00-Metadata/sources.yaml) · [迁移记录](03-Android-Compose/compose-1-13.md) |

**例子：为什么图标加文字的标签页比设计稿高？** 先看 [Tabs 规格](02-Components/tabs.md)，再查[设计值与 Compose 实现差异](03-Android-Compose/implementation-deltas.md)。该次核验的设计值是 64dp，指定版本的 Compose 实现是 72dp。还原截图前应确认项目依赖和具体变体，避免直接锁死高度。

## 给 AI 使用

将 [AI-INSTRUCTIONS.md](AI-INSTRUCTIONS.md) 放进项目指令或让本地助手先读取。另行提供相关笔记和目标工程，不要假设助手能访问整个仓库。[接入教程](接入教程.md)列出了最少需要的文件和验证方法。

> 请按知识库评审这张设置页截图。先列出有证据的问题和改法，再列需要代码或真机才能验证的项目。区分官方要求与项目建议，附依据，不改文件。

## 参考实现

- **背景模糊**：[Mist · 雾镜](09-Sample-Apps/Mist/README.md) 用 `Modifier.backdropBlur` 演示均匀模糊、渐变模糊和磨砂颗粒。[下载 APK 与独立源码](https://github.com/lwhhz/Android-MD3-Knowledge/releases/tag/sample-mist-v1.0.0)

- **Android**：[Voyage](09-Sample-Apps/Voyage/README.md) 展示旅行流程与 37 项组件目录，运行后可看「规范」页。[PrismGallery](09-Sample-Apps/PrismGallery/README.md) 展示设备媒体、授权和全屏浏览。
- **网页**：[ExpressiveJournal](09-Sample-Apps/ExpressiveJournal/README.md) 展示多页阅读体验，[Offbeat](09-Sample-Apps/Offbeat/README.md) 展示演出筛选和票务交互。网页用于观察设计，Android 行为另查 Compose 文档。

[本库示例选型](09-Sample-Apps/README.md)与 [Google 官方示例索引](04-Official-Samples/README.md)分开维护。后者记录上游提交和路径，未镜像源码。

## 资料索引

| 目录 | 内容 |
|---|---|
| [00 · 元数据](00-Metadata/) | [版本记录](00-Metadata/version-tracking.md)、[站点映射](00-Metadata/site-map.md)、[术语表](00-Metadata/glossary.md)、[博客索引](00-Metadata/blog-index.md) |
| [01 · 基础规范](01-Foundations/README.md) | 颜色、字体、形状、布局、交互、内容与平台 |
| [02 · 组件](02-Components/README.md) | 选型、尺寸、状态、实现与可访问性 |
| [03 · Android Compose](03-Android-Compose/README.md) | 主题、API、导航、适配、迁移和实现差异 |
| [04 · 官方示例](04-Official-Samples/README.md) | 上游版本、目录和关键文件 |
| [05 · 设计令牌](05-Design-Tokens/README.md) | 颜色角色、字阶、形状、动效及核验范围 |
| [06 · 设计资源](06-Figma-Resources/README.md) | Figma 到 Compose、官方测量图和资源出处 |
| [07 · 开发规则](07-Development-Rules/) | 设计决策、编码约定与评审清单 |
| [08 · 原始来源](08-Original-Sources/official-links.md) | 官方链接 |
| [09 · 示例应用](09-Sample-Apps/README.md) | 本库维护的 Android 和网页示例 |

## 如何判断结论是否适用

这是个人整理的非官方资料。设计问题回查 [Material Design](https://m3.material.io/)，Android 行为查 [Android Developers](https://developer.android.com/develop/ui/compose)，依赖和 API 状态复核对应版本的发布说明与源码。历史核验有日期和适用范围。「推断」和「待确认」不能当作官方定论。

维护时按[核验与更新步骤](注意事项.md#maintenance)记录变更。引用或分发前请复核原始来源及其许可。
