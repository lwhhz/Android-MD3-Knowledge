# Changelog

## 2026-12-28 — v2.9.0 · Compose 实现与验证专题

- 新增 [Navigation 3](03-Android-Compose/navigation3.md)、[状态式输入](03-Android-Compose/text-input.md)、[性能排查](03-Android-Compose/performance.md)、[自定义组件](03-Android-Compose/custom-components.md)、[UI 测试](03-Android-Compose/ui-testing.md)和 [Figma 到 Compose](06-Figma-Resources/figma-to-compose.md)。表单与测试共用取件码案例。
- 更新首页、AI 指令、Compose 与 Figma 目录、编码规则及[来源索引](00-Metadata/sources.yaml)。按任务区分两代导航，补充从设计稿到回归检查的入口。
- 与下列勘误一并在本地检查。部分 Kotlin 片段补齐上下文后编译通过，Navigation 3 未编译，没有在设备上运行测试或读取具体 Figma 文件。详见[验证范围](00-Metadata/version-tracking.md#current)。

### 一并收录的文档勘误（原计划 v2.8.1）

- 统一[组件 API 表](03-Android-Compose/components-api.md)与[工具栏](02-Components/toolbars.md)的形态、公开入口和实验注解说明，移除无依据的贴底调用。明确 ViewModel 持有文本状态时的恢复责任。
- 修正 [Navigation 2 深链](03-Android-Compose/navigation.md#深链)的 Manifest 配置，用明确的超限策略替换[迁移示例](03-Android-Compose/compose-1-13.md)中已弃用的长度限制，更新[文本框](02-Components/text-fields.md)的单行及多行示例。
- [官方示例](04-Official-Samples/README.md)文件数改为引用生成区。复核 AndroidX 发布表和本机两份 BOM 映射，未更新上游示例快照或工程依赖。

## 2026-12-20 — 示例应用 Mist v1.0.0

- 新增 [雾镜 Mist](09-Sample-Apps/Mist/README.md)，通过三幅自绘风景与可拖动卡片对比原景、均匀模糊、渐变模糊和磨砂颗粒。
- 独立工程使用 Compose UI 1.14.0-alpha03，其他示例依赖保持不变。[示例发布页](https://github.com/lwhhz/Android-MD3-Knowledge/releases/tag/sample-mist-v1.0.0)提供调试版 APK、独立源码 ZIP 与 SHA-256 校验文件。

## 2026-12-20 — v2.8.0 · AI 使用流程、文档勘误与版本复核

本次 GitHub 发布合并了 12 月 10 日、14 日和 20 日的本地更新。源码包包含知识库、设计令牌、官方示例索引和四个本库示例，可从 [README](README.md) 开始阅读。

- 新增 [Voyage](09-Sample-Apps/Voyage/README.md) 与 [Offbeat](09-Sample-Apps/Offbeat/README.md) 的源码和演示截图。Voyage 展示旅行行程管理和组件目录，Offbeat 展示排期筛选、试听与模拟票务。两个 Android 示例的 Gradle 启动脚本均标记为可执行。
- [README](README.md) 按任务提供入口，[AI 指令](AI-INSTRUCTIONS.md)改为中文，区分查询、设计、实现、评审与知识库维护。增加项目依赖检查、来源判断、离线说明和验证边界。
- [接入教程](接入教程.md)补充本地和云端接入、最小资料选择与检索验证。新增[注意事项](注意事项.md)，说明静态文件、凭据排除、自动同步和维护范围。[示例索引](09-Sample-Apps/README.md)补录 Offbeat。
- 调整开发规则和评审清单，修正点击区域、派生状态、列表复用、状态恢复、图标及动态色建议。更新组件写作模板，区分可见证据、适用条件与待验证项。
- 对照 Material3 源码修正 Shapes 属性和令牌映射、Typography 字体参数、Expressive 深色方案、滚动字段、底部面板及轮播说明。代码为文档片段，本轮未构建或真机运行。
- [版本快照](00-Metadata/version-tracking.md#current)移至页首，保留历次核验。补充 12 月 16 日 AndroidX 预发布变化，核对两条 BOM、A2UI 和官方示例提交。修复来源索引 YAML 的二级来源结构。
- [官网映射](00-Metadata/site-map.md)新增 `/2026-wrapped`，更新为 386 条 URL，修正分区标题。此次仅核对 URL 集合，未逐页比较正文或重新测量设计令牌。
- 12 月 20 日的文档复核未升级示例依赖或改变应用逻辑，未修改同步工作流和历史抓取基线。

## 2026-12-14 — 知识库勘误（仅文档）

- 补录 Navigation 3 **1.2.2 Stable**，与 **1.3.0-alpha06** 分列；修正导航指南中「等其稳定」的旧说明，不新增实现范例。
- 核对 `HorizontalFloatingToolbar` 的两个官方 API 重载，修正将 FAB 写成可空参数的错误。
- 更新 Material 官网动效页面地址：站点地图仍为 385 条，旧地址返回 HTTP 301；本轮未做正文或令牌比对。
- 官方 Compose Samples 的取文件示例改用当前快照中的完整 SHA，不修改自动生成的索引。
- Compose / Material3 主线与稳定 BOM 复核无变化；未修改依赖或示例工程。

## 2026-12-10 — v2.7 新增 Voyage 示例（旅行产品范例 + 37 组件规范目录）

**新增 `09-Sample-Apps/Voyage/`**

- 一个真实产品形态的 Compose 范例：首页 → 行程列表 → 行程详情（日程/清单/备注）→ 新建/编辑行程；含发现页与设置页。
- 内置「规范」页：37 个官方组件全收录，其中 18 个深做（活示例 + 规格 + Do/Don't + 无障碍 + 来源），8 个简版，11 个仅收录条目。
- 规格值逐条取自 `02-Components/` 与 `03-Android-Compose/implementation-deltas.md`，并在页面底部列出官方链接与核验日期；设计值与 Compose 值分列（Tabs 64/72、Snackbar 64/68、Date picker 524/568、Tooltip 8/4）。
- 工程纪律：Compose BOM **2026.12.00**（material3 1.5.0 / Compose 1.13.1）、AGP 9.4.1、Kotlin 2.3.21、compileSdk 37+2、minSdk 26；不新增第三方运行时依赖，不申请权限，不联网。
- 四态、edge-to-edge、48dp 触控目标、FilterChip 选中勾、宽屏 840dp 限宽、compact NavigationBar / medium+ NavigationRail 全部落地。
- 真机验证（一加平板 OPD2409，Android 16 / API 36）：首页、行程、规范目录/详情、编辑器、DateRangePicker、行程详情三 Tab、添加日程底部面板均可用；截图 8 张在 `Voyage/docs/`。
- 验证中发现并修复：宽屏内容拉满、DateRangePicker 中文标题在 360dp 对话框折行、筛选 Chip 选中态只靠颜色、添加日程面板打开时底层 FAB 遮挡、日程行静止态四角透出滑动背景红边。

**验证**

- `:app:assembleDebug` ✅；`:app:testDebugUnitTest` **22/22** 通过（DateUtils 7 + TripLogic 7 + SpecCatalog 8）；`:app:lintDebug` 0 error / 3 warning（Gradle 9.9.3 与 Kotlin 插件 2.5.0 可用、`mipmap-anydpi-v26` 可合并；均属刻意保留）。
- 保留的弃用 API 已在代码注释与 README 记录迁移计划：`rememberModalBottomSheetState`（3 处）、`SwipeToDismissBox.confirmValueChange`（1 处）。

**文档**

- 新增 `09-Sample-Apps/README.md`（三个示例的索引与选型）；根 `README.md` 目录表补 `09-Sample-Apps/` 行，并在「从哪里开始」加「看一个完整产品怎么落地」。
- `Voyage/README.md` 记录定位、功能、覆盖表、版本来源、构建命令、设计决策映射、验证记录与已知限制。

## 2026-12-07 — v2.6.2 AI 指令去掉硬编码版本号

- `AI-INSTRUCTIONS.md` 的 `Current snapshot` 版本表替换为 `Version discipline`：不再存具体版本号，改为读 `00-Metadata/version-tracking.md` 的「当前快照」；保留五条不随版本漂移的规则（区分 stable / pre-release 线、artifact 存在 ≠ GA、a2ui 不在稳定 BOM、BOM 升级独立变更、查不到就说明查不到）。
- 至此版本事实只存一处（version-tracking），README 与 AI 指令都只做指针。

## 2026-12-07 — v2.6.1 README 版本段改为快照链接

- README「当前版本」不再硬编码版本号，只指向 `00-Metadata/version-tracking.md` 的「当前快照」，避免发版后两处不一致；同时补三条读法（查状态 / 查依据 / 换 BOM 前先读 V4）。

## 2026-12-07 — v2.6 README 面向人重写 + AI 指令补全 + 推送脚本

- **README 重写为面向读者**：结构改为「能解决什么问题 / 目录一览 / 从哪里开始 / 当前版本 / 来源与可信度 / 给 AI 助手用 / 维护者笔记 / 免责」；删掉「设为云端 AI 项目指令」等 AI 口吻步骤与本机环境提示正文（改为指向对应文档）。顺带修掉原「内容状态」表格被空行截断的问题（`05-Design-Tokens` 与 `06-Figma-Resources` 两行原本分裂成两张表）。
- **AI 面向内容归并进 `AI-INSTRUCTIONS.md`**（已有该文件，不另建重复文档）：新增 `Task → file` 导航表、`Current snapshot (2026-12-07)` 版本快照与两条由此派生的口径规则；文首注明 README 面向人、本文件才是对 AI 的约束；覆盖映射补注 2026-12-01 复核。
- **新增 `tools/push.sh`**：探测可用 GitHub 入口 IP（`curl --resolve`）后，用 `http.curloptResolve` 执行 fetch / rebase / push；支持 `--check` 与 `REMOTE_IP=` 覆盖；凭据取 `GITHUB_TOKEN` 或 `token.txt`。

## 2026-12-07 — v2.5.2 记录本机环境坑 + 复核 compileSdk 依据

- `00-Metadata/version-tracking.md` 新增「其它本机环境坑」：① `github.com` DNS 污染与 `-c http.curloptResolve="github.com:443:<IP>"` 绕过口径（含 2026-12-07 实测可用/不可用 IP）；② `gradlew` 在含中文路径下失败与 `java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain` 替代。
- `README.md`「重要前提」加一行本机环境提示，细节指向 version-tracking。
- `09-Sample-Apps/PrismGallery/README.md`：compileSdk 依据从 `ui-android-1.13.0.aar` 改为 `ui-android-1.13.1.aar`（实测 `minCompileSdk=37` / `minCompileMinorSdk=1` / `minAndroidGradlePluginVersion=9.1.0`，与 1.13.0 完全同值，故 37+2 的结论不变）。

## 2026-12-07 — v2.5.1 示例工程同步 BOM 2026.12.00 + 补充两项待核验

**示例工程（用户决定升级）**

- `09-Sample-Apps/PrismGallery`：`libs.versions.toml` 的 `composeBom` 2026.11.01 → **2026.12.00**（material3 仍 1.5.0、Compose 1.13.0 → 1.13.1），未改源码；README 版本表与来源注释同步更新。
- 构建验证：`:app:assembleDebug` **BUILD SUCCESSFUL in 1m 37s**（Gradle 9.8.1 / AGP 9.4.1 / JDK 21；5 executed / 31 up-to-date）。
- 注：本机 `./gradlew` 脚本在含中文的路径上会拼出 `D;\...` 而报 `Unable to access jarfile`，改用 `java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug` 可正常构建。
- `09-Sample-Apps/ExpressiveJournal` 是 HTML 文章站（无 Gradle 工程），不涉及依赖升级。

**文档**

- `README.md` 快速开始补第 6 步：推送前 `git fetch && git rebase origin/main`——远端 `sync-samples.yml` Action 会直推 `04-Official-Samples/` 索引，直接 push 会被拒。
- `00-Metadata/version-tracking.md` 待核验清单新增两项：① `material3-common`（1.0.0-alpha01，只出现在 alpha BOM）的定位；② 稳定线 BOM 桌面 artifact 与 Android 线版本错位（material3-desktop 1.3.2、adaptive-desktop 1.0.0、animation/foundation-desktop 1.7.0 vs Android 侧 1.5.0/1.3.0/1.13.1）。

**推送**

- v2.5 的 4 个提交首次推送被拒（远端 Action 新提交），已 rebase 到 `47c2cc6` 后推送成功；本地与 `origin/main` 同点。

## 2026-12-07 — v2.5 版本口径更新（Compose 1.13.1 / material3 1.6.0-alpha02）+ alpha02 API 回写

**版本事实（一手来源：官方 release notes 版本表 + Google Maven，2026-12-02 发布）**

- Compose 核心 **1.13.1** Stable（补丁；1.13.0 为 11-18）；material3 **1.5.0** Stable 不变，alpha 线进到 **1.6.0-alpha02**；`compose-bom:2026.12.00` 为稳定线（material3 1.5.0 + Compose 1.13.1）。
- 周边：Wear Compose 1.7.2 / 1.8.0-alpha05；`material3-a2ui` 1.0.0-alpha03；Jetpack XR Compose 1.0.0-rc01 与 `xr.compose.material3` 1.0.0-alpha18 未变。
- 回写：`00-Metadata/version-tracking.md`（2026-12-07 快照 + 核验通道两行）、`README.md`、`07-Development-Rules/compose-coding-rules.md`、`03-Android-Compose/compose-1-13.md`（新增第八节）、`00-Metadata/sources.yaml`。

**material3 1.6.0-alpha02 的 API 回写（alpha 线，不是 1.5.0 的行为）**

- **字阶 letterSpacing 修正**：`displayLarge` -0.2→-0.25、`titleMedium` 0.2→0.15、`bodyMedium` 0.2→0.25、`displayLargeEmphasized` -0.25、`bodyLargeEmphasized` 0.5。此前的「通行值 vs Compose 实现值」tracking 分歧由此闭合，写进 `05-Design-Tokens/typography.json` 的新键 `letterSpacing_fix_1_6_0_alpha02`。
- **形状**：`Shapes.full` / `Shapes.none` / `ShapeDefaults.Full` / `ShapeDefaults.None`，`CornerFull` / `CornerNone` 可经 `MaterialTheme.shapes` 覆盖；修复 `Shapes.copy()` 重置 increased 三档（`01-Foundations/shape-system.md`）。
- **焦点环**：`ComposeMaterial3RippleFlags.isBorderRendererFocusRingEnabled`（默认关闭），inset 焦点环迁 `BorderRenderer`；负 inset 按 `0.dp` 处理（`01-Foundations/interaction-states.md`）。
- **按钮组**：`ButtonGroupMenuState.Saver`，修复 overflow 菜单状态在配置变更后丢失（`02-Components/button-group.md`）。
- 未回写：文本框 prefix/suffix/placeholder 修复、TimePicker 无障碍修复、List/ListItem 性能项——纯缺陷修复，不对应设计规则。

**BOM 归属核实（2026-12-07）**：解析 `compose-bom:2026.12.00` 与 `compose-bom-alpha:2026.12.00` 的 POM 逐条比对——稳定线**不含** `material3-a2ui`，它只在 alpha BOM（=1.0.0-alpha03）。据此修正 `03-Android-Compose/a2ui.md` 原「BOM 2026.11.01 即可拿到 a2ui」的说法，改为 alpha BOM 或显式版本二选一；同时把 `material3.adaptive` 的稳定线（1.3.0）与最新 alpha（1.4.0-alpha03）在快照里分开记。

**站点**：`m3.material.io` sitemap 仍为 **385 页**（2026-12-07 实测），与 2026-12-01 基线一致；本轮**未做**全站内容级 diff（用户决定不跑 CDP 重抓）。

**边界与仍待核验**

- `HorizontalFloatingToolbar` 两重载、`expressiveDarkColorScheme()` 不存在——均在 1.6.0-alpha02 sources jar 上复验过；按用户要求继续等官方 API Reference 目视确认，两项在待核验清单里保持未勾选。
- 示例工程（PrismGallery / ExpressiveJournal）依赖未升级（用户决定），BOM 2026.12.00 只在文档层生效。

## 2026-11-22 — v2.4 版本口径更新（1.5.0 GA）+ 全站复核 + 新组件/桌面/A2UI

**版本口径（一手来源：release notes 版本表 + 正文条目 + Google Maven）**

- Compose Material3 **1.5.0 已 GA**（2026-11-18；1.6.0-alpha01 为下一轮 alpha），Compose 核心 **1.13.0 stable**（1.14.0-alpha01），`compose-bom:2026.11.01` 为稳定线。此前「RC artifact 存在 ≠ GA」「版本表滞后」的悬案由版本表 + 正文 + Maven 三方闭合。
- 升级前提（官方博客）：**Kotlin 2.2+、compileSdk 37.1**。
- 周边：Wear Compose M3 1.7.2、Jetpack XR Compose 1.0.0-rc01、`androidx.xr.compose.material3` 1.0.0-alpha18、`material3-a2ui` 1.0.0-alpha02。
- 回写：`00-Metadata/version-tracking.md`（新快照 + 待核验清单 3 项勾选）、`02-Components/expressive-components.md`（GA 复核）、`07-Development-Rules/compose-coding-rules.md`（稳定线/预发布线分开）。

**全站复核（375 → 385 页）**

- 2026-11-22 重爬全部 385 页并与 11-16 抓取逐页比对：**356 页无实质变化、19 页有差异、10 页新增、0 页消失**；8 页为 404/空壳。
- 高置信变化：Time pickers 四页新增 **Scroll time picker** 与 Expressive variants；`blog` / `develop` 新增 11-18 的 M3 1.5.0 stable 条目。
- 低置信变化（token 表折叠导致，未改数值）：shape corner-radius / spacing tokens / motion specs / color baseline 等 11 页，列为「待目视复核」。
- 新文件：`00-Metadata/site-changes-2026-11-22.md`；`site-map.md` 更新为 385 页、376 落点、8 空壳，并补 desktop / scroll-fields 行。

**新增内容页**

- `02-Components/scroll-fields.md`：官方四页核对（100/144/186dp 三档、48dp 目标、键盘映射、Compose `ScrollField`）。
- `01-Foundations/desktop.md`：桌面形态四页（多窗格/限宽、rail、side sheet、右键菜单、拖放/缩放、指针与键盘）。
- `03-Android-Compose/compose-1-13.md`：BOM 升级、state-based 文本字段迁移（含 before/after）、FlexBox/Grid 稳定与 Flow 退场、ConstraintLayout/MotionLayout 弃用、渐进模糊/多边形、M3 1.5.0 行为变更表。
- `03-Android-Compose/a2ui.md`：A2UI 协议 + 渲染器、库拆解、surface/catalog 结构、接入骨架、风险（Alpha）。

**修正与同步**

- `02-Components/date-time-picker.md`：补 Scroll time picker 变体与官方选型口径。
- `01-Foundations/xr.md`：删除「Compose 尚不支持 spatial dialog」的旧结论；补 XR Compose 1.0.0-rc01、XR 专用 M3 库、Glimmer、可点目标 48/56dp 口径。
- 索引与计数：README（385 页、16/35/11 篇、37 组件）、`01-Foundations/README`、`02-Components/README`、`03-Android-Compose/README`、`00-Metadata/sources.yaml`。

**示例与归档（最终状态）**

- `09-Sample-Apps/` 由用户清空，根 README 的示例行已删除。
- `06-Figma-Resources/android-compose/` 于 2026-11-22 移出仓库（240 个文件、27MB），归档位置与引用口径见 `06-Figma-Resources/README.md`。

**2026-11-22 决策追加**

- 删除根 README 的「09-Sample-Apps」表格行（示例工程已被用户清空）。
- `03-Android-Compose/adaptive-layout.md` 示例改为**五档断点**（600/840/1200/1600，左闭右开）+ **FlexBox**（含 `FlowRow/FlowColumn` 迁移写法）；导航示例改为五分支、单一 `NavHost`。
- 对 12 个「文本变短」页面做展开复核（点击 `expand_all` + 滚动 + innerText/textContent 双取样）：缺失行全部恢复，仅剩 `expand_all` / `Default, Light` 等控件标签。结论：**折叠渲染导致，未发现官方删除条目**；明细见 `00-Metadata/site-changes-2026-11-22.md` 第三节。

**仍待核验**

- XR / Watch 组件级 dp 规格表（XR 仅可点目标 48/56dp，Watch 仍无 dp 表）。
- 1.6.0-alpha01 的逐项实验注解（升级时按规则 V4 重跑）。
- token 表页面已复核（2026-11-22 展开取样，未发现官方删除；见 site-changes 第三节）。
- 设计令牌逐格对照完成（`05-Design-Tokens/crosscheck-2026-11-22.md`）：以 material3 **1.5.0** sources jar 为基准，字阶 30/30、形状 10/10、动效 12/12 全一致；修正 `colors.json` 中不存在于 ColorScheme 的 `shadow` 角色；三个 tracking 设计值/实现值差异保留双记录。
- 组件级抽样扩到 10 组：新增 Extended FAB（56/80/96）、Tabs、Chips、Menus；发现 **Tabs 设计 64dp vs Compose 渲染 72dp** 的实现差异，已写入 `02-Components/tabs.md`。
- 组件级核对继续扩到 18 组：新增 Divider（1dp）、Icon button（32/40/56/96/136）、Loading（48/38）、Progress（轨道 4dp、圆形默认 40）、Switch/Checkbox/Radio（32×52、18、20）；全部与 1.5.0 令牌一致；Snackbar 双行 64 vs 68 的实现差异已记录。
- 组件级核对接续扩到 23 组：新增 Tooltip（高 24 一致，内边距设计 8 vs 实现垂直 4/水平 8）、Bottom sheet（圆角 28、手柄 32×4）、Toolbar（64/16）、App bar（64/112；152 为 Compose baseline 值）、Card（12dp）；实现差异已写入对应组件页。
- 组件级核对扩到 28 组：新增 Text fields（56、图标 24 获源码证实）、Slider（XS 16/44×4）、Navigation drawer（360/56×336）、Lists（56/72/88）、Dialog（280/560）；Side sheet 未找到令牌，未核。
- 组件级核对扩到 34 组：新增 Split button（32/40/56/96/136）、Segmented（40/1/18）、FAB menu（关闭 56）、Bottom app bar（80，Compose 值）、Time picker（256/48/8/2/216×38）；发现 **Date picker modal 设计 524 vs Compose 568** 的差异，已写入 `date-time-picker.md`。
- 新增 `03-Android-Compose/implementation-deltas.md`：汇总已知设计值 vs Compose 实现差异（Tabs 64/72、Snackbar 64/68、Tooltip 内边距、Date picker 524/568）+ 变体/默认值差异 + 升级重查方法。
- 补「能力/口径缺口」：Side sheet 官方标 Compose Unavailable（无组件可核）、Carousel 用 keyline 比例无 dp 令牌、Docked date picker 无独立尺寸令牌；crosscheck 边界同步更新。
- 补最后三项佐证：Bottom app bar（Compose 80dp，注明仅实现值）、FAB menu（Close 56、item 56、间距 4/8、icon 20/24）、Search bar（56dp；docked 尺寸为设计值、无 Compose 常量）。
- 删除根目录误生成的 `CON`（内容是 git 凭据提示，非项目文件）。
- **归档移出仓库**：`06-Figma-Resources/android-compose/`（240 个文件、27MB，含 13MB APK 与试点/回归文档）移至 `D:\AI项目\安卓软件项目\android-compose-archive`；同步更新 README、`06-Figma-Resources/README.md`、`AI-INSTRUCTIONS.md` 与两处组件页引用。
- **删除本地记忆目录**：`.workbuddy/`（4 个 memory 文件，gitignored）整体删除。


## 2026-11-17 — v2.3 新增示例应用「时序」MD3Clock

**新增 `09-Sample-Apps/`**：知识库第一次带可运行代码。首个示例 `MD3Clock/` 是 5 页时间应用（闹钟 / 世界时钟 / 秒表 / 倒计时 / 日历），自包含 Gradle wrapper 与版本目录，可单独复制出去构建。

**为什么放这个示例**：文档只能说明「规范怎么说」，无法证明「按规范写出来能跑」。示例把 v2.1–v2.2 实证过的 API（`MaterialExpressiveTheme`、`MotionScheme.expressive()`、wavy progress、SplitButton、FAB menu、connected ButtonGroup、`ContainedLoadingIndicator`）全部落到真实界面，并在 README 里做「组件 → 知识库章节」映射，可反向核对。

**版本与来源**：material3 **1.5.0-rc01**（compose-bom-alpha 2026.11.00）、AGP 9.4.1（内建 Kotlin，不应用 `org.jetbrains.kotlin.android`）、Kotlin 2.3.21、compileSdk **37.2**、minSdk 26、JDK 17。版本目录 `gradle/libs.versions.toml` 每条都标注官方来源与查证日期，未凭空填版本。

**验证范围（不夸大）**：`assembleDebug` 通过、`TimeLogicTest` **11/11** 通过（下次触发、星期匹配、一次性闹钟日期、停用、格式化边界、半小时时区偏移）。**真机未测**：构建会话 `adb devices` 为空，滚动 / 断点 / 200% 字号均未在设备上验证，README 已如实标注 ⏳。

**发布**：Release `sample-md3clock-v1.0.0` 附 debug 签名 APK 与源码 zip。debug 签名仅供试装，不用于分发。

**边界说明（写进 README，避免误解）**：闹钟只是应用前台提醒，未注册系统 `AlarmManager`、无精确闹钟权限、无开机恢复；「校准」是 1.2s 交互演示，未连网络时间源；持久化只覆盖闹钟/城市/日程。

## 2026-11-16 — v2.2 字阶/动效实证 + 跟进最新约定

**用户约定**：Expressive 组件**不等 stable，直接跟进官方 Maven 最新版本**（写入 `00-Metadata/version-tracking.md`）。执行口径：读 `maven-metadata.xml` 定最新版本 → 下 `-sources.jar` 读注解 → 分层写结论（源码实证 ≠ GA）→ 每次升级重跑。2026-11-16 实测最新：material3 **1.5.0-rc01**（lastUpdated 20261104）、compose-bom-alpha **2026.11.00**，无更高版本。

**#9 扩展字阶（已勾选）**：从 `material3-1.5.0-rc01-sources.jar` 的 `TypeScaleTokens.kt` 实证 15 个 `*Emphasized` 样式名与数值。核心结论：**emphasized 与 baseline 的字号/行高完全相同，只改字重**（Regular 400→500，Medium/Bold 档→700），与官网「不要为强调改字号」一致。写入 `05-Design-Tokens/typography.json` 新增 `compose_values` 字段；与通行值在 letterSpacing 上的细微差异（-0.2 vs -0.25、0.2 vs 0.25）两者并存、不互相覆盖。

**#10 Expressive motion 差异（已勾选）**：`ExpressiveMotionTokens.kt` vs `StandardMotionTokens.kt` 源码实证——effects 完全相同（damping 1.0，stiffness 1600/3800/800）；差异全在 spatial（damping 0.9→0.8/0.6，stiffness 700→380/800）。无「推荐时长差异」，差异是弹簧参数。

**#8 21 个 physics 组件明细（保持待核验）**：源码只有弹簧令牌定义，无「默认走 physics 的 21 个组件」清单；官网 How it works 页只给数量。属官方未列出，不臆造，保持待核验。

**内部矛盾修复（同 v2.1 续）**：typography.md 语言高度 API 表述与勾选对齐；05-Design-Tokens/README.md 的「形状七档」改十档、「动效待核验」改为 spring 数值已获取；README「内容状态」的 `06-Figma-Resources/` 由「🚧 骨架 / 不含资源文件」改为「✅ 部分可用 / 19 张测量图已存档」，与 `asset-index.md` 对齐；删掉与 1/3 字节完全相同的 `date-pickers-2/4.png`（索引原本就注明「未存档重复文件」，文件残留属不一致）。

## 2026-11-16 — v2.1 依赖实证回写（来源分层，不改设计规范数值）

**来源分层**（遵循 `AI-INSTRUCTIONS.md` 与 `00-Metadata/version-tracking.md` 的「结论写法约定」）：
- 一手来源（可直接写结论，注明版本与日期）：Google 官方 Maven（`dl.google.com`）下载的 **BOM POM** 与 **material3 sources jar**；
- 实证来源（写「已实证」，不冒充官方规范）：本机 Gradle 编译、两轮真机联调（手机 Redmi / 平板 OPPO）；
- 次级来源（周报/社区）仍只用于定位，不 upgrade 为结论。

**版本追踪（`00-Metadata/version-tracking.md`）**
- 新增 2026-11-16 核验行：官方 Maven 上 `compose-bom-alpha:2026.11.00` 的 POM 明确列出 `androidx.compose.material3:material3 = 1.5.0-rc01` 与 `...adaptive:adaptive = 1.4.0-alpha03`（一手来源，下载 POM 读取）。
- **冲突保留**：官方 release notes 版本表快照（2026-11-14）仍是「1.4.0 stable / 1.5.0-alpha29、RC 列空」。本次只写「Maven 上存在 rc01 artifact」，**不把 rc01 写成 GA 或 stable**，GA 状态仍待人工确认。
- 待核验清单勾掉 3 项：`1.5.0-rc01` 的真实发布状态（确认 artifact 存在，非 GA）、Expressive 组件 experimental 注解逐项清单、AGP 9 内建 Kotlin 与 compileSdk 要求。

**Expressive 组件（`02-Components/expressive-components.md`）**
- 按 1.5.0-rc01 sources jar 的注解实证逐项标注：Wave 进度 / FloatingToolbar / ToggleButton / ButtonGroup 等类**无** `@ExperimentalMaterial3ExpressiveApi`（已转正）；`LoadingIndicator` / `ContainedLoadingIndicator` 与 `MaterialShapes` 家族**仍标注**该注解。写清「以 1.5.0-rc01 sources 为准，升级需重查」。
- 明确区分：注解状态来自源码（可写结论），真机编译通过只是「已实证」。

**API 名称纠错（编译实证，来源：官方 sources jar + 两轮真机编译）**
- `02-Components/menus.md`、`03-Android-Compose/components-api.md`：`menuAnchor()` 的参数类型在 1.5.0-rc01 是 **`ExposedDropdownMenuAnchorType.PrimaryNotEditable`**，不是 `MenuAnchorType`；原表「1.3 后需要 MenuAnchorType」更新为「1.5.0 起为 ExposedDropdownMenuAnchorType」。
- `03-Android-Compose/adaptive-layout.md`：`WindowWidthSizeClass` 自 material3-adaptive 1.4.0-alpha03 起来自 **`androidx.window.core.layout`**（不再是 `androidx.compose.material3.adaptive`），枚举值为大写 `COMPACT / MEDIUM`；原代码段修正并注明「建议改用五档断点，见 `01-Foundations/layout.md`」。
- `02-Components/button-group.md`、`02-Components/segmented-button.md`：源码中组形态用 `ButtonGroupDefaults.connectedLeading/Middle/TrailingButtonShapes()`；纠正文案中「ButtonGroup 需 @OptIn」为「按 1.5.0-rc01 sources 该类无实验注解」。

**编码规则（`07-Development-Rules/compose-coding-rules.md`）**
- V1 示例补 2026-11-16 实证：AGP 9.0 起内建 Kotlin，**不再应用 `org.jetbrains.kotlin.android` 插件**（编译实证 + kotl.in 官方说明）；Compose 1.13.0-rc01 要求 compileSdk ≥ 37.1（实测 37.2），需显式声明 JUnit 依赖（AGP 9 不再隐式提供）。
- 不修改 V2 的「版本号只从官方来源取」原则；新增的 alpha BOM 只作为「Expressive 预发布线选项」注明，不作为稳定线推荐。

**内部矛盾修复（2026-11-16）**
- `01-Foundations/typography.md:137` 原写「Compose 语言高度 API 尚未确认」，与 `version-tracking.md` 已勾项冲突 → 改为「生效走 `lineHeight` 随配置适配，非独立 Local* API；30 档数值仍待核验」，两处一致。
- `05-Design-Tokens/README.md` 原写「形状七档」「动效待核验」→ 按已核实数据改为「形状十档」「动效 spring 数值已获取（motion.json verified: true）」。属文档同步，未引入新结论。

**设计规范数值不动**：`01-Foundations/layout.md` / `spacing.md` 等页面的 412/360dp、16/24dp、8dp 基线等为官方原值，本轮真机仅验证，未改动。

## 2026-11-16 — v2.0 全站抓取（375 页）后全面重构

**抓取**
- 用 headless Chrome + CDP 渲染 sitemap 全部 **375 个 URL**，取 `innerText` 后落盘（219 万字符，0 失败）。6 个页面实际 404（`whats-new-at-io26`、`material-is-compose-first`、`building-with-m3-expressive`、`m3-expressive-motion-theming`、`blog/get-started`、`blog/search.html`），已单列。
- 生成 `00-Metadata/site-map.md`：375 个页面逐条映射到知识库文件，含每页正文字符数与失效标记。

**01-Foundations 由 7 篇扩到 15 篇**（新增 8 篇）
- `spacing.md`：8dp 基线、18 个 system token 全表（`space0`→`space900`）、组件属性命名从 `-space` 迁到 `padding/margin/gap`、RTL 与 200% 字号不缩间距。
- `icons.md`：四轴（weight / fill / grade / optical size）、四档尺寸、24dp 网格里 20dp 活区 + 2dp padding、keyline 四形、48dp 触控目标。
- `layout.md`：**五档断点 600 / 840 / 1200 / 1600dp**（左闭右开）、compact 边距 16dp 其余 24dp、固定窗格 360dp（expanded）与 412dp（large/xl）、三种 canonical layout、RTL 镜像规则。
- `interaction-states.md`：state layer **hover 8% / focus 10% / press 10% / drag 16%**，图层视觉 40dp 而热区 48dp，每屏最多一个 hover/focus/pressed。
- `content-design.md`：UX 写作、通知文案长度上限、alt text、译文膨胀 1.5 倍、文本缩放下限 200%。
- `design-tokens.md`：`md.ref.*` → `md.sys.*` → `md.comp.*` 三层与使用边界。
- `watches.md` / `xr.md`：Wear（屏宽 192dp 起、纯黑背景、Tiles 不滚动）与 XR（面板 1024×720dp、深度 0.75–5m、目标 56dp）。

**既有页面修正（按官网原文）**
- `color-system.md`：补 HCT 机制、三档对比度、动态取色两源、advanced 三动作。**推翻「配对色保证 3:1」**——只有 `on*` 与父色有保证。
- `typography.md`：补字体家族与 editorial treatments。
- `shape-system.md`：补 shape morph——内置会 morph 的只有 standard button group 与 loading indicator，归 expressive motion，Web 暂不可用。
- `elevation.md`：补「surface container 色阶与 elevation **不绑定**，但重叠容器必须用不同 color role」、scrim 固定 32%。
- `motion.md`：补 how-it-works、**六种转场模式**（container transform / forward-backward / lateral / top level / enter-exit / skeleton）、reduced motion 时连 shape morph 都要禁用。
- `design-principles.md`：删除无法溯源的「三原则 + 优先级」表述，改用可用性五维度与定制化边界。
- `accessibility.md`：补辅助技术与包容性设计；对比度 tone 差 40 保 3:1、差 50 保 4.5:1。

**02-Components 由 29 篇扩到 34 篇**（补 `app-bars` / `icon-buttons` / `extended-fab` / `divider` / `navigation-bar` / `navigation-rail` / `navigation-drawer`，官方 36 组件全覆盖）。这一轮最重要的几处纠错：
- **Navigation 三件套已不再推荐**：baseline nav bar / nav rail / navigation drawer 被 flexible nav bar、collapsed/expanded rail 取代；目的地下限是 **3**（2 个必须用 tabs），80dp 高度等旧数字无官方出处。
- **Segmented button 官方已标不再推荐**，改用 connected button group；button group 组间距 XS 18 / S 12 / M-L-XL 8dp，connected 全档 2dp。
- **Tabs**：indicators 3dp 只属 Primary，**Secondary 是 2dp**；「>4 即拥挤」而非 5–7。
- **Toolbars 不是 TopAppBar**：官方有独立的 docked/floating toolbar，TopAppBar 四变体已迁到 `app-bars.md`。
- **Carousel 现为六种布局**（新增 uncontained multi-aspect ratio），不是两种。
- **Menus 左右内边距 12dp**；菜单项**可以**有 supporting text。
- **Text fields 容器高 56dp**（target size），「4dp 圆角」并无官方出处。
- **Snackbar 有动作时不能自动消失**（`SnackbarDuration.Indefinite`），不是「停留更久」。
- **Slider 颜色角色**里没有 `surfaceContainerHighest`，官方是 `inverseSurface / inverseOnSurface / primary / onPrimary / secondaryContainer / onSecondaryContainer`。
- **Dialog 宽度 280–560dp**；full-screen dialog 是唯一允许叠加的对话框。

**其它**
- `03-Android-Compose/platforms.md`：四平台维护状态（Compose 积极开发 / MDC-Android 维护模式且 1.14 为终版 / Flutter 无 Expressive / Web 维护模式）+ 能力差异表。
- `00-Metadata/blog-index.md`：110 篇博客全量索引 + 20 条「仍然有效」结论 + 明确的过期清单（M2 时代教程禁止引用）。

## 2026-11-15 — v1.11 补完剩余 5 个组件，组件层收口

**新增 5 篇（官方原值）**
- `carousel.md`：左右 16dp / 上下 8dp / 元素间 8dp / **项圆角 28dp**（extraLarge）/ Small 项宽 40-56dp；Contained 与 Uncontained 两种布局。
- `side-sheet.md`：**最大宽度 400dp**、左右内边距 24dp、顶部元素间距 12dp、**底部操作区 72dp（上 16 / 下 24dp 给手势条留位）**；Modal 与 Docked 两形态。
- `split-button.md`：确认 **M3 无此组件、Expressive 新增**；官方 Anatomy 硬规则「后段必须是菜单图标」；**五档尺寸全部取得**（XS/S/M/L/XL 容器高度 32/40/56/96/136dp，含各段内外边距、图标尺寸与三种状态下的内圆角）。修正了初版基于扁平化文本的错位推断，并写明正确读法（按 `token-value-swatch` 节点取值，不要整页复制文本）。
- `fab-menu.md`：**只有一个变体**、三套颜色组（Primary/Secondary/Tertiary）、**关闭按钮始终 56dp**。
- `loading-indicator.md`：与 Progress indicator 的区别（无进度概念）、Default / Contained 两配置、**形状容器 38dp / 占位 48dp**（差值就是必要边距）。

**一个组件消失了**
- **Banner 已不在当前 M3 组件目录**：`/components/banners` 与 `/components/banner` 均 404，组件索引页也无此项。已从「尚未覆盖」清单移除并注明不要再引用历史文档里的 banner。

**收口**
- `02-Components/` 现为 29 篇内容页，M3 主要组件 + Expressive 三个新增组件均有独立页面。
- 索引页把「尚未覆盖」改为说明性小节。

## 2026-11-15 — v1.10 补 5 篇组件 + 官方示例索引 + workflow 改造

**新增 5 篇**
- `tooltip.md`：Plain（24dp 高 / 8dp 内边距，`inverseSurface` 系）与 Rich（上 12 / 下 8 / 左右 16dp，最多 2 个按钮）；重点写了「tooltip 里的信息不能是必需的」这条无障碍硬约束。
- `date-time-picker.md`：日期三变体（Docked / Modal / Modal input）+ 范围；时间两变体（Dial / Input）。时间选择器尺寸为官方原值：容器内边距 24dp、时间选区 96×80dp（24 小时制 114×80dp）、上下午选区竖排 52×80 / 横排 216×38dp。
- `segmented-button.md`：40dp 高 / 1dp 描边 / 最小 12dp 内边距 / 8dp 间距 / 48dp 触控目标；**密度每档减 4dp 且只作用于高度**。
- `button-group.md`：两个变体来路不同 —— **Standard 是 Expressive 全新组件，Connected 就是 segmented button 的进化版**；说明 Standard 用 shape morph 表达交互。
- `swipe-to-dismiss.md`：**官方组件目录里没有该组件的 Specs 页**（实测请求无内容），因此以 Compose API + M3 通则整理，重点写「滑动是快捷方式而非唯一入口」「必须可撤销且撤销窗口内软删除」。

**04-Official-Samples 改为索引而非镜像**
- 实测上游 `android/compose-samples` 当前为 **1017 文件 / 约 106MB**（Jetsnack 32MB、Jetchat 23MB、Reply 21.5MB 均为图片资源），整体镜像会让知识库仓库膨胀且必然过期。
- 改为记录 pinned commit（`25631e8`）+ 六个示例的文件数 / Kotlin 数 / 体积 / 主题入口路径，附「怎么按路径取单个文件」的命令。
- 新增 `compose-samples.manifest.json`（机器可读）与 `.github/scripts/sync_samples.py`。

**workflow 改造**
- `sync-samples.yml` 从「clone 整个仓库再提交」改为「调 API 只更新元数据」，两条 `git` 之外的破坏性风险（大体积提交、浅克隆残留）一并消除。
- README 的两张表用 `<!-- BEGIN GENERATED -->` 标记，由脚本自动重写；`focus` 字段人工维护不被覆盖。
- 脚本本地验证通过：6 个示例、1017 文件、主题路径优选规则（designsystem > 非 tv/wear 的 ui/theme > 其它）。

## 2026-11-15 — v1.9 补 Slider / Progress / Badge，并首次提交 Git

**新增三页（数值均为官方 Measurements 原值）**
- `slider.md`：五档尺寸全部记录 —— 轨道高 16/24/40/56/96dp、handle 高 44/44/52/68/108dp、**handle 宽仅 4dp**（Expressive 是细竖条而非圆点）、轨道圆角 8/8/12/16/28dp、数值标签容器 44×48dp。
- `progress-indicator.md`：四个维度分开（行为 / 形状 / 厚度 / 样式）、代际差异（**可调厚度与 wavy 仅 Expressive**）、默认 4dp 厚度且**距屏幕边缘内缩 4dp**、环形与线性的 token 已统一（旧的分套配置不再推荐）。
- `badge.md`：small 6dp/3dp 圆角、large 单位数字 16dp、最大 16×34dp、偏移 small 6×6 / large 14×12、与文字容器间距 4dp；颜色为 `error`/`onError`（静态色，不随品牌色变化）。

**仓库**
- 完成 `git init` 与首次提交，纳入版本管理。

## 2026-11-15 — v1.8 攻下两个老问题：十档形状 + 弹簧原始值

**方法上的两个突破**
1. **`innerText` → `textContent`**：官网把档位值放在折叠面板里，`innerText` 只返回可见文本，`textContent` 连隐藏节点一起返回。换成 textContent 后形状十档当场就出来了。
2. **GitHub Contents API 取源码**：`raw.githubusercontent.com` 与 `android.googlesource.com` 在本机都不通，但 `api.github.com` 可达，用 `Accept: application/vnd.github.raw` 可直接拿到 `androidx/androidx` 的原始文件。

**形状：七档 → 十档（重大修正）**
- 官网原文「ten styles」，M2 是 3 档（按容器尺寸），M3 是 10 档（按圆角圆润程度）。
- 完整档位：None 0 · XS 4 · S 8 · M 12 · L 16 · **Large increased 20** · XL 28 · **Extra large increased 32** · **Extra extra large 48** · Full。
- 新增非对称说明：对称与非对称共用同一套十档，官方命名有 `extraSmallTop` / `largeTop` / `extraLargeTop` / `largeStart` / `largeEnd`。
- 记录 `Shapes`（五槽位）与 `MaterialShapes`（morph 形状库）不是一回事。
- `shapes.json` 重写为十档 + 非对称 + 已验证的组件默认值（按钮方角 12/16/28、按下 8/12/16、Chip 8、Dialog 28）。

**弹簧：12 组 damping / stiffness 全部到位**
- Standard：spatial 0.9 / (1400 · 700 · 300)，effects 1.0 / (3800 · 1600 · 800)
- Expressive：spatial 0.6·0.8·0.8 / (800 · 380 · 200)，effects 同 Standard
- 三条从数值直接读出的结论：effects 阻尼恒为 1.0（数学上不可能过冲）；spatial 欠阻尼 0.6-0.9；两个 scheme 的 effects 完全相同，Expressive 的「活力」全部来自 spatial。
- `motion.md` 与 `motion.json` 同步，`version-tracking.md` 勾掉两项待核验。

## 2026-11-15 — v1.7 再补 3 篇：Bottom Sheet / Search Bar / Selection Controls

**`bottom-sheet.md`**
- 官方测量：宽度撑满但**最大 640dp**；窗口 > 640dp 时改为上、左右各 56dp 边距（手机上贴边、平板上变悬浮面板）；默认上边距 72dp；拖拽手柄居中、上下内边距 22dp；高度可变。
- 区分 Modal / Standard 两种形态，`sheetState.hide()` 再改状态的关闭写法，`skipPartiallyExpanded` 的取舍。

**`search-bar.md`**
- 官方已定论：Expressive 下 **divided 样式「Not recommended. Use contained.」**，新项目只做 contained。
- 官方测量：容器 56dp 高、**最小 360dp / 最大 720dp**；左右内边距**未聚焦 24dp → 聚焦 12dp**（Expressive 聚焦展开）；图标与文字间距 4dp；Avatar 30dp。
- 标出 Compose 侧 search API 近期有拆分（SearchBar / DockedSearchBar / Expanded*），用前需确认版本。

**`selection-controls.md`（Switch + Checkbox + Radio 合一）**
- 三者的选择判断：Switch 立即生效、Checkbox 先勾后提交、Radio 少量互斥。
- 官方测量：Switch 52×32dp、描边 2dp、handle **未选中 16 → 选中 24 → 按下 28dp**、状态层 40dp；Checkbox 容器 18dp + 2dp 圆角 + 三态；Radio 图标 **20dp**（与 Checkbox 的 18dp **不对称是官方的**）；三者触控目标均 48dp。
- 记录命名变更：官方称 **Handle**，旧文档的 thumb 是同一个东西。
- 给出 `toggleable(role=...)` / `selectableGroup()` 的正确写法，避免重复触发与读屏读不出组关系。

## 2026-11-15 — v1.6 补 4 个组件页 + 弹簧曲线补齐

**新增组件页**
- `snackbar.md`：结构与颜色角色（`inverseSurface` / `inverseOnSurface` / `inversePrimary`）、五种配置形态、`showSnackbar` 挂起语义与 `SnackbarResult` 撤销模式、不参与 elevation 分级的说明。
- `fab.md`：三变体与代际差异（**Medium 仅 Expressive**；**Small 官方标注不再推荐**）、Expressive 的颜色命名变更（原 primary 实为 `primaryContainer`）、状态层 8%/10% 与 hover 时 elevation 3→4、状态层颜色须与图标色一致。
- `chips.md`：四种 Chip 的分工与**尺寸全为官方原值**（32dp 高 / 8dp 圆角 / 18dp 图标 / 16dp 或 8dp 内边距 / 元素间 8dp；Input Chip 头像 24dp、12dp 圆角、关闭图标目标 ≥48dp）、各变体颜色角色、`Dragged` 状态。
- `tabs.md`：Primary/Secondary 两变体、**指示器四条参数**（3dp 高 / 左右各缩进 2dp / 全圆角 / 最短 24dp）、容器 48dp（纯文字）与 64dp（图标+文字）、固定 vs 可滚动阈值、与底部导航和 Filter Chip 的边界。

**动效补齐**
- `motion.md` 增加官方 Web 转换表：12 条弹簧的等效 cubic-bezier 与时长（Expressive fast/default/slow spatial = 350/500/650ms 等），并点出「spatial 曲线 y 值 >1 即过冲」「Standard 三档曲线相同只改时长」。
- 补平台支持差异：Compose 可用、MDC-Android **未进组件**、Web 用曲线模拟。
- 说明复合令牌 = damping + stiffness 两个原始令牌组合；原始数值未在 DOM 中，仍列待核验。
- `05-Design-Tokens/motion.json` 增加 `web_curves` 与 `platform_support`。

## 2026-11-14 — v1.5 层级分级按官方 Tokens 页修正

**修正 `01-Foundations/elevation.md`**
- 补上官方原文前提：**「Surface tint color is deprecated. Use elevation level tokens (0–5) instead.」** 以及 **「Elevation has no shadow or value of its own by default.」**
- 重新界定职责：elevation 只管 **z 轴堆叠关系**，视觉层级靠 surface container 色阶，两者不要混用。
- 按官方组件分级表重写 Level 0-3 的组件清单，并标注 **Level 4 / 5「not assigned as resting level」**，只在 hover / focus 时临时抬升。
- 纠正此前错误：**模态 Dialog 是 Level 3（6dp），不是 5**；**Menu 是 Level 2（3dp），不是 3**；Navigation drawer（模态）是 Level 1；Snackbar 不在分级表里（用 inverse surface）。
- 同步修正 `02-Components/dialogs.md` 与 `menus.md` 中的层级引用。

**形状**
- 核对 `styles/shape/shape-scale-tokens` 当前指向的是 Shape morph 页，**七个档位的 dp 值仍未在 DOM 中以文字呈现**，`shape-system.md` 的 4/8/12/16/28 继续标为通行值。

## 2026-11-14 — v1.4 动效范式与按钮规格按 Specs 页核验

**核验方式**：Chrome 157 headless + CDP，直接读 `Runtime.evaluate('document.body.innerText')`，比 42MB 原始 DOM 干净得多。

**动效：范式已变更（这是本轮最重要的发现）**
- 官网原文：M3 Expressive 引入 **motion physics（弹簧）系统，正在取代 easing + duration**；旧的 easing/duration **「is no longer maintained」**，仅保留给平台转场。
- `01-Foundations/motion.md` 重写：以弹簧为主，讲清两条轴（spatial 会过冲 / effects 不过冲）× 三档速度（fast/default/slow）、令牌命名 `md.sys.motion.spring.{speed}.{type}`、scheme 在产品层指定、跨设备数值不同但相对关系不变、与 Compose springs 兼容。
- 补齐 easing 六个令牌的 Android/CSS 原文值（含 emphasized 在 CSS 上无对应、需用 standard 兜底的坑）。
- 补齐 16 个 duration 令牌（short1-4 / medium1-4 / long1-4 / extra-long1-4 = 50→1000ms）及官方示例配对。
- `05-Design-Tokens/motion.json` 由空壳变为完整令牌表，并标注 `spring: current` / `easing_duration: legacy`。

**按钮：规格页给出的信息比之前多得多**
- 新增「两代能力」对照：**Toggle 按钮、XS/M/L/XL 尺寸、Square 方角形状都只在 M3 Expressive 存在**，M3 只有 default + Small + Round。
- 新增圆角表：圆角按钮全档 Full；方角按钮 12/12/16/28/28dp；**按下态 8/8/12/16/16dp**（形状 morph），并写明圆形与方角按钮的按下形状必须一致、Toggle 静止态在圆/方之间切换。
- 新增五种样式的容器色/内容色对照表（此前只有模糊描述），以及 Toggle 未选中/选中两套颜色。
- 补充官方规则：容器与文字 ≥ 3:1 时允许换别的颜色角色；Elevated 默认 elevation 1、禁用 0；XS/S 图标按钮触控目标必须 ≥ 48dp。
- 标注：Small 的 40dp 高度仍属通行值（官方以图片呈现，未取到文字）。

## 2026-11-14 — v1.3 色彩角色清单按官网原文修正

**核验方式**：web-access skill 的 CDP 通道（Chrome 157）。该页 headless Edge 会 `ERR_TIMED_OUT`，用 Chrome CDP 正常。

**修正**
- `01-Foundations/color-system.md` 重写角色清单，按官网原文：**26 个标准角色分六组**（primary 4 / secondary 4 / tertiary 4 / error 4 / surface 8 / outline 2）。
- 把原先混在「角色」里的一堆项拆出去，归为 **add-on 角色**（Fixed 12 个 + surfaceDim/Bright 2 个 + inverse 3 个），并写上官网态度：大多数产品不需要，不确定就是不需要。
- 新增官网明确、此前遗漏的规则：
  - **Container 是填充色，不能用于文字或图标**。
  - **error 是静态色**，不随 dynamic color 变化，但仍随浅色/深色适配。
  - **Outline 四条禁令**：分隔线用 `outlineVariant`；卡片等多元素组件边框用 `outlineVariant`；可点击边界必须用 `outline`（3:1）；Chip/Button 边框用 `outlineVariant` 的前提是内部内容已达 4.5:1。
  - **跨断点 surface 映射不变**：正文 `surface`、导航 `surfaceContainer`。
  - `surfaceDim` / `surfaceBright` **保持相对明度**，反转方式与 surface 不同。
- `05-Design-Tokens/colors.json` 结构重做：`groups`（26 个）+ `add_on_roles` + `functional_colors`（scrim/shadow）+ `rules`，`verified` 标为 `taxonomy_only`。

**工具侧结论**
- web-access skill 的 CDP 通道可用，但其 `cdp-proxy` 在「手动调试端口」兜底模式下有缺陷（拼出的 WS URL 缺 browser id），且本机全局 `http_proxy` 会拦截 localhost 请求。绕过方式见 `00-Metadata/version-tracking.md`。

## 2026-11-14 — v1.2 浏览器核验修正

**核验方法突破**
- 确认 `m3.material.io` 与 `developer.android.com` 可以用 **headless 浏览器 `--dump-dom`** 渲染出正文（WebFetch 与 curl 都只拿到标题 / 报 fetch failed）。
- 方法与实测结果写入 `00-Metadata/version-tracking.md`，含命令模板、超时页面的处理、以及哪些源仍然不可用。

**据此修正的内容**
- `01-Foundations/typography.md` 重写：
  - 纠正「15 档字阶」为 **30 档 = 15 baseline + 15 emphasized**（官网已确认）。
  - 新增 Emphasized 使用规则：用于已有字重的文字；可与 weight 同用；baseline 与 emphasized 可用不同字体。
  - 新增**语言高度（Language height）**一节：中文属 Medium 类，行高约 +7%；固定高度组件不会自动适配，会出现文字重叠。
  - 补官网明确警告：不要为强调改字号，会影响组件渲染与重排。
- `05-Design-Tokens/typography.json`：新增 `scale_structure` 与 `language_height`，`verified` 标记为 `structure_only`（结构已核，数值未取到）。
- `00-Metadata/version-tracking.md` 版本快照改为以官方版本表为准：**material3 稳定版 1.4.0，最新 alpha 1.5.0-alpha29（表内日期 2026-09-23），RC 列为空**。
- 记录一处冲突：社区周报称 1.5.0-rc01 已发布，但官方版本表 RC 列为空，`1.5.0-rc01` 仅出现在文档代码示例中——标注为待确认，不写成结论。
- 待核验清单勾掉一项、新增两项（30 档数值、语言行高的 Compose API）。

## 2026-11-14 — v1.1 内容填充

**基础层 `01-Foundations/`（7 篇全部完成）**
- 设计原则：M3 三条原则、从任务到组件的推导顺序、一致性边界、Expressive 三问。
- 色彩系统：完整角色表（含 Fixed 组）、配对硬规则、dynamic color 与 fallback、对比度阈值。
- 字体系统：15 档字阶表、按用途选样式、文本缩放约束。
- 形状系统：七档形状、Compose `Shapes` 只有五档这一限制、Expressive 形状变化。
- 层级：Level 0-5、M3「用色表达层级」与表面色阶映射、深色主题限制。
- 动效：四类目的判断、时长区间、缓动选择、Transition 用法、减少动态效果。
- 无障碍：四条硬指标、语义写法、焦点顺序、颜色非唯一载体。

**规则层 `07-Development-Rules/`（3 篇）**
- `android-ui-rules.md`：A-G 七组决策规则，末附冲突优先级（可用性 > 无障碍 > 一致性 > 表现力）。
- `compose-coding-rules.md`：依赖版本、分层结构、状态归属、性能、API 稳定性、测试六类约束。
- `ui-review-checklist.md`：区分为阻断项 / 应修项 / 建议项，每项附验证方法。

**组件层 `02-Components/`（9 篇）**
- 完成 buttons、cards、dialogs、text-fields、navigation、lists、menus、toolbars、expressive-components。
- `buttons.md` 定为完整体例。
- `toolbars.md` 纠正一个常见误解：M3 没有 "Toolbar" 组件。

**实现层 `03-Android-Compose/`（8 篇）**
- material-theme、color-scheme、typography、components-api、navigation、animations、window-insets、adaptive-layout。
- `components-api.md` 提供设计稿名称 → Compose 类名对照表与参数通用约定。

**元数据与令牌**
- `sources.yaml`：新增官方博客、API reference、BOM mapping；新增 `secondary_sources` 分区并明确「只用于定位，不作结论」。
- `version-tracking.md`：记录 2026-11-14 版本快照、核验方法局限（官网正文抓不到）、待核验清单。
- `glossary.md`：扩充为设计系统 / Android 平台 / Compose 编码 / 状态四类。
- `05-Design-Tokens/`：确立「颜色不存值，结构存值」；字阶与形状填值；动效只登记令牌族。
- `README.md`：新增内容状态表与阅读路径。

**记录的重要事实变更**
- Material Android 已转为 **Compose-first**，Material Views（MDC-Android）1.14.0 为最后一个稳定版本。
- material3 已到 1.5.0-rc01，M3 Expressive API 在 1.5.0 线逐步转正；稳定线 BOM 仍为 2026.08.00。
- Compose 1.12 要求 compileSdk 37 / AGP 9.2.0+。

## 2026-10-30 — v1.0 initial structure
- 建立官方来源索引、AI 指令、基础规范和组件主题模板。
- 加入 Compose 示例同步工作流。
- 所有主题细节均需按官方来源持续核验；模板不是 Google 官方原文。
