# Material 3 Components API

- 指南：https://developer.android.com/develop/ui/compose/designsystems/material3
- API Reference：https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary
- 初核 2026-11-14。2026-12-27 复核工具栏与文本状态。

## 如何确认一个组件可用

1. 从目标工程的实际依赖版本开始。设计选型先查[组件索引](../02-Components/README.md)，实现问题先查具体函数。
2. 用 API 参考查入口和重载，再查目标版本源码的参数名、默认值、必填槽位、实验与弃用注解。在线页面可能比项目依赖更新。
3. 尺寸和颜色可能来自 Defaults、内部令牌或布局测量。若与设计指南有差异，分列记录并说明依据，见[差异清单](implementation-deltas.md)。
4. 实际构建前仅标「已核对签名」。预发布变化见[迁移记录](compose-1-13.md#dec16)。

## 命名对照

设计稿上的名字和 Compose 类名并不总是一致：

| 设计稿 | Compose |
|---|---|
| Scroll field | [ScrollField 与 rememberScrollFieldState](../02-Components/scroll-fields.md) |
| Carousel | [HorizontalMultiBrowseCarousel / HorizontalUncontainedCarousel](../02-Components/carousel.md) |
| Filled Button | `Button` |
| Tonal Button | `FilledTonalButton` |
| Outlined Button | `OutlinedButton` |
| Text Button | `TextButton` |
| FAB | `FloatingActionButton` |
| Extended FAB | `ExtendedFloatingActionButton` |
| Bottom Sheet | `ModalBottomSheet`（模态）/ `BottomSheetScaffold`（可停留） |
| Snackbar | `Snackbar` + `SnackbarHost` / `SnackbarHostState` |
| Navigation Bar | `NavigationBar` |
| Navigation Rail | `NavigationRail` |
| Top App Bar | `TopAppBar` / `CenterAlignedTopAppBar` / `MediumTopAppBar` / `LargeTopAppBar` |
| Text Field（filled） | `TextField` |
| Text Field（outlined） | `OutlinedTextField` |
| Chip | `AssistChip` / `FilterChip` / `InputChip` / `SuggestionChip` |
| Segmented Button | `SegmentedButton` + `SingleChoiceSegmentedButtonRow` |
| Divider | `HorizontalDivider` / `VerticalDivider`（`Divider` 已 deprecated） |
| Toolbar | [按形态选型](../02-Components/toolbars.md)，悬浮用 `HorizontalFloatingToolbar` / `VerticalFloatingToolbar`，贴底可组合实现 |

## 参数的通用约定

material3 组件基本遵循同一套参数模式，记住这套就能猜对八成：

```
onClick / onValueChange / onCheckedChange   行为回调
modifier                                    布局修饰符（第一个可选参数位）
enabled                                     是否可用
shape                                       形状，默认取 MaterialTheme.shapes
colors = XxxDefaults.xxxColors(...)          颜色，走 *Defaults 对象
elevation = XxxDefaults.xxxElevation(...)    层级，走 *Defaults 对象
content / label / title / text              内容槽位（@Composable lambda）
```

**永远走 `*Defaults`**，不要手写 `ButtonDefaults.buttonColors()` 里已有的默认值——官方调整默认值时你才能自动跟上。

## 槽位（Slot API）

M3 组件大量使用 slot：用 `@Composable` lambda 参数留出可替换的内容区。

```kotlin
TopAppBar(
    title = { Text("标题") },
    navigationIcon = { IconButton(onClick = {}) { /* ... */ } },
    actions = { /* RowScope 作用域 */ },
    scrollBehavior = scrollBehavior
)
```

槽位的 lambda 带 receiver scope（`RowScope` / `ColumnScope`），在作用域里可以用 `Modifier.weight()` 等只在对应布局下有效的修饰符。**在别处用 `weight()` 会编译不过**——这是作用域在起作用，不是 bug。

## 实验性 API

三种注解，含义不同：

| 注解 | 含义 | 处理 |
|---|---|---|
| `@ExperimentalMaterial3Api` | 组件在 material3 内为实验，签名可能变 | `@OptIn` + 注释原因 + 收敛在内部 |
| `@ExperimentalMaterial3ExpressiveApi` | 声明带有 Expressive 实验注解 | 同上，评估稳定替代方案 |
| `@ExperimentalFoundationApi` 等 | 底层 API 实验 | 同上 |

```kotlin
// 筛选面板需要 ModalBottomSheet，Material3 1.5.0 仍标实验注解。
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(onDismiss: () -> Unit) { /* ... */ }
```

原则：**实验性注解不外溢**。组件内部用了 experimental，对外暴露的参数和类型要是稳定的。

## 状态与宿主组件

有些组件不自带状态，需要配套的 State 对象：

| 组件 | 配套状态 | 说明 |
|---|---|---|
| `Scaffold` | — | 消费 `paddingValues` |
| `Snackbar` | `SnackbarHostState` | `showSnackbar()` 是挂起函数 |
| `ModalBottomSheet` | `SheetState` | [rememberBottomSheetState(initialValue = SheetValue.Hidden)](../02-Components/bottom-sheet.md)，适用 1.5.0 |
| `NavigationDrawer` | `DrawerState` | `rememberDrawerState()` |
| `ExposedDropdownMenuBox` | `expanded` 布尔 | 需自行管理 |
| `SwipeToDismissBox` | `SwipeToDismissBoxState` | 需处理方向与撤销 |

按职责决定状态归属。带动效、手势、焦点或宿主交互的状态通常留在 UI 层，ViewModel 提供是否展示、选中 ID 等业务信息。纯数据状态可以由屏幕级 ViewModel 持有。例如 `TextFieldState` 可以放在 ViewModel 中，跨进程恢复需另配保存机制。见[输入状态与恢复](text-input.md)和[官方说明](https://developer.android.com/develop/ui/compose/text/migrate-state-based)。

## 常见错误

1. 从设计稿的旧版本文档里抄参数名，编译不过（如 `menuAnchor()` 的类型参数在 1.5.0-rc01 是 **`ExposedDropdownMenuAnchorType`**，不是旧文档写的 `MenuAnchorType`；2026-11-16 官方 sources jar + 编译实证，升级需重查）。
2. 手写颜色而不用 `*Defaults`，官方调色后不同步。
3. 在适用的 `RowScope` 或 `ColumnScope` 之外调用 `Modifier.weight()`。
4. 把 `SheetState` 放进 ViewModel，配置变更后行为异常。
5. `Scaffold` 的 `paddingValues` 不消费，内容被系统栏盖住。
6. 用 `Divider`（已 deprecated），应为 `HorizontalDivider`。
