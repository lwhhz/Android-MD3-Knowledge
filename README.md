# Android MD3 Knowledge Base

面向 Android 原生应用的 Material Design 3 笔记库：规范怎么定、Compose 怎么实现、现在到哪一版。
内容是个人整理的，**不是 Google 官方发布的资料包**；每条结论都标了来源与核验日期，方便你自己复核。

## 能解决什么问题

写 Android 界面，难点通常不是语法，而是"凭感觉"：

- 这个组件究竟多高？圆角有几档？
- 这段文字该用哪个颜色角色？
- 这个 API 现在还标着实验性吗？版本号该写多少？

本库对每个问题给可追溯的答案：官方链接 + 核验日期 + 适用版本。查不到的地方会明确写「⚠️ 推断」或「待人工确认」，不会编一个数字。

## 目录一览

| 目录 | 篇数 | 内容 |
|---|---|---|
| `00-Metadata/` | — | 来源索引、版本快照、术语表、官方站点 385 页的覆盖映射与文本基线 |
| `01-Foundations/` | 16 | 色彩、字体、形状、层级、动效、间距、图标、布局、交互状态、内容设计、无障碍、令牌、设计原则、手表、XR、桌面 |
| `02-Components/` | 35 | 官方 37 个组件逐个说明，含 Expressive 新增件（Split Button、FAB Menu、Loading Indicator、Button Group、Scroll Fields） |
| `03-Android-Compose/` | 11 | 实现指南：主题、字阶、组件 API、窗口 insets、自适应、动画、Compose 1.13 迁移、A2UI |
| `04-Official-Samples/` | — | 官方示例仓库的 pinned commit 与结构索引（不镜像源码） |
| `05-Design-Tokens/` | — | 字阶、形状、动效令牌的数值；颜色只存语义角色 |
| `06-Figma-Resources/` | — | 官方 specs 测量图 19 张 |
| `07-Development-Rules/` | 3 | 决策规则、编码规则、评审清单 |
| `08-Original-Sources/` | — | 官方链接汇总 |

## 从哪里开始

| 你要做的事 | 先看 |
|---|---|
| 做一个新界面 | `07-Development-Rules/android-ui-rules.md` → `01-Foundations/design-principles.md` |
| 写 Compose 代码 | `07-Development-Rules/compose-coding-rules.md` → `03-Android-Compose/components-api.md` |
| 评审一个界面 | `07-Development-Rules/ui-review-checklist.md` |
| 定主题配色 | `01-Foundations/color-system.md` → `03-Android-Compose/color-scheme.md` |
| 处理键盘 / 系统栏 | `03-Android-Compose/window-insets.md` |
| 适配平板 / 折叠屏 | `03-Android-Compose/adaptive-layout.md` → `01-Foundations/layout.md` |
| 定间距 / 字号 | `01-Foundations/spacing.md` → `01-Foundations/typography.md` |
| 写文案 / 通知文本 | `01-Foundations/content-design.md` |
| 处理 hover / 按下 / 禁用 | `01-Foundations/interaction-states.md` |
| 表盘 / XR 形态 | `01-Foundations/watches.md` / `01-Foundations/xr.md` |
| 查版本号 / API 状态 | `00-Metadata/version-tracking.md` → `00-Metadata/sources.yaml` |
| 核对设计值与 Compose 实现值 | `03-Android-Compose/implementation-deltas.md` |

三条建议：

1. **别跳层**。先看 `07-Development-Rules/` 的规则，再进 `01/`/`02/` 查具体规范，最后落到 `03/` 的实现。
2. **要数值看令牌**。字号、圆角、动效曲线在 `05-Design-Tokens/` 有确切值，不要在组件页里反推。
3. **要版本看追踪页**。`00-Metadata/version-tracking.md` 记录了每次核验的日期、来源和结论，比任何一篇正文都新。

## 当前版本（2026-12-07 核验）

| 对象 | 版本 | 状态 |
|---|---|---|
| Compose 核心（ui / foundation / runtime / animation） | 1.13.1 | Stable（2026-12-02） |
| `androidx.compose.material3` | 1.5.0 / 1.6.0-alpha02 | Stable / Alpha |
| `compose-bom` | 2026.12.00 | Stable 线（material3 1.5.0 + Compose 1.13.1） |
| Wear Compose | 1.7.2 / 1.8.0-alpha05 | Stable / Alpha |
| Jetpack XR Compose | 1.0.0-rc01 | RC |

版本号只从官方 release notes 与 Google Maven 取，不猜。完整快照与构建要求见 `00-Metadata/version-tracking.md`。

## 来源与可信度

- 设计规范以 [Material Design 官网](https://m3.material.io/) 为准；官网是 Angular 应用，正文需 JS 渲染，本库用 headless Chrome 抓取后人工对照。
- Android API、依赖版本、弃用状态以 Android Developers 与 AndroidX Release Notes 为准。
- 官方示例项目是实现参考，不等于最新规范。
- 周报、博客转述这类次级来源只用来定位变更，不作结论依据。
- 本库不镜像官网全文，覆盖范围见 `00-Metadata/site-map.md`（385 页）；复核记录见 `00-Metadata/site-changes-2026-11-22.md` 与 `00-Metadata/site-baseline-2026-12-01/`。

## 给 AI 助手用

把 `AI-INSTRUCTIONS.md` 作为项目指令/系统提示即可：里面有来源优先级、实现前检查项、设计规则与"不要臆造版本号"的约束。
README 是给人看的；AI 需要的行为约束都在那一份文件里。

## 维护者笔记

- **更新流程**：改完内容后记 `CHANGELOG.md`，并在 `00-Metadata/version-tracking.md` 补一行核验记录（日期 / 来源 / 版本 / 变化 / 处理）。
- **推送**：远端有 GitHub Action 会直推 `04-Official-Samples/` 索引，直接 push 会被拒。用 `tools/push.sh`（推荐，自动探测可用入口 IP 并先 rebase），或手动 `git fetch && git rebase origin/main`。
- **本机环境坑**：GitHub 域名 DNS 污染、`gradlew` 在中文路径下失效——两条的成因与绕过命令记在 `00-Metadata/version-tracking.md` 的「其它本机环境坑」。
- **接入云端 AI**：见 `接入教程.md`。

## 许可与免责

个人整理的笔记，非官方资料。引用前请回到官方页面复核；转述造成的偏差由使用者自行承担。
