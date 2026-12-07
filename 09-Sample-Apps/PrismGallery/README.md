# Prism 相册（Prism Gallery）

> 位置：`09-Sample-Apps/PrismGallery/`
> 定位：本知识库的**可运行**示例应用——用 Material 3 Expressive 做一个真正能读设备照片的相册。
> 建立时间：2026-11-23

| 时间线（真机、动态取色） | 视频播放 | 编辑裁剪 |
|---|---|---|
| ![时间线](docs/shot-01-timeline.png) | ![视频](docs/shot-02-video.png) | ![编辑](docs/shot-03-editor.png) |

> 截图来自一加 15 真机，照片/视频是 `/sdcard/DCIM` 里真实存在的文件，通过系统文件夹授权读到。

## 1. 这个示例要证明什么

| 目标 | 怎么落地 |
|---|---|
| 真能读到设备照片 | Storage Access Framework 的 `ACTION_OPEN_DOCUMENT_TREE`：用户在系统选择器里指定一个文件夹，系统授予该文件夹持久读写权限 |
| 不申请存储权限 | `AndroidManifest.xml` 里**没有** `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` / `MANAGE_EXTERNAL_STORAGE` |
| 优先用 Expressive | `MaterialExpressiveTheme` + `MotionScheme.expressive()` + ToggleButton / HorizontalFloatingToolbar / WavyProgressIndicator / LoadingIndicator / MaterialShapes |
| 版本可追溯 | 每个依赖版本都在 `gradle/libs.versions.toml` 里标注来源与查证日期，不靠记忆填版本号 |

## 2. 功能清单

**浏览**
- 时间线网格：按天分组（今天 / 昨天 / 绝对日期），分组抬头显示当天数量
- 网格列数可调（2 / 3 / 4 / 5 列），LazyVerticalGrid 带稳定 key 与 contentType
- 相册页：按授权树里的子文件夹分组，显示封面缩略图与数量，点一行回到时间线并加上该文件夹筛选
- 收藏页：本地收藏集合（不写回照片文件、不同步云端）
- 搜索：按文件名过滤，输入去抖 200ms（`collectLatest` + `delay`，不依赖 `@FlowPreview`）
- 筛选：全部 / 收藏 / 视频（expressive `ToggleButton`）
- 排序：最新优先 / 最早优先 / 按名称
- 缩略图落盘：360px JPEG 写入 `cacheDir/thumbs`，缓存键含修改时间与大小（文件被替换自动失效），LRU 上限 96 MB；首屏预热 60 项，其余由网格滚动时按需生成

**大图**
- `HorizontalPager` 左右滑动，双指缩放（1x–6x）、拖动（带边界钳制）、双击放大/复位
- 点画面切换 chrome 显隐；底部 `HorizontalFloatingToolbar`（收藏 / 详情 / 分享 / 删除）
- 详细信息底部面板：文件名、MIME、体积、修改时间、所在文件夹
- 分享走系统 `ACTION_SEND` + `FLAG_GRANT_READ_URI_PERMISSION`
- **视频播放**：`androidx.media3` 的 `ExoPlayer` + `PlayerView`，只在当前页播放，Pager 预加载的相邻页自动暂停

**编辑裁剪**
- 大图页 → 编辑：旋转 ±90°、水平翻转、重置缩放
- 裁剪用「视口 + 图片」模型：视口比例可选 自由 / 1:1 / 4:3 / 16:9，图片在视口内双指缩放与拖动（带边界钳制），三分线辅助构图
- 旋转/翻转立即作用在位图上，预览即结果；保存为**新文件** `原名-edited-HHmmss.jpg`，原图不动

**多选与写入**
- 长按进入多选，顶栏显示已选数量、全选、删除（二次确认）
- 删除走 `DocumentsContract.deleteDocument`；若选择器只给了读权限，删除按钮直接禁用并给出说明

**系统与状态**
- edge-to-edge，状态栏/导航栏 inset 处理
- 浅色 / 深色双主题；动态取色（API 31+）与官方 Expressive 配色回退
- 加载 / 空 / 未授权 / 权限失效 / 错误 五态齐全，空态都带下一步动作
- Snackbar 反馈 + 可操作的错误恢复入口

## 3. 权限模型（重点）

```
用户点「选择文件夹」→ 系统 DocumentsUI 打开
        ↓
用户选中一个目录树（例如 /storage/emulated/0/DCIM）
        ↓
ActivityResult 返回 tree Uri（content://com.android.externalstorage.documents/tree/...）
        ↓
ContentResolver.takePersistableUriPermission(uri, READ|WRITE)   ← 持久化，重启仍有效
        ↓
DocumentsContract.buildChildDocumentsUriUsingTree() + Cursor 逐层 BFS 扫描
        ↓
Coil 直接用 content:// 加载缩略图；删除用 DocumentsContract.deleteDocument()
```

几个刻意的取舍：

1. **不用 `DocumentFile.listFiles()` 递归**。每个方法都是一次独立 ContentProvider 查询，几百张图会明显变慢。这里用一次 Cursor 拿回整个目录的子项列（document id / 名称 / MIME / 大小 / 修改时间），BFS 到下一层。
2. **限制规模**：最多 400 个目录、4000 个条目；超出时在状态里标明「文件较多，仅载入前 4000 张」，不静默截断。
3. **只读降级**：部分设备/选择器只授予读权限。`takePersistablePermission` 先试读写，失败再试只读，并把结果存进 `FolderAccess.Granted.readOnly`，界面据此禁用删除。
4. **回前台只校验不重扫**：用户可能在系统设置里撤销授权，`onResume` 只检查 `persistedUriPermissions`，不触发代价高的重新扫描。

## 4. 技术栈与版本（每条都能追来源）

| 项 | 版本 | 依据 |
|---|---|---|
| Gradle | 9.8.1（wrapper） | AGP 9.4.1 要求 Gradle ≥ 9.6.0（构建实测报错信息） |
| AGP | 9.4.1 | `material3-android-1.5.0.aar` 的 `aar-metadata.properties`：`minAndroidGradlePluginVersion=9.1.0`；本机缓存已有 9.4.1 |
| Kotlin | 2.3.21 | Compose 1.13 要求 Kotlin 2.2+（官方 2026-11 发布博客，见 `03-Android-Compose/compose-1-13.md`） |
| compileSdk | 37 + minor 2 | `ui-android-1.13.1.aar` 元数据 `minCompileSdk=37 / minCompileMinorSdk=1`（2026-12-07 核对；`1.13.0` 同值） |
| minSdk | 26 | 用到 `java.time` 与 SAF 的稳定行为 |
| compose-bom | 2026.12.00 | 知识库稳定线（`03-Android-Compose/compose-1-13.md`）→ material3 **1.5.0**、Compose **1.13.1**（2026-12-07 升级；旧值 2026.11.01） |
| navigation-compose | 2.10.2 | dl.google.com maven-metadata 稳定版尾部（2026-11-23 查询） |
| lifecycle-*-compose | 2.11.1 | 同上 |
| coil3 | 3.6.3 | repo1.maven.org `coil3/coil-compose` 最新稳定版（2026-11-23 查询） |
| media3 | 1.11.1 | dl.google.com `androidx/media3/media3-exoplayer` 稳定版尾部（2026-11-23 查询） |
| junit | 4.13.2 | AGP 9 不再隐式提供 JUnit（`07-Development-Rules/compose-coding-rules.md` 实证） |

**AGP 9 的特殊要求**：内建 Kotlin 支持，**不能**再应用 `org.jetbrains.kotlin.android` 插件（会编译报错），但 `org.jetbrains.kotlin.plugin.compose` 仍要应用且版本与 Kotlin 一致。

## 5. 构建与运行

前置：JDK 17+（本机 JDK 21）、Android SDK Platform 37（`android-37.2`）。

```bash
cd 09-Sample-Apps/PrismGallery

# 1) 指定 SDK 路径（Android Studio 打开项目会自动生成）
echo "sdk.dir=<你的 Android SDK 路径>" > local.properties

# 2) 构建
./gradlew :app:assembleDebug

# 3) 产物
#    app/build/outputs/apk/debug/app-debug.apk   (applicationId: com.androidmd3.prism.debug)

# 4) 安装到已连接设备
./gradlew :app:installDebug

# 5) 单元测试（DateGroups 的纯函数）
./gradlew :app:testDebugUnitTest
```

> **本次验证（2026-12-07，BOM 2026.12.00）**：`:app:assembleDebug` 通过——Gradle 9.8.1 / AGP 9.4.1 / JDK 21，`BUILD SUCCESSFUL in 1m 37s`（5 executed / 31 up-to-date）。BOM 从 2026.11.01 升到 2026.12.00（material3 仍 1.5.0、Compose 1.13.0 → 1.13.1），未改动任何源码。

首次运行：点「选择文件夹」→ 系统选择器里挑 `DCIM` 或 `Pictures` → 允许 → 照片出现。

> ⚠️ 项目路径含中文时，AGP 的 ASCII 路径检查会直接中断构建。本项目在 `gradle.properties` 里加了
> `android.overridePathCheck=true`（JDK 21 + Windows 实测可正常编译）。换到纯 ASCII 路径可以删掉这行。

## 6. Expressive 用法与取舍

按 `02-Components/expressive-components.md` 的实证表逐项核对过（读 `material3-android-1.5.0-sources.jar` 源码）：

| 组件 | 用在哪 | 注解状态 |
|---|---|---|
| `MaterialExpressiveTheme` | 全局主题 | ✅ 无实验注解 |
| `MotionScheme.expressive()` | 设置页可切换到 standard | ✅ 无实验注解 |
| `HorizontalFloatingToolbar` | 大图页底部操作条 | ✅ 无实验注解；1.5.0 有**两个重载**：无 FAB 版与带 `floatingActionButton` 版（后者该参数必填、非可空）。本项目用无 FAB 版 |
| `LinearWavyProgressIndicator` | 加载态 | ✅ 无实验注解 |
| `LoadingIndicator` | 扫描中的加载态 | ⚠️ 仍需 `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` |
| `MaterialShapes.Cookie9Sided.toShape()` | 空态/错误态图标底座 | ⚠️ 仍需 `@OptIn` |
| `ToggleButton` | 筛选、网格列数 | ✅ 无实验注解 |
| 扩展字阶 `titleSmallEmphasized` / `titleLargeEmphasized` | 分组抬头、空态标题 | ✅ 无实验注解 |

**两处刻意的「不」**：

1. **深色主题没有用 expressive 配色**。`material3 1.5.0` 只提供 `expressiveLightColorScheme()`，全量搜源码没有 `expressiveDarkColorScheme()`。深色走 `darkColorScheme` 语义角色（`ui/theme/Color.kt` 有注释说明）。这是**官方缺口**，不是本项目的取舍。
2. **筛选没用 ButtonGroup 的 connected 形态**。`ButtonGroup` 的 `overflowIndicator` 是必填参数，必须自带溢出菜单；3 个短标签在常见宽度下不会溢出，为此增加一个菜单属于没必要的复杂度。改用 3 个 `ToggleButton`。

## 7. 代码结构

```
app/src/main/java/com/androidmd3/prism/
├─ MainActivity.kt                 入口：edge-to-edge + 主题 + PrismApp
├─ data/
│   ├─ MediaItem.kt                数据模型（MediaItem / MediaFolder / MediaFilter / SortMode / FolderAccess）
│   ├─ SafMediaRepository.kt       ★ SAF 授权、Cursor BFS 扫描、删除
│   ├─ PrismPrefs.kt               授权 Uri / 收藏 / 界面偏好（SharedPreferences）
│   ├─ ThumbnailStore.kt           ★ 缩略图落盘缓存（按需生成 + LRU 裁剪）
│   ├─ ImageDecoding.kt            位图解码 / EXIF 摆正 / 旋转翻转（缩略图与编辑共用）
│   └─ DateGroups.kt               日期分组与格式化纯函数（有单测）
├─ ui/
│   ├─ App.kt                      App 外壳：底部导航、顶栏、FAB、全屏大图覆盖层
│   ├─ GalleryViewModel.kt         UiState + 事件（单向数据流）
│   ├─ theme/{Color,Shape,Theme}.kt
│   ├─ components/
│   │   ├─ PhotoTile.kt            缩略图（选中/收藏/视频状态）
│   │   ├─ PhotoGrid.kt            按天分组网格（时间线与收藏页共用）
│   │   ├─ SectionHeader.kt        日期抬头
│   │   ├─ VideoPlayer.kt          media3 ExoPlayer 封装（当前页播放 / 离屏暂停）
│   │   └─ StateViews.kt           加载 / 空 / 错误三态
│   └─ screen/
│       ├─ TimelineScreen.kt       搜索 + 筛选 + 网格
│       ├─ FoldersScreen.kt        相册分组
│       ├─ FavoritesScreen.kt      收藏
│       ├─ SettingsScreen.kt       授权管理 + 外观 + 关于
│       ├─ ViewerScreen.kt         全屏大图/视频（Pager + 缩放 + 浮动工具条 + 详情面板）
│       └─ EditorScreen.kt         旋转 / 翻转 / 裁剪（视口模型，保存为新副本）
└─ app/src/test/java/.../DateGroupsTest.kt
```

分层遵循 `07-Development-Rules/compose-coding-rules.md` 的 S1–S4：`ui/theme/` / `ui/components/`（无状态，只收参数）/ `ui/screen/`（收 UiState + 事件）/ ViewModel 持有业务状态。

## 8. 已知限制

- **不做自动分类**：不猜人脸、不猜地点、不做相似图聚类。相册就是文件夹。
- **视频网格缩略图仍是解码出来的位图**：用的是 Coil 对 `content://` 的首帧解码，没有走 MediaMetadataRetriever 抽帧，所以视频缩略图比照片略慢。
- **编辑不写回 EXIF**：保存的副本不含原图的拍摄参数（时间/机型/位置）；也**不覆盖原图**，只在原目录新增文件。
- **编辑解码上限 4096px**：超大图（如 1 亿像素全景）会先缩到这个尺寸再裁，细节会有损失。
- **收藏是本地标记**：存 `SharedPreferences`，删掉照片不会清理孤立键（体积可忽略）。
- **扫描上限**：400 目录 / 4000 条目，超出会明确提示。实测 2302 项的目录可正常载入。

## 9. 开源调研结论（2026-11-23）

按知识库的调研要求先查了同类项目，结论：**没有可直接复用的 Compose 相册模板**。

| 项目 | 许可证 | 形态 | 与本项目的关系 |
|---|---|---|---|
| [deckerst/aves](https://github.com/deckerst/aves) | Apache-2.0 | Kotlin + View/XML + 大量自研组件 | 功能最接近（相册、地图、标签），但 UI 体系是 View，无法直接复用；仅作交互参考 |
| Fossify Gallery（Simple Gallery 分支） | GPL-3.0 | Kotlin + View/XML | GPL-3.0 与本仓库的开放使用不兼容；不引用 |
| [android/compose-samples](https://github.com/android/compose-samples) | Apache-2.0 | 官方示例集 | 没有相册型示例；本项目结构与 JetNews/Jetcaster 的单向数据流一致 |

因此：**UI 与业务全部自研**，只引入一个图片解码库 `io.coil-kt.coil3:coil-compose:3.6.3`（Apache-2.0），其余依赖全部是 androidx 官方库。缩略图缩放容器手写约 40 行，不引第三方手势库。

## 10. 真机验证记录（2026-11-23）

设备：一加 15（PLK110），Android 16 / API 37，`adb install -r` 安装调试包。

| 验证项 | 结果 |
|---|---|
| 安装 + 启动 | ✅ 空态正常渲染；系统为深色 + 壁纸取色，主题自动跟随（证明 dynamic color 生效） |
| 系统文件夹授权 | ✅ 走完 ColorOS 文件管理选择器：全部文件 → `DCIM` → 「保存」 |
| 真实读取 | ✅ 扫描出 2302 项（含 100 个视频），按天分组与计数正确 |
| 视频播放 | ✅ 打开 `VID20261110162139.mp4` 播放出真实画面，计数 `1 / 100`；视频不显示「编辑」入口 |
| 编辑裁剪 | ✅ 大图页 → 编辑 → 切到 1:1 → 保存副本，生成 `IMG…-edited-010924.jpg`（2.3 MB）落在原目录，网格出现「今天 1 项」 |
| 缩略图落盘 | ✅ 预热 60 项后实测 58 个 `cache/thumbs/*.jpg`；缓存键含修改时间与大小，重装后命中复用 |
| 搜索筛选 | ✅ 搜索与「视频」筛选取到正确子集 |

**验证中发现并修复的缺陷**（都已进代码）：

1. 多选状态下按返回键会**直接退出 App**。补了 `BackHandler`：编辑器 → 大图 → 多选 → 最后才交给系统。
2. 胶囊形搜索框中间横着一条 filled TextField 的下划线指示器。把 `focusedIndicatorColor` / `unfocusedIndicatorColor` 置透明。
3. 空态页同时有「选择照片文件夹」按钮和「选择文件夹」FAB，两个同级强调。改为只有已载入照片时才显示「多选」FAB。
4. **编辑器被全屏大图盖住**：编辑器在 `Box` 里先于大图组合，结果后者绘制在上面，点了「编辑」看起来毫无反应。把编辑器的组合位置移到大图之后。
5. **全量预热缩略图不划算**：2302 张图意味着 2302 次 ContentProvider 打开 + 解码。改成「首屏预热 60 项 + 网格按需请求」，生成量与浏览行为对齐。

**未验证的部分**（受限于自动化方式，需人工点按确认）：双指缩放手势、分享面板的实际跳转、删除后的文件系统状态。删除逻辑走 `DocumentsContract.deleteDocument`，代码路径正确但**没有在真机上执行过删除**（避免误删用户照片）。

## 11. 来源

- [Storage Access Framework](https://developer.android.com/guide/topics/providers/document-provider)
- [DocumentsContract](https://developer.android.com/reference/android/provider/DocumentsContract)
- [What's new in the Jetpack Compose November '26 release](https://developer.android.com/blog/posts/jetpack-compose-november-2026-release)
- 本知识库：`02-Components/expressive-components.md`、`03-Android-Compose/compose-1-13.md`、`07-Development-Rules/*`
