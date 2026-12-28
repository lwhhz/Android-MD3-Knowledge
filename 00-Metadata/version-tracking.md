# 版本追踪

<a id="current"></a>
## 当前快照（2026-12-27 部分复核）

[AndroidX 发布表](https://developer.android.com/jetpack/androidx/versions)中下列渠道与 12 月 20 日记录一致。各列独立，破折号表示发布表未列出对应渠道。版本号不能单独证明某个 API 已稳定，项目实际解析结果仍需在工程内确认。

| 库与核验来源 | Stable | RC | Beta | Alpha |
|---|---|---|---|---|
| [Compose Material 3](https://developer.android.com/jetpack/androidx/releases/compose-material3) | 1.5.0 | — | — | 1.6.0-alpha03 |
| [UI](https://developer.android.com/jetpack/androidx/releases/compose-ui) / [Foundation](https://developer.android.com/jetpack/androidx/releases/compose-foundation) / [Runtime](https://developer.android.com/jetpack/androidx/releases/compose-runtime) / [Animation](https://developer.android.com/jetpack/androidx/releases/compose-animation) | 1.13.1 | — | — | 1.14.0-alpha03 |
| [Navigation 3](https://developer.android.com/jetpack/androidx/releases/navigation3) | 1.2.2 | — | — | 1.3.0-alpha07 |
| [Material 3 Adaptive](https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive) | 1.3.0 | — | — | 1.4.0-alpha03 |
| [Wear Compose](https://developer.android.com/jetpack/androidx/releases/wear-compose) | 1.7.2 | — | 1.8.0-beta01 | — |
| [Jetpack XR Compose](https://developer.android.com/jetpack/androidx/releases/xr-compose) | — | 1.0.0-rc02 | — | 1.1.0-alpha01 |
| [XR Compose Material 3](https://developer.android.com/jetpack/androidx/releases/xr-compose-material3) | — | — | — | 1.0.0-alpha18 |

### BOM 约束与例外

12 月 27 日核对[稳定 BOM 指南](https://developer.android.com/develop/ui/compose/bom)和[官方映射](https://developer.android.com/develop/ui/compose/bom/bom-mapping)，并按 groupId、artifactId 解析本机缓存中下列两个版本的 POM。映射与 12 月 20 日一致。未重新获取远端 Maven 元数据，不能据此认定 Alpha BOM 或 A2UI 仍为最新。

| 官方 POM | UI / Foundation / Runtime / Animation | Material 3 / Adaptive Navigation Suite | Adaptive | A2UI |
|---|---|---|---|---|
| [compose-bom 2026.12.00](https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/2026.12.00/compose-bom-2026.12.00.pom) | 1.13.1 | 1.5.0 | 1.3.0 | 未列入 |
| [compose-bom-alpha 2026.12.01](https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom-alpha/2026.12.01/compose-bom-alpha-2026.12.01.pom) | 1.14.0-alpha03 | 1.6.0-alpha03 | 1.4.0-alpha03 | 1.0.0-alpha03 |

- 核对最新 BOM 可查[稳定线元数据](https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/maven-metadata.xml)和 [Alpha 线元数据](https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom-alpha/maven-metadata.xml)。解析 POM 时同时匹配 groupId 和 artifactId，避免误读同名构件。
- [material3-a2ui](https://dl.google.com/dl/android/maven2/androidx/compose/material3/material3-a2ui/maven-metadata.xml) 在表中所列 Alpha BOM 中为预发布版。BOM 管理版本，模块仍需声明依赖。详见 [A2UI 接入](../03-Android-Compose/a2ui.md) 与 [BOM 指南](https://developer.android.com/develop/ui/compose/bom)。
- Compose 1.13 系列构建基线沿用[迁移记录](../03-Android-Compose/compose-1-13.md)中的 Kotlin 2.2+、compileSdk 37.1。本轮没有重新构建示例或升级工程。升级单独评估，见[编码规则 V4](../07-Development-Rules/compose-coding-rules.md)。

### 2026-12-27 核验范围

- 核对发布表、缓存 POM、Material 3 1.5.0 工具栏和 Foundation 1.13.1 输入 API。处理范围见[工具栏](../02-Components/toolbars.md)、[状态式输入](../03-Android-Compose/text-input.md)及[深链](../03-Android-Compose/navigation.md#深链)。
- 在临时目录用 Kotlin 2.4.10、同版 Compose 编译器插件、JDK 21、Android SDK 37.1、Compose 1.13.1、Material 3 1.5.0 和 Navigation Compose 2.10.2 检查文档片段。补齐 import、宿主、参数和详情页占位实现，未构建 APK 或执行设备测试。
- 编译覆盖横向及纵向悬浮调用、贴底布局、邮箱和备注、过滤和格式化、取件码及其 JUnit 测试、筛选项、笔记列表和 Navigation 2 目的地。未验证序列化代码生成和链接实际分发。[Navigation 3](../03-Android-Compose/navigation3.md) 仅核对指南，缺少本地构件，未编译。
- 未重新核对 Compose Samples 上游 SHA、Material 站点集合与正文、Figma 套件或具体设计稿。下方保留上次核验日期。本次没有变更示例工程依赖。

### 2026-12-20 核验记录

| 复核对象 | 变化和处理 |
|---|---|
| 12 月 16 日 AndroidX 发布 | Material 3、Compose UI 的 Alpha 与 Navigation 3 Alpha 前进一版。Wear 进入 Beta，XR Compose 的 RC 与下一条 Alpha 并行。详见[预发布变化](../03-Android-Compose/compose-1-13.md#dec16)及[导航](../03-Android-Compose/navigation.md) |
| Material 3 源码 | 核对 [1.5.0](https://dl.google.com/dl/android/maven2/androidx/compose/material3/material3-android/1.5.0/material3-android-1.5.0-sources.jar) 与 [1.6.0-alpha03](https://dl.google.com/dl/android/maven2/androidx/compose/material3/material3-android/1.6.0-alpha03/material3-android-1.6.0-alpha03-sources.jar) 的 Shapes、ScrollField、ColorScheme 等声明，修正稳定线属性、API 用法和主题示例。未核验所有重载 |
| [Material 站点地图](https://m3.material.io/sitemap.xml) | 对照 12 月 1 日基线并计入 12 月 14 日的地址更正，新增 `/2026-wrapped`，共 386 条。本轮只核对 URL，详见[站点映射](site-map.md) |
| [Compose Samples 上游](https://github.com/android/compose-samples/commit/924e1b5587f54f1a8b48c39aee0f30c2f503f97d) | 查询 main 时仍指向 `924e1b5`，与[本地索引](../04-Official-Samples/README.md)一致，未重新生成 |

## 历次核验记录

以下保留核验当时的版本、来源和处理结论。做当前选型时请回到[当前快照](#current)。

| 检查日期 | 官方来源 | 组件/API | 版本 | 状态 | 变化 | 处理 |
|---|---|---|---|---|---|---|
| 2026-11-16 | `https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom-alpha/2026.11.00/compose-bom-alpha-2026.11.00.pom`（下载 POM 读取，一手来源） | compose-bom-alpha → material3 / adaptive | 2026.11.00 → 1.5.0-rc01 / 1.4.0-alpha03 | RC / Alpha（artifact 存在，**非 GA**） | POM 明确列出两个依赖版本 | 已更新（见下方「2026-11-16 补充」） |
| 2026-11-16 | `https://dl.google.com/dl/android/maven2/androidx/compose/material3/material3/1.5.0-rc01/material3-1.5.0-rc01-sources.jar`（下载源码读取注解，一手来源） | Expressive 组件注解状态 | 1.5.0-rc01 | 见下方逐项表 | Wavy / FloatingToolbar / ToggleButton / ButtonGroup 无实验注解；LoadingIndicator / ContainedLoadingIndicator / MaterialShapes 仍标注 | 已更新 expressive-components.md |
| 2026-11-16 | Google Maven sources jar：navigation-common 2.10.2 / lifecycle-viewmodel-savedstate 2.11.0 / adaptive 1.4.0-alpha03（一手来源） | hasRoute / createSavedStateHandle / WindowWidthSizeClass | 对应版本 | 稳定/实验混合 | 位置与命名纠错（见 CHANGELOG v2.1） | 已更新对应页面 |
| 2026-11-22 | `https://developer.android.com/jetpack/androidx/releases/compose-material3`（页面顶部版本表 + 正文条目，一手来源） | Compose Material3 稳定版 | **1.5.0**（Stable）/ 1.6.0-alpha01（Alpha），RC/Beta 列为空 | Stable | 2026-11-18 发布，正文条目 "Version 1.5.0 … is released" | 已更新本页与 CHANGELOG |
| 2026-11-22 | Google Maven：`material3/maven-metadata.xml`（lastUpdated 20261119）+ `compose-bom:2026.11.01` POM（一手来源） | material3 / compose-bom | material3 1.5.0；BOM 2026.11.01 → ui/foundation/runtime/animation 1.13.0 + material3 1.5.0 | Stable | 稳定线 BOM 已指向 1.13.0 / 1.5.0 | 已更新本页 |
| 2026-11-22 | `https://developer.android.com/blog/posts/jetpack-compose-november-2026-release`（官方博客） | Compose 1.13 升级前提 | Kotlin 2.2+、compileSdk 37.1 | — | 与 11-16 实测（37.2）兼容 | 已写入本页与 `07-Development-Rules/compose-coding-rules.md` |
| 2026-12-07 | `https://developer.android.com/jetpack/androidx/releases/compose-material3?hl=en`（经 .google.cn 镜像，一手来源） | Compose Material3 | **1.5.0** Stable / **1.6.0-alpha02**（2026-12-02），RC、Beta 空 | Stable / Alpha | alpha 线前进一版 | 已更新快照 + 4 篇文档 |
| 2026-12-07 | 同站 compose-ui | Compose 核心 | **1.13.1**（Stable，2026-12-02）/ 1.14.0-alpha02 | Stable / Alpha | 1.13.0 → 1.13.1 补丁 | 已更新快照与 compose-1-13.md |
| 2026-12-07 | `https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/2026.12.00/compose-bom-2026.12.00.pom`（Node https 直取 POM） | compose-bom | **2026.12.00** → material3 1.5.0 + ui/foundation/runtime/animation 1.13.1 | Stable 线 | 稳定线 BOM 前进一版 | 已更新 |
| 2026-12-14 | [Material3 发布说明](https://developer.android.google.cn/jetpack/androidx/releases/compose-material3?hl=en)、[Compose UI 发布说明](https://developer.android.google.cn/jetpack/androidx/releases/compose-ui?hl=en)、[稳定 BOM POM](https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/2026.12.00/compose-bom-2026.12.00.pom) | Material3 / Compose 核心 / Compose BOM | 1.5.0 / 1.13.1 / 2026.12.00；预发布 1.6.0-alpha02 / 1.14.0-alpha02 | Stable / Alpha | 与 12-07 快照一致 | 无需升级依赖 |
| 2026-12-14 | [Navigation 3 发布说明](https://developer.android.google.cn/jetpack/androidx/releases/navigation3?hl=en) | Navigation 3（runtime / ui） | **1.2.2** / 1.3.0-alpha06 | Stable / Alpha | 补录已有稳定线；1.2.2 发布于 11-18，Alpha 发布于 12-02 | 已更新快照和导航指南 |
| 2026-12-14 | [Kotlin API 参考](https://developer.android.google.cn/reference/kotlin/androidx/compose/material3/HorizontalFloatingToolbar.composable?hl=en) | `HorizontalFloatingToolbar` | 与 1.5.0 / 1.6.0-alpha02 的源码核验一致 | 签名复核 | 无 FAB 与必填 FAB 是两个重载，并非一个可空参数 | 已修正 Expressive 组件页 |
| 2026-12-14 | [Material Design sitemap](https://m3.material.io/sitemap.xml) | 动效应用指南 URL | — | — | 总数 385 不变；一个旧地址被新地址替换，旧址返回 HTTP 301 | 已更新站点映射与引用；未比较正文 |
| 2026-12-14 | [官方 Compose Samples 上游提交](https://github.com/android/compose-samples/commit/924e1b5587f54f1a8b48c39aee0f30c2f503f97d) | 官方示例索引 | `924e1b5` | — | 自动索引与上游一致；手写取文件示例引用了旧 SHA | 已改为读取当前快照中的完整 SHA |

## 历史快照（2026-12-14）

**官方 release notes 版本表**（表内更新日期 2026-12-02；2026-12-14 经 `developer.android.google.cn` 英文页复核）：material3 **1.5.0** Stable / **1.6.0-alpha02** Alpha（RC、Beta 列空）；Compose 核心 **1.13.1** Stable / **1.14.0-alpha02** Alpha。

**官方 Maven 交叉验证**：`material3` 最新 1.6.0-alpha02（lastUpdated 20261202）；`compose-bom` 最新 **2026.12.00**，POM 明确 material3=1.5.0、ui / foundation / runtime / animation=**1.13.1**、material3-adaptive-navigation-suite=1.5.0。

| 对象 | 版本 | 状态 | 来源 |
|---|---|---|---|
| `androidx.compose.material3` | **1.5.0** / 1.6.0-alpha02 | Stable / Alpha | release notes 版本表（2026-12-02） |
| Compose 核心（ui/foundation/runtime/animation） | **1.13.1** / 1.14.0-alpha02 | Stable / Alpha | compose-ui 版本表（2026-12-02） |
| `compose-bom` | **2026.12.00** | Stable 线 | BOM POM |
| Wear Compose（foundation / material3 / navigation3） | 1.7.2 / 1.8.0-alpha05 | Stable / Alpha | Google Maven |
| Jetpack XR Compose | 1.0.0-rc01 | RC | Google Maven |
| `androidx.xr.compose.material3` | 1.0.0-alpha18 | Alpha | Google Maven group-index |
| `material3-a2ui` | 1.0.0-alpha03 | Alpha | Google Maven |
| `material3.adaptive`（含 adaptive-navigation3） | 稳定线 1.3.0（BOM 2026.12.00）/ 最新 1.4.0-alpha03 | Stable / Alpha | BOM POM + Google Maven |
| `androidx.navigation3`（runtime / ui） | **1.2.2** / 1.3.0-alpha06 | Stable / Alpha | [Navigation 3 发布说明](https://developer.android.google.cn/jetpack/androidx/releases/navigation3?hl=en) |

**构建要求**：BOM 2026.12.00 仍是 Kotlin 2.2+、compileSdk 37.1（1.13.0 起的要求，1.13.1 未改）。

**BOM 归属（2026-12-07 逐条解析两个 POM）**：稳定线 `compose-bom:2026.12.00` **不含** `material3-a2ui`；该 artifact 只在 `compose-bom-alpha:2026.12.00` 中（=1.0.0-alpha03）。

**与 11-22 快照的差异**：① Compose 核心 1.13.0 → **1.13.1**（补丁，2026-12-02）；② material3 alpha 线 1.6.0-alpha01 → **1.6.0-alpha02**，含 5 处字阶 letterSpacing 修正、`Shapes.full/none`、ripple 焦点环 flag、`ButtonGroupMenuState.Saver`；③ 稳定线 BOM 2026.11.01 → **2026.12.00**（material3 仍 1.5.0）；④ Wear 1.8.0-alpha04 → alpha05、`material3-a2ui` alpha02 → alpha03，XR 无变化。

**设计站点**：2026-12-14 将 `m3.material.io/sitemap.xml` 的 URL 集合与 2026-12-01 基线比对，总数仍为 **385 条**，但 `applying-easing-and-duration` 被 `applying-easing-duration` 替换，旧址返回 HTTP 301。仅核对 URL，未做正文级 diff。

## 历史快照（2026-11-22）

**官方 release notes 版本表 + 正文条目**（2026-11-22 渲染 `.../releases/compose-material3`）：Stable **1.5.0** / Alpha 1.6.0-alpha01（日期 2026-11-18），RC/Beta 列为空；正文明确 "androidx.compose.material3:material3-*:1.5.0 is released"。

**官方 Maven 交叉验证**：`material3:maven-metadata.xml` 含 1.5.0 且 `lastUpdated=20261119153336`；`compose-bom:2026.11.01` 的 POM 中 material3=1.5.0、ui / foundation / runtime / animation=1.13.0。

| 对象 | 版本 | 状态 | 来源 |
|---|---|---|---|
| `androidx.compose.material3` | **1.5.0** / 1.6.0-alpha01 | Stable / Alpha | release notes 版本表（2026-11-18） |
| Compose 核心（ui/foundation/runtime/animation） | **1.13.0** / 1.14.0-alpha01 | Stable / Alpha | [compose-ui release notes](https://developer.android.com/jetpack/androidx/releases/compose-ui) 版本表（2026-11-18） |
| `compose-bom` | **2026.11.01** | Stable 线 | BOM POM |
| Wear Compose M3 | 1.7.2 / 1.8.0-alpha04 | Stable / Alpha | Google Maven |
| Jetpack XR Compose | 1.0.0-rc01 | RC | Google Maven（lastUpdated 20261118） |
| `androidx.xr.compose.material3` | 1.0.0-alpha18 | Alpha | [XR Compose M3 release notes](https://developer.android.com/jetpack/androidx/releases/xr-compose-material3)（2026-11-18） |
| `material3-a2ui` | 1.0.0-alpha02 | Alpha | Google Maven |

**构建要求**：升级到 BOM 2026.11.01 需 Kotlin 2.2+、compileSdk 37.1（官方博客）。

**结论**：1.5.0 已 GA。此前「版本表滞后 / 社区周报冲突」的悬案由 **官方版本表 + 正文条目 + Maven** 三方闭合，可直接写「官方版本表显示 1.5.0 stable（2026-11-18）」。1.6.0-alpha01 属下一轮预发布线，不等于可用于生产。

## 历史快照（2026-11-14）

**已在官方 release notes 页面渲染确认**（用 headless 浏览器打开 `https://developer.android.com/jetpack/androidx/releases/compose-material3`，读页面上的版本表）：

| 来源 | 对象 | 版本 | 状态 |
|---|---|---|---|
| Compose Material3 release notes 版本表（表内日期 2026-09-23） | `androidx.compose.material3` **稳定版** | **1.4.0** | Stable |
| 同上 | 该表「Alpha 版」列 | **1.5.0-alpha29** | Alpha |
| 同上 | 该表「RC 版」「Beta 版」列 | — | 空 |

**来自次级来源、尚未在官方页面确认**：

| 来源 | 对象 | 版本 | 说明 |
|---|---|---|---|
| jetc.dev 周报（2026-11-10） | Compose 主构件 | 1.13.0-rc01 | 未在 release notes 版本表确认 |
| jetc.dev 周报（2026-11-10） | `androidx.compose.material3` | 1.5.0-rc01 | **与版本表冲突**：版本表 RC 列为空、最新为 alpha29。`1.5.0-rc01` 仅出现在文档代码示例中（如 `material3-adaptive-navigation-suite:1.5.0-rc01`），未见到独立发布条目 |
| jetc.dev 周报（2026-08） | Compose BOM | 2026.08.00（stable）/ 2026.11.00（alpha、beta） | 稳定线指向 Compose 1.12.0 |
| Material Design Blog | Material Views（MDC-Android） | 1.14.0 | 最后一个 stable，进入维护模式；官方已转 Compose-first |
| Android Developers Blog | Compose 1.12 构建要求 | compileSdk 37 / AGP 9.2.0+ | 升级前置条件 |

> ⚠️ **关于 1.5.0-rc01 的冲突**：社区周报说已发 rc，但官方版本表仍是「1.4.0 stable + 1.5.0-alpha29」，RC 列为空。两种可能：版本表滞后，或 rc 仅用于部分 artifact。**以版本表为准写成 1.4.0 stable 更安全**，用之前请目视确认一次。

### 2026-11-16 补充（一手来源实证，冲突处理）

**新增一手证据**：从 Google 官方 Maven 下载 `compose-bom-alpha:2026.11.00` 的 POM（非博客、非周报），其中明确列出：
- `androidx.compose.material3:material3 → 1.5.0-rc01`
- `androidx.compose.material3.adaptive:adaptive → 1.4.0-alpha03`

同日下载 `material3-1.5.0-rc01-sources.jar` 读取源码注解，确认 Expressive 组件逐项状态（见 `02-Components/expressive-components.md`）。两轮真机（手机 Redmi 23013RK75C / 平板 OPPO OPD2409）编译并运行通过。

**冲突如何处理（遵循结论写法约定）**：
| 事实 | 来源层级 | 可写成的结论 |
|---|---|---|
| 官方 release notes 版本表仍是 1.4.0 stable / 1.5.0-alpha29，RC 列空（快照 2026-11-14） | 官方页面（一手） | 「版本表显示…」 |
| 官方 Maven 上存在 1.5.0-rc01 artifact，且 alpha BOM 映射指向它（2026-11-16） | 官方 Maven POM（一手） | 「官方 Maven 上存在 rc01 artifact，alpha BOM 映射到它」 |
| 1.5.0 是否 GA | 无官方 GA 公告 | ❌ **不写**「已 GA / 稳定」；仍列为待人工确认 |

即：**artifact 存在 ≠ GA**。生产项目是否采用预发布线属工程决策，本库不作「稳定」背书。

**本机编译环境实证**（非官方规范，注明仅作参考）：AGP 9.4.1（内建 Kotlin，不再应用 `org.jetbrains.kotlin.android`）、Gradle 9.8.1、Kotlin 2.3.21、compileSdk 37 + minor 2（Compose 1.13.0-rc01 要求 ≥37.1）、JDK 21、AGP 9 需显式声明 JUnit 4.13.2。

## 核验方法（实测结果，2026-12-01 更新）

| 方式 | m3.material.io | developer.android.com | 结论 |
|---|---|---|---|
| WebFetch 工具 | ❌ 只返回标题 | ❌ fetch failed | 不可用 |
| `curl` 取 HTML | ❌ 只有「This website requires JavaScript」 | — | 不可用 |
| **headless Chrome + CDP 批量抓取** | ✅ sitemap 375 页全部取到，219 万字符，0 失败 | ✅ | **当前首选**，见下方「全站抓取」 |
| headless Edge `--dump-dom` | ✅ 但重型页会 ERR_TIMED_OUT | ✅ 885KB，版本表可读 | 备用 |
| **Chrome CDP（web-access skill）** | ✅ innerText 更干净，超时页也能拿到 | ✅ | **可用，且能处理 Edge 超时的页** |
| **CDP + `textContent`** | ✅ 能拿到折叠面板里的隐藏值 | ✅ | **关键技巧**：innerText 只给可见文本，token 表要点开才渲染 |
| **CDP 视觉读取测量图** | ✅ specs 测量图（googleusercontent CDN）以 `=s0` 取原图 → 视觉读数 | — | **2026-11-16 新增**：shell `curl` 直连与代理都被墙/502，但 headless Chrome 能加载；用 `fetch(location.href)→blob→FileReader→dataURL` 取回字节（`Network.getResponseBody` 对 CDN 请求不稳定）。PNG 存档见 `06-Figma-Resources/assets/specs-redlines/` |
| **GitHub Contents API** | — | `androidx/androidx` 源码可读 | ✅ `api.github.com` + `Accept: application/vnd.github.raw` |
| `raw.githubusercontent.com` | — | — | ❌ SSL 连接失败（exit 35） |
| `android.googlesource.com` | — | — | ❌ 连接超时 |
| `dl.google.com` Maven 索引 | — | ✅ 2026-12-01 实测：`curl` 与 WebFetch 均可直读 `maven-metadata.xml` / POM（11-16 的 fetch failed 未复现） | **查版本号的首选一手入口** |
| `developer.android.com` 直连 | — | ❌ 2026-12-01 实测：`curl` 12s 无响应、Chrome `ERR_NAME_NOT_RESOLVED` | 不可用，改走 `.google.cn` 镜像 |
| **`developer.android.google.cn` 镜像** | — | ✅ 服务端渲染完整：release notes 808KB、API reference 5.2MB 均可直接 grep | **2026-12-01 新增，`.com` 不通时的首选替代** |
| **Chrome `--host-resolver-rules` IP 映射** | ✅ 映射后恢复正常渲染 | ✅ | **2026-12-01 关键发现**：本机 Chrome 的 DNS 被挡（同域名 curl / Node 正常），必须把域名映射到 IP |
| **`androidx` `api/current.txt`** | — | ✅ 1MB 全量 public 签名（`compose/material3/material3/api/current.txt`，经 `api.github.com` + `Accept: application/vnd.github.raw`） | 查「有几个重载 / 某 API 是否公开」的一手入口，比抓 API reference 页更快 |
| **`developer.android.google.cn` + `?hl=en`** | — | ✅ 2026-12-07 实测：release notes 英文正文（版本表 + 逐条 API 变更）服务端渲染完整 | `.com` 超时时的首选替代 |
| **Node `https` 直取 Maven** | — | ✅ 2026-12-07 实测：POM / 元数据均可直读 | `web_fetch` 会被 POM 的 `application/octet-stream` 内容类型门槛拦下；`curl` 在本机报 schannel `SEC_E_NO_CREDENTIALS`（与 12-01 记录不一致，按 12-07 实测更新） |
| jetc.dev 周报 | ✅ | ✅ | 仅用于定位，不作结论 |

headless 命令模板（本机 Chrome 路径，2026-11-16 实测）：

```bash
"/c/Program Files/Google/Chrome/Application/chrome.exe" \
  --headless=new --disable-gpu --no-first-run \
  --remote-debugging-port=9222 \
  --user-data-dir="C:/Users/Administrator/AppData/Local/Temp/m3prof"
```

### 全站抓取流程（2026-11-16 实测，可复用）

1. 取站点地图：`curl https://m3.material.io/sitemap.xml` → 抽出 375 个 `<loc>`（`robots.txt` 里声明了该 sitemap）。
2. 启动 headless Chrome（上一条命令），只读 `/json/version` 的 `webSocketDebuggerUrl` 走原生 WebSocket，**不经过 cdp-proxy**。
3. 每页：`Target.createTarget` → `attachToTarget(flatten)` → `Page.navigate` → 轮询 `Runtime.evaluate('document.body.innerText')` 直到「readyState complete 且长度连续两次不变」→ 取文本 → `closeTarget`。
4. 并发 4 路，375 页约 10 分钟，成功率 100%。**不要**用固定 `sleep` 等页面：后台标签会被节流，固定等待会拿回空内容。

> 2026-11-22 复跑：sitemap 已增至 385 页。本次改用 `chrome --headless=new --dump-dom --virtual-time-budget=20000` + 4 个独立 `--user-data-dir` 并行（Node `execFile` 调度），结果落 `<TEMP>/m3dump2/`，再与 2026-11-16 的 `<TEMP>/m3dump/` 做 5-gram Jaccard 文本相似度对比；变更清单见 `00-Metadata/site-changes-2026-11-22.md`。此路径比 CDP 简单，个别重型页需 35s 预算重试。

注意事项：
- 正文开头 20-30 行是导航噪音（`Skip to main content` / `On this page` …），写文档时要剥掉。
- sitemap 不是真相：375 条里有 6 条实际返回 404，见 `site-map.md` 末节。
- Edge 的 `--dump-dom` 在 `styles/color/roles` 等重型页会 ERR_TIMED_OUT，CDP 通道无此问题。

### 2026-12-01 复核：Chrome DNS 被挡 + 回到 CDP innerText

2026-12-01 复跑 385 页时发现 Chrome 渲染通道断裂，排查过程与结论：

- **现象**：同一域名 `curl` / Node `https` 正常（m3.material.io 200 / 63KB），Chrome 一律 `net::ERR_NAME_NOT_RESOLVED`，40s 后 0 字节。`--no-sandbox`、`--no-proxy-server`、`--disable-features=DnsOverHttps`、`--disable-quic`、`--headless=old` 六种组合全部无效；系统 `ProxyEnable=0`、`winhttp` 为 Direct access，本机也无可用本地代理。**不是代理问题，是 Chrome 自己的 DNS 被挡。**
- **解法**：`--host-resolver-rules="MAP <host> <ip>"` 直接把域名映射到 IP（IP 先用 `curl -o /dev/null -w '%{remote_ip}' <url>` 取）。映射后立即恢复渲染。
- **必须用 CDP 取 `document.body.innerText`，不要用 `--dump-dom`**：`--dump-dom` 的输出会带上折叠面板里的隐藏内容，与 `site-map.md` 记录的 innerText 字数不可比（实测最大偏差 +90%，页越短偏高越狠）。**2026-11-22 那轮用的是 dump-dom，其「字数」与 `site-map.md` 不同口径，两者不能直接相减。**
- **Node 20.18 没有全局 `WebSocket`**：`cdp-proxy.mjs` 又有已知坑（见下节），可直接用原生 `net` 手写最小 WS 客户端（握手 + 掩码帧 + 分片解析），不依赖 proxy。
- **结果**：385 页 / 并发 6 路 / 约 12 分钟，成功率 **385/385**；与 `site-map.md` 的 11-16 值逐页比对，**363/377 页字数完全相等**，仅 11 页偏离 ≥2%，逐一重复采样后均为流式渲染时序抖动（可精确复现基线值）。**结论：2026-11-22 之后站点无可检出的字数级变更，故不另建 2026-12-01 变更清单。**
- **基线归档**：`00-Metadata/site-baseline-2026-12-01/`（385 页 innerText 全文 217 万字符 + `summary.json`），供下一轮做文本级 diff。

Chrome 启动模板（2026-12-01 实测可用）：

```bash
"/c/Program Files/Google/Chrome/Application/chrome.exe" \
  --headless=new --disable-gpu --no-first-run --no-default-browser-check \
  --no-proxy-server --disable-background-networking --window-size=1440,900 \
  --host-resolver-rules="MAP m3.material.io <IP>" \
  --user-data-dir="C:/Users/Administrator/AppData/Local/Temp/md3prof3" \
  --remote-debugging-port=9222 about:blank
```

### Chrome CDP 通道的两个本机坑

1. **proxy 的兜底路径有 bug**：`cdp-proxy.mjs` 在「手动 `--remote-debugging-port` 启动」场景下返回 `wsPath: null`，拼出 `ws://127.0.0.1:9222/devtools/browser`（**少了 browser id**），Chrome 回 200 而非 101，报 `non-101 status code`。正常路径（`chrome://inspect#remote-debugging` 开关）不受影响。
2. **全局 `http_proxy` 会拦 localhost**：本机 `http_proxy=http://127.0.0.1:7706`，curl 访问 `127.0.0.1:3456` 会报 `upstream connect failed (10061)`。必须加 `--noproxy '*'`。

绕过方式（已验证）：直接用原生 WebSocket 连 `/json/version` 返回的 `webSocketDebuggerUrl`，走 `Target.createTarget` + `Target.attachToTarget` + `Runtime.evaluate('document.body.innerText')`，不经过 proxy。

另注：Chrome 136+ 起，用**默认 profile** 启动 `--remote-debugging-port` 不再生效，必须用 `--user-data-dir` 指定独立目录，或在 `chrome://inspect/#remote-debugging` 勾选授权（后者才能带上登录态）。

### 其它本机环境坑（2026-12-07 记录）

1. **`github.com` 的 DNS 在本机被污染**：解析到 `20.247.166.64`（TCP 443 不可达，21s 超时），而 `api.github.com` 正常（200 / 0.28s），`git fetch` / `git push` 因此报 `Failed to connect to github.com:443`。绕过：先用 `curl --resolve` 逐 IP 探测，再用 git 2.56 支持的 `-c http.curloptResolve="github.com:443:<IP>"` 执行 fetch/push。2026-12-07 实测可用 IP：`140.82.112.3` / `140.82.113.3` / `140.82.114.3` / `140.82.121.3`（均返回 200），不可用：`20.205.243.166`。**属临时措施**，未改系统 hosts、未改 git 全局配置。
2. **`gradlew` 在含中文的路径下不可用**：MSYS 版脚本把 `D:\` 拼成 `D;`，报 `Unable to access jarfile .../gradle-wrapper.jar`。绕过：`java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain <tasks>`（2026-12-07 用它跑通 PrismGallery 的 `:app:assembleDebug`）；项目放在纯 ASCII 路径时 `./gradlew` 正常。
**结论写法约定**：版本表能读到 → 可直接写「官方版本表显示 X（日期）」；只有次级来源 → 写「据 X（日期），待人工确认」。

## 待核验清单

- [x] M3 是否新增了 emphasized 字阶 —— **已确认**：官网 typography 页写明 15 baseline + 15 emphasized，共 30 档；详见 `01-Foundations/typography.md`
- [x] 30 档字阶的**具体字号/行高数值**（2026-11-16 部分解决）：CDP 抓 `type-scale-tokens` 页正文，**确认官网正文无数值表**（只有单位换算说明，数值在图片/令牌模块）——原判断正确；同日从 `material3-1.5.0-rc01-sources.jar` 的 `TypeScaleTokens.kt` 取得 **15 baseline + 15 emphasized 的 Compose 实现值**（一手来源），写入 `typography.json` 的 `compose_values`。**官网设计规范页的数值仍未取到**，Compose 实现值 ≠ 官网规范值，两者分层记录、不互相覆盖。
- [x] material3 1.5.0 是否 GA —— **已确认 GA**（2026-11-22）：release notes 版本表 Stable 列为 1.5.0、正文有 2026-11-18 发布条目、Maven 有 1.5.0 artifact，三方一致；旧的「artifact 存在 ≠ GA」判断对本版本作废
- [x] `1.5.0-rc01` 的真实发布状态（2026-11-16：官方 Maven POM 实证 artifact 存在且 alpha BOM 2026.11.00 映射到它；**非 GA**，与版本表冲突保留）
- [x] M3 Expressive 各组件从 experimental 转正的**逐项**清单（2026-11-16：1.5.0-rc01 sources jar 注解实证，见 `02-Components/expressive-components.md`；仅对该版本有效，升级需重查）
- [x] motion duration / easing 令牌的确切数值 —— **已获取官方令牌表原文**，见 `05-Design-Tokens/motion.json` 与 `01-Foundations/motion.md`
- [x] 动效范式是否已变更 —— **已确认**：M3 Expressive 引入弹簧物理系统，easing/duration 仅保留给平台转场且「no longer maintained」
- [x] Spring token 的 dampingRatio / stiffness 具体数值 —— **已从 AndroidX 源码取得 12 组**（`MotionScheme.kt` + `StandardMotionTokens.kt` + `ExpressiveMotionTokens.kt`）
- [x] 形状档位的 dp 值 —— **已确认是十档**（0/4/8/12/16/20/28/32/48 + full），见 `01-Foundations/shape-system.md`
- [x] 按钮各尺寸档（XS/M/L/XL）的容器高度文字值 —— **已完全确认**：2026-11-16 视觉读取 buttons measurements 图，32/40/56/96/136dp 与 icon-buttons 阶梯一致；内边距与图标尺寸也一并取得，见 `02-Components/buttons.md`
- [x] 语言高度（language height）在 Compose 中的 API 名称与生效方式 —— 已写入 `01-Foundations/typography.md`
- [x] Compose 1.13 稳定后 Grid / Flexbox / 新 BasicTextField 的迁移方式 —— **已确认**（2026-11-22）：FlexBox / Grid 自 1.13 起稳定，官方建议用 FlexBox 取代 `FlowRow`/`FlowColumn`；value-based `BasicTextField`、Material 2 `TextField`、`VisualTransformation` 自 1.13 起弃用，迁移走 `TextFieldState` + `InputTransformation`/`OutputTransformation`（官方迁移指南有成对 before/after）；`ConstraintLayout` / `MotionLayout`（Compose）同时被官方弃用
- [x] 官方 Specs 页中「只有标注图、没有文字数值」的测量值 —— **已大部分解决**（2026-11-16）：视觉读取 specs 测量图，覆盖 nav bar、nav rail、app bars、date pickers、cards、buttons，图片 PNG 已存档至 `06-Figma-Resources/assets/specs-redlines/`。剩余：**flexible nav bar 整条高度、app bar 标题字号、字形与圆角细节，仍需 Figma Design Kit 复核**——2026-11-16 CDP 重抓 `navigation-bar/specs` 正文确认「flexible 更矮、medium 横排项」为文字结论，但**整条高度无文字值**，维持待 Figma Kit，不臆造。
- [ ] XR / Watch 的组件级尺寸 —— **2026-11-22 部分解决**：XR 已有官方尺寸口径（质量指南：最小 48×48dp、推荐 56×56dp 可点目标；设计侧有「Scale, sizes, and visual design」），并出现 XR 专用 M3 组件库 `androidx.xr.compose.material3`（1.0.0-alpha18，`@ExperimentalMaterial3XrApi`）；但**组件级完整 dp 规格表未取到**。Watch 侧仍只有 `foundations/watches/*` 设计说明，未见 dp 规格表。维持待核验
- [x] `HorizontalFloatingToolbar` 的重载与参数 —— **2026-12-14** 在[独立的 Kotlin API 参考页](https://developer.android.google.cn/reference/kotlin/androidx/compose/material3/HorizontalFloatingToolbar.composable?hl=en)确认两个签名，与 2026-11-23 的 **1.5.0 stable** 源码及 2026-12-07 的 **1.6.0-alpha02** 源码核验一致：① 无 FAB，提供可选的 `leadingContent` / `trailingContent`；② 带 FAB，`floatingActionButton: @Composable () -> Unit` **必填且非可空**，另有 `floatingActionButtonPosition`（默认 `End`）与 `animationSpec`，不提供前述两个插槽。此项仅核验签名，不涉及定位行为。
- [x] `expressiveDarkColorScheme()` 在已查版本中未找到。2026-11-23 查 1.5.0，2026-12-07 查 1.6.0-alpha02，2026-12-20 再查 1.5.0 与 1.6.0-alpha03。官方对深色方案的设计解释另列待确认，见下方「深色主题工厂函数复核」。
- [x] `spatial dialog` 等 XR 能力在 Compose 中的落地时间 —— **已落地**（2026-11-22）：`androidx.xr.compose.spatial.SpatialDialog` / `SpatialPanel` / `Orbiter` 已在 Jetpack XR Compose 1.0.0-rc01 中，官方有 Spatial dialogs 指南；XR 专用 M3 组件（`SpatialNavigationRail`、`SpatialBasicAlertDialog` 等）在 `androidx.xr.compose.material3`，仍 experimental，需 `@OptIn(ExperimentalMaterial3XrApi::class)`

- [ ] `androidx.compose.material3:material3-common`（1.0.0-alpha01）的定位 —— **2026-12-07 发现**：只出现在 `compose-bom-alpha:2026.12.00` 的 POM 里（`material3-common=1.0.0-alpha01`），稳定线 BOM 与知识库正文均未收录。待核验：它是 material3 的新基础模块还是内部拆分产物、与 `material3` / `material3-ripple` 的关系、稳定线何时吸收。
- [ ] 稳定线 BOM 的桌面 artifact 与 Android 线版本错位 —— **2026-12-07 发现**：`compose-bom:2026.12.00` 中 `material3-desktop=1.3.2`、`material3-window-size-class-desktop=1.3.2`、`material3-adaptive-navigation-suite-desktop=1.3.2`、`adaptive-*-desktop=1.0.0`、`animation-desktop=1.7.0`、`foundation-desktop=1.7.0`，而 Android 侧为 1.5.0 / 1.3.0 / 1.13.1。待核验：是桌面构件滞后发布，还是该 BOM 只对 Android 线承诺版本一致（官方说明在哪）；是否影响 Compose Multiplatform 场景的选版。

### 深色主题工厂函数复核

2026-12-20 复查 `ColorScheme.kt`，1.5.0 与 1.6.0-alpha03 均仅找到 `expressiveLightColorScheme()`。深色显式传项目深色方案或 `darkColorScheme()`，见[主题示例](../03-Android-Compose/material-theme.md)。官方对深色默认方案的设计解释仍待确认。

### 2026-11-16 追加：Expressive 组件「跟进最新」而非「等 stable」

> 历史约定适用于跟踪上游。当前实现以目标项目版本为准，升级由项目单独决定。

用户约定（2026-11-16）：**Expressive 组件不等待 stable 发布，直接跟进官方 Maven 上的最新版本**。执行口径：

1. **确定最新版本**：读官方 Maven 的 `maven-metadata.xml`（如 `https://dl.google.com/dl/android/maven2/androidx/compose/material3/material3/maven-metadata.xml` 的 `<version>` 列表 + `<lastUpdated>`），而不是仅看 release notes 版本表（后者可能滞后）。2026-11-16 实测：material3 最新为 **1.5.0-rc01**（`lastUpdated=20261104`），compose-bom-alpha 最新为 **2026.11.00**，无更高版本。
2. **逐项注解状态**：下载该版本的 `-sources.jar`，读类文件上的 `@ExperimentalMaterial3ExpressiveApi` 注解（一手来源），更新 `02-Components/expressive-components.md` 的逐项表；写明「仅对该版本有效」。
3. **写法分层**：组件在最新预发布版无实验注解 → 写「X 版本源码实证无注解」（可写结论）；**仍不能写「已 GA / 稳定」**——除非官方 release notes 版本表把稳定列更新。artifact 存在、注解移除、GA 是三件不同的事。
4. **升级节奏**：每次 BOM/artifact 升级都重跑第 1–2 步（规则 V4：BOM 升级是独立变更），并在 CHANGELOG 记录版本与注解变化。
5. **2026-11-22 状态**：material3 最新为 **1.5.0 stable**（2026-11-18），alpha 线 1.6.0-alpha01；compose-bom 稳定线 2026.11.01。用户「跟进最新」的约定现在指向稳定线，预发布线不再是唯一选择；仍锁 `compose-bom-alpha 2026.11.00` 的示例/文档需按此口径升级。

## 更新规则

- Compose 依赖版本查 AndroidX Release Notes 与 BOM mapping。
- API 稳定性查 API Reference 和 release notes。
- 设计规则查 m3.material.io 对应章节。
- Android 平台行为查 Android Developers。
- **不要从博客日期或第三方文章推断 API 当前状态。**
- 每周检查 Compose Material3 release notes 与示例仓库；每月检查设计规范与 Figma Kit。
