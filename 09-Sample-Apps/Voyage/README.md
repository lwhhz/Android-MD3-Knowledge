# Voyage（行迹）

> 位置：`09-Sample-Apps/Voyage/`
> 定位：知识库的**真实产品形态** Android 范例——一个可运行的旅行行程 App，同时内置 37 个官方组件的规范目录。
> 建立时间：2026-12-10

| 首页 | 行程 | 规范目录 | 规范详情 |
|---|---|---|---|
| ![首页](docs/shot-01-home.png) | ![行程](docs/shot-02-trips.png) | ![规范目录](docs/shot-03-spec.png) | ![规范详情](docs/shot-04-spec-detail.png) |

| 新建行程 | 日期范围 | 行程详情 | 添加日程 |
|---|---|---|---|
| ![编辑器](docs/shot-06-editor.png) | ![日期](docs/shot-07-datepicker.png) | ![详情](docs/shot-08-trip-detail.png) | ![添加日程](docs/shot-11-add-item.png) |

> 截图来自一加平板 OPD2409（Android 16 / API 36，横向 1292 × 914dp）。设备使用深色 + 动态取色，颜色会随系统壁纸调色板变化；浅色主题请运行后在设置里切换。

## 1. 这个范例要证明什么

| 目标 | 怎么落地 |
|---|---|
| 真实产品，不是组件拼盘 | 首页 → 行程列表 → 行程详情（日程/清单/备注）→ 编辑器，完整走通新建、编辑、勾选、删除撤销 |
| 规则能落到代码 | 语义色角色、4dp 间距、形状档位、edge-to-edge、四态、48dp 触控目标、200% 字体约束 |
| 规范可查、可对照 | 内置「规范」页：37 个官方组件全收录，18 个有活示例 + 规格 + Do/Don't + 来源 |
| 设计值与实现值分开 | Tabs 64/72dp、Snackbar 64/68dp、Date picker 524/568dp、Tooltip 8/4dp 都在规格表里分列 |
| 版本可追溯 | 依赖版本只从 `00-Metadata/version-tracking.md` 与已验证的 PrismGallery 版本目录取 |
| 零网络、零权限 | 不申请网络/存储/定位权限；示例数据与插画全部本地生成 |

## 2. 功能清单

**首页**
- LargeTopAppBar + 搜索入口 + 「即将出行」行程卡 + 灵感横向列表 + 推荐目的地网格
- 载入 / 空 / 错 / 有内容四态；空态给新建 CTA

**行程**
- 全部 / 即将出发 / 进行中 / 已结束 FilterChip（选中态带勾，不只靠颜色）
- 出发日期 / 名称 / 完成度排序
- Adaptive 网格（手机 1 列、平板 2 列）
- 新建行程 FAB

**行程详情**
- 封面插画、日期范围、同行人数、完成进度
- 日程 / 清单 / 备注三个 Tab
- 日程按天分组；条目可勾选完成、点开底部面板看详情、左滑删除 + Snackbar 撤销
- FAB 打开「添加日程」底部面板：日期、标题、时间、类别、备注，带字段校验
- 清单可增删勾选；备注可编辑保存
- 删除整条行程二次确认

**编辑器**
- 标题、目的地下拉、日期范围（DateRangePicker）、同行人数 stepper、备注
- 标题为空时字段级错误；未保存返回时二次确认

**发现**
- 关键词搜索（名称 / 地区 / 简介 / 标签）+ 标签筛选
- Adaptive 目的地网格；空结果给「清除筛选」

**规范**
- 37 个组件，按操作 / 沟通 / 容器 / 导航 / 选择 / 输入分组
- 搜索 + 分类筛选 + 覆盖度标记（深做 / 简版 / 收录）
- 详情页：活示例、关键规格、Do/Don't、无障碍、API 状态、「在范例中查看」、来源与核验日期

**设置**
- 浅色 / 深色 / 跟随系统
- 动态取色开关（API 31+）
- standard / expressive 动效切换
- 模拟加载失败、重置示例数据

## 3. 导航与自适应

- 四个一级目的地：首页、行程、发现、规范；设置在顶栏入口。
- Compact（<600dp）：底部 `NavigationBar`；Medium 及以上：侧边 `NavigationRail`。
- 一级导航使用 `popUpTo(startDestination) { saveState } + launchSingleTop + restoreState`，切换不重建返回栈。
- 宽屏内容限宽 840dp 并居中，避免正文被拉成全宽长行（`03-Android-Compose/adaptive-layout.md`）。
- 当前 v1 用「Adaptive 网格 + 详情路由」；`ListDetailPaneScaffold` 双栏列为后续迭代（见已知限制）。

## 4. 规范目录：37 个组件

**深做 18（活示例 + 规格 + Do/Don't + 无障碍 + 来源）**

App bars、Navigation bar、Navigation rail、Buttons、Icon buttons、FAB、Cards、Chips、Lists、Tabs、Text fields、Search、Dialogs、Bottom sheets、Date pickers、Time pickers、Snackbar、Carousel。

**简版 8（规格 + 来源，不做演示台）**

Badges、Divider、Progress indicators、Switch、Checkbox、Radio button、Segmented button、FAB menu。

**收录 11（名称 / 状态 / 一句说明 / 官方链接，标「首版未覆盖」）**

Button groups、Extended FAB、Loading indicator、Menus、Navigation drawer、Scroll fields、Side sheets、Sliders、Split button、Toolbars、Tooltip。

**数据纪律**
- 每个规格值都能追到 `02-Components/` 或 `03-Android-Compose/implementation-deltas.md`。
- 来源列表带标题、官方 URL、核验日期；不做「Material 规定」式的无出处断言。
- `SpecCatalogTest` 断言 37 条、ID 唯一、18/8/11 覆盖度、每个深做页都有示例/规格/来源/范例入口。

## 5. 技术栈与版本

| 项 | 版本 | 依据 |
|---|---|---|
| Gradle | 9.8.1（wrapper） | 与 PrismGallery 已验证构建一致 |
| AGP | 9.4.1 | `ui-android-1.13.1.aar` 要求 `minAndroidGradlePluginVersion=9.1.0`；本机缓存 9.4.1 |
| Kotlin | 2.3.21 | Compose 1.13 要求 Kotlin 2.2+；与 PrismGallery 一致 |
| compose-bom | **2026.12.00** | 稳定线：material3 **1.5.0** + Compose **1.13.1**（`version-tracking.md`，2026-12-07） |
| compileSdk | 37（minor 2） | `ui-android-1.13.1.aar` 的 `minCompileSdk=37 / minCompileMinorSdk=1` |
| targetSdk / minSdk | 37 / 26 | 与 PrismGallery 一致；用到 `java.time` |
| JDK / Java 目标 | 21 / 17 | 本机 JDK 21；`sourceCompatibility=17` |
| navigation-compose | 2.10.2 | PrismGallery 版本目录 |
| lifecycle | 2.11.1 | 同上 |
| activity-compose | 1.13.0 | 同上 |
| core-ktx | 1.19.1 | 同上 |
| material-icons-extended | 1.7.8 | 显式声明（`compose-coding-rules.md` V3） |
| junit | 4.13.2 | AGP 9 不再隐式提供 |

**AGP 9 注意**：内建 Kotlin 支持，**不应用** `org.jetbrains.kotlin.android`；仍应用 `org.jetbrains.kotlin.plugin.compose`（版本与 Kotlin 一致）。

**刻意保留的版本**：Gradle 9.8.1 与 Kotlin 2.3.21 是知识库快照/已验证构建的版本；lint 会提示 9.9.3 与 2.5.0 可用，但升级属于独立变更（V4），不在本范例里顺手做。

## 6. 代码结构

```
app/src/main/java/com/androidmd3/voyage/
├─ MainActivity.kt                  edge-to-edge + 主题 + 设置收集
├─ data/
│  ├─ model/TravelModels.kt         Destination / Trip / TripDay / ItineraryItem
│  ├─ SampleData.kt                 6 目的地 / 4 行程 / 相对今天的日期
│  ├─ TripRepository.kt             唯一数据源、模拟加载/失败、CRUD
│  ├─ TripStore.kt                  SharedPreferences + org.json 持久化
│  ├─ SettingsRepository.kt         主题/动效/演示开关
│  ├─ DateUtils.kt                  日期范围与格式化纯函数
│  └─ ServiceLocator.kt             两个进程级单例
├─ ui/adaptive/WindowSize.kt        五个断点，单文件收敛
├─ ui/theme/                        Theme / Spacing / Shape
├─ ui/navigation/                   Routes / VoyageNavHost
├─ ui/components/                   无状态组件：卡片、插画、四态、Chip
├─ ui/spec/
│  ├─ SpecModels.kt                 SpecEntry / SpecRow / Source
│  ├─ SpecCatalog.kt                37 条组件数据
│  └─ demos/SpecDemos.kt            18 个活示例
├─ ui/screen/
│  ├─ home / trips / editor / discover / spec / settings
└─ ...
app/src/test/java/...               22 个单元测试
```

分层按 `compose-coding-rules.md` S1–S4：`ui/theme` / `ui/components`（无状态）/ `ui/screen`（UiState + 事件）/ ViewModel。状态收集用 `collectAsStateWithLifecycle()`。

## 7. 设计决策（能追到知识库）

| 决策 | 依据 |
|---|---|
| 不手写十六进制品牌色；动态取色优先，回退 `lightColorScheme()` / `darkColorScheme()` | `03-Android-Compose/color-scheme.md`、`android-ui-rules.md` D2 |
| 全局用 `MaterialTheme` 而非 `MaterialExpressiveTheme` | 规范页要展示组件真实默认值；Expressive 组件按需显式使用 |
| 5 个形状槽位 + 命名常量补 20/32/48/full | `01-Foundations/shape-system.md` |
| 间距只取 4/8/12/16/24/32 | `android-ui-rules.md` C4；`LocalSpacing` |
| 四态 sealed UiState，不用平行 Boolean | `compose-coding-rules.md` S3 |
| 列表 `key` + `contentType` / 稳定 key | `compose-coding-rules.md` P2、T4 |
| 宽屏限宽 840dp 居中 | `03-Android-Compose/adaptive-layout.md` |
| FilterChip 选中态加勾 | `android-ui-rules.md` F2（不只靠颜色） |
| 删除日程 Snackbar + 撤销；删除行程二次确认 | `android-ui-rules.md` E4 |
| 规格表设计值/Compose 值分列 | `03-Android-Compose/implementation-deltas.md` |
| 文本输入新代码用 TextFieldState；换行用 FlexBox 思路；分隔线用 HorizontalDivider | `03-Android-Compose/compose-1-13.md` |

## 8. 构建与运行

前置：JDK 17+（本机 21）、Android SDK Platform 37（`android-37.2`）。

```bash
cd 09-Sample-Apps/Voyage

# local.properties 指向本机 SDK（Android Studio 打开项目会自动生成）
# sdk.dir=<你的 Android SDK 路径>

# 中文路径下 ./gradlew 会拼出 D;\... 而报 Unable to access jarfile，用 wrapper 主类：
java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug

# 单元测试
java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:testDebugUnitTest

# Lint
java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:lintDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`（applicationId `com.androidmd3.voyage.debug`）。

> 项目路径含中文，`gradle.properties` 里加了 `android.overridePathCheck=true`；纯 ASCII 路径可以删掉。

## 9. 验证记录（2026-12-10）

| 项 | 结果 |
|---|---|
| `:app:assembleDebug` | ✅ BUILD SUCCESSFUL（Gradle 9.8.1 / AGP 9.4.1 / JDK 21） |
| `:app:testDebugUnitTest` | ✅ 22 个测试，0 失败（DateUtils 7 + TripLogic 7 + SpecCatalog 8） |
| `:app:lintDebug` | ✅ 0 error；3 个 warning：Gradle 9.9.3 可用、Kotlin 插件 2.5.0 可用、`mipmap-anydpi-v26` 可合并（保留 v26 是 AAPT 能识别 adaptive-icon 的稳妥做法） |
| 真机安装 | ✅ `OPD2409`，Android 16 / API 36，1292 × 914dp 横向 |
| 首页 / 行程 / 规范目录 / 规范详情 | ✅ 截图见上 |
| 新建行程 / DateRangePicker | ✅ 日期范围可选；发现默认标题在 360dp 对话框里折成多行，已改为短标题 |
| 行程详情三 Tab | ✅ 日程、清单、备注均渲染与滚动正常 |
| 添加日程底部面板 | ✅ 日期/类别 Chip 选中态带勾；字段与保存按钮可见 |
| 自适应 | ✅ 宽度 >840dp 时显示 NavigationRail，内容限宽居中 |
| 深色 / 动态取色 | ✅ 跟随设备深色与动态调色板 |

**真机验证中发现并修复**
1. 宽屏内容被拉满 → 内容限宽 840dp 居中。
2. `DateRangePicker` 默认 headline 在 360dp 对话框里折成多行 → 改用短标题，完整日期留在表单按钮上。
3. FilterChip 选中态只靠颜色 → 统一换成带勾的 `SelectableFilterChip`。
4. 添加日程面板打开时底层 FAB 仍可见 → 面板打开时隐藏 FAB。
5. 日程行在静止态四角透出 SwipeToDismissBox 的红边 → 用不透明 `Surface` 包住 `ListItem`，并修正 modifier 被重复应用。

**未在真机验证**
- Compact 手机宽度（当前设备是平板）；仅通过 390dp Preview 与断点逻辑检查。
- 200% 系统字体、TalkBack 遍历顺序、进程死亡恢复。
- 左滑删除 + Snackbar 撤销的真实手势链路（代码路径已接）。
- 动态取色关闭后的回退配色（代码路径已接）。

## 10. 已知限制

- **示例数据**：不联网、不申请权限；新建/修改/删除写本机 SharedPreferences，设置里可重置。
- **规范覆盖**：37 条全收录，但只有 18 个有活示例；8 个是简版，11 个只收录条目。
- **双栏 List-Detail**：v1 用 Adaptive 网格 + 详情路由；`ListDetailPaneScaffold` 双栏是下一轮。
- **Expressive 不是全局主题**：避免规范页展示的默认值失真；Expressive 组件按需使用。material3 1.5.0 没有 `expressiveDarkColorScheme()`，深色走动态深色或 baseline dark。
- **实验 API**：产品里的 `ModalBottomSheet`、`DatePicker` / `DateRangePicker`、`TimePicker` 仍标 Experimental，均用 `@OptIn` + 原因注释收敛；规范页会显示对应 API 状态。
- **保留的弃用 API**（均带迁移注释）：
  - `rememberModalBottomSheetState`（3 处，1.5.0 起弃用，替代 `rememberBottomSheetState`）；
  - `SwipeToDismissBox` 的 `confirmValueChange`（1 处，替代方案需要动态锚点）。
- **插画**：目的地插画由主题色 + Canvas 生成，不是照片；换主题会自动变色。
- **截图配色**：截图是深色 + 动态取色；同一套界面在不同壁纸/浅色模式下会呈现不同色调。

## 11. 来源

- 设计规范：<https://m3.material.io/>（组件页与 Specs 页，核验日期见每个规范页）
- Compose API：<https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary>
- 知识库：`02-Components/`、`03-Android-Compose/`、`05-Design-Tokens/`、`07-Development-Rules/`
- 版本快照：`00-Metadata/version-tracking.md`（2026-12-07）
- 同类示例：`09-Sample-Apps/PrismGallery/`（真实 Compose 相册，Expressive 全局主题）
