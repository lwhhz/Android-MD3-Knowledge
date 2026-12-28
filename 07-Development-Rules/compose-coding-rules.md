# Compose 编码规则

用于 Android 项目实现和代码评审。先读目标项目的构建配置、主题、相邻页面和测试约定。以下是本库的工程建议，涉及版本或平台行为的条目附核验入口。配套[设计规则](android-ui-rules.md)和[评审清单](ui-review-checklist.md)。

## 依赖与版本

**V1. 查清 BOM 管理范围。** 先检查版本目录、模块构建文件和实际依赖树。对已由 BOM 管理的库通常省略独立版本。BOM 只提供版本约束，使用哪个库仍需显式声明。下例假定项目已有 `libs.androidx.compose.bom` 别名，按工程实际名称替换。

```kotlin
// 模块 build.gradle.kts
dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
```

BOM 未覆盖的构件按各自发布说明管理。显式覆盖可能改变传递依赖，应说明理由并检查解析结果。示例命令适用于有 `app` 模块和 `debug` 变体的工程，在工程根目录执行，Windows 使用 `gradlew.bat`。

```bash
./gradlew :app:dependencyInsight --dependency androidx.compose.material3:material3 --configuration debugRuntimeClasspath
```

**V2. 版本须有依据。** [版本快照](../00-Metadata/version-tracking.md#current)记录核验时的发布状态，[来源索引](../00-Metadata/sources.yaml)提供复查入口。构建前确认 Kotlin、Compose 编译器插件、AGP、compileSdk 和 minSdk 的兼容性。历史工程的构建组合见[迁移记录](../03-Android-Compose/compose-1-13.md)。使用 AGP 内建 Kotlin 时按[迁移指南](https://developer.android.com/build/migrate-to-built-in-kotlin)处理插件，不照搬旧模板。

**V3. 图标按来源接入。** 新图标优先使用 [Material Symbols 的 Android XML 资源](https://developer.android.com/develop/ui/compose/graphics/images/material)。已有 `Icons.*` 调用按实际符号检查所需依赖。不要仅凭 Outlined 等风格名判断是否需要扩展库。

**V4. BOM 升级单独处理。** 属于本库的维护约定。升级单独提交，列出前后解析版本、涉及的实验 API 和回归范围，重点验证弹层定位、文本选择、导航返回及动画测试。跟踪预发布资讯无需切换项目依赖。参见 [Compose BOM](https://developer.android.com/develop/ui/compose/bom)。

## 结构与分层

- **S1** 沿用工程分层。主题定义视觉令牌，可复用组件接收数据和事件，页面负责组合，屏幕状态持有者协调业务逻辑。
- **S2** 仅在需要共享、控制或测试时提升状态。局部展开、焦点等可留在 UI 层。按 API 选择状态对象或 `value` 与 `onValueChange`，避免重复维护两份状态。
- **S3** 对互斥状态用不可变数据或密封类型表达。后台刷新与已有内容可同时存在。
- **S4** 状态向下，事件向上。优先传所需回调，避免可复用子组件直接依赖页面 ViewModel。

## 状态与恢复

| 规则 | 实践 |
|---|---|
| T1 状态归属 | 当前组合短期值用 `remember`。少量可保存的 UI 状态用 `rememberSaveable`。屏幕级业务逻辑可放 ViewModel。进程重建用 `SavedStateHandle` 等保存 ID、查询条件之类的最小恢复信息，大对象和持久数据由数据层重建。见[状态保存](https://developer.android.com/develop/ui/compose/state-saving) |
| T2 状态收集 | Android 上展示 Flow 状态优先 `collectAsStateWithLifecycle()`，确认所需生命周期依赖。平台无关代码可用 `collectAsState()` |
| T3 派生状态 | 滚动位置频繁变化、UI 只关心是否越过阈值时可用 `remember { derivedStateOf { … } }`，依赖对象可更换时补相应 key。简单拼接或每次输入都必须更新的值直接计算。见[副作用指南](https://developer.android.com/develop/ui/compose/side-effects) |
| T4 列表身份 | 可重排、插删、有条目状态或动画的列表使用稳定唯一的 key，例如 `key = { it.id }`。需要恢复时确认 key 可保存 |

## 性能与交互

实现参考：[性能测量](../03-Android-Compose/performance.md) · [自定义组件](../03-Android-Compose/custom-components.md) · [输入状态](../03-Android-Compose/text-input.md) · [UI 测试](../03-Android-Compose/ui-testing.md)

- **P1** 组合阶段避免 I/O 和大规模计算。`remember` 可缓存纯计算，首次计算仍会执行。耗时任务交给合适的数据层或协程调度器。
- **P2** 异构列表按布局类型提供 `contentType`，帮助复用。单一布局通常可用默认值。见[列表与网格](https://developer.android.com/develop/ui/compose/lists)。
- **P3** 先测重组和卡顿。启用 [Strong Skipping](https://developer.android.com/develop/ui/compose/performance/stability/strongskipping) 后编译器会记忆许多 lambda，无需逐个手写 `remember`。
- **P4** 修饰符按从外到内的顺序阅读。下面两条链的有效区域不同，实机还应检查最小触控范围及邻近控件。

```kotlin
// 点击处理在外，内边距也响应点击。
Modifier.clickable(onClick = onOpen).padding(16.dp)

// 间距在外，这一层 padding 不属于内部 clickable 的布局区域。
Modifier.padding(16.dp).clickable(onClick = onOpen)
```

- **P5** `offset` 改变放置位置，不为相邻元素预留空间。需要改变布局占用时用 padding、Arrangement 或 Spacer。[修饰符顺序与偏移](https://developer.android.com/develop/ui/compose/modifiers)
- **P6** 列表内使用 `animateContentSize()` 时测试快速滚动和展开后的定位。出现抖动再缩小动画范围或调整布局。

## API 选择

- **R1** 先确认依赖版本、具体函数重载和实验注解。仅在需要的最小范围 `@OptIn`，注明选择原因和复查条件。
- **R2** 已弃用 API 优先迁移到目标版本支持的替代品。保留旧实现时写明阻碍、替代方案与迁移计划。
- **R3** 实验性类型尽量留在组件内部，避免要求所有调用方一起选择加入。
- **R4** 逐项核对 [Expressive 组件](../02-Components/expressive-components.md)。稳定库仍可包含实验 API，预发布库中新出现的接口也未必属于稳定依赖。

## 主题与测试

- **C1** 使用统一的应用主题入口。局部主题覆盖应有明确用途和作用域。
- **C2** 组件优先通过主题和设计令牌读取颜色、字阶与形状。自定义值集中定义并注明来源。
- **C3** 覆盖浅色和深色。启用动态色时验证可用、关闭和平台不支持三种路径。
- **Q1** 为关键屏幕提供浅色、深色、大字号和适用的空态 Preview。预览不能验证所有运行时行为。
- **Q2** 关键交互使用语义选择器，例如 `onNodeWithContentDescription("删除这条笔记").performClick()`。对有意义的可见文案可按文本查询。操作后断言结果。
- **Q3** 用测试时钟、等待空闲或明确条件同步动画和异步工作，避免固定休眠。

## 提交前自检

- [ ] 依赖、API 签名与注解匹配目标变体，未顺带升级 BOM。
- [ ] 已检查状态恢复、生命周期和列表身份，主题例外有依据。
- [ ] 已核对触控范围、文字缩放、系统栏与键盘遮挡。
- [ ] 已记录实际运行的构建、测试及未验证范围，详见[评审清单](ui-review-checklist.md)。
