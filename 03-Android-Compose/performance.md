# Compose 性能排查 · 从一次列表卡顿开始

2026-12-27 复核[性能实践](https://developer.android.com/develop/ui/compose/performance/bestpractices)、[强跳过模式](https://developer.android.com/develop/ui/compose/performance/stability/strongskipping)与 [Macrobenchmark 指标](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-metrics)。片段按 Compose 1.13.1 编写。以下为排查方案，未测量示例应用。

## 固定同一条操作路径

以“打开笔记列表，快速滑动，再回到顶部”为例。先固定设备、刷新率、系统版本、构建变体、编译模式、数据量、图片缓存与手势。冷启动和列表滚动分开采集。使用接近发布配置的可分析构建和真机，调试构建的重组计数只用于定位。

| 看到的现象 | 核验证据 | 第一项改动 |
|---|---|---|
| 滚动一像素整页都更新 | 检查父层是否读取 `firstVisibleItemScrollOffset` | 布尔阈值用派生状态，位置变化延迟到布局阶段读取 |
| 插入一项后多行状态错位 | 看 key、条目类型和数据顺序 | 为可重排条目提供稳定、唯一、可保存的 key，混排列表按结构设 `contentType` |
| 图片首次出现卡顿 | 对齐系统跟踪中的解码、主线程和绘制工作 | 按目标尺寸异步加载，再比较冷、热缓存 |
| 重组很少仍掉帧 | 查布局、绘制、GPU、I/O 或锁等待 | 按跟踪证据处理，避免只围绕重组次数优化 |

## 例子 · 首项完全离开后才显示回顶按钮

```kotlin
@Composable
fun NotesList(ids: List<String>, onTop: () -> Unit, state: LazyListState) {
    val showTop by remember(state) {
        derivedStateOf { state.firstVisibleItemIndex > 0 }
    }
    Box {
        LazyColumn(state = state) {
            items(items = ids, key = { it }) { id -> Text("笔记 $id") }
        }
        if (showTop) {
            Button(onClick = onTop, modifier = Modifier.align(Alignment.BottomEnd)) {
                Text("回到顶部")
            }
        }
    }
}
```

调用方持有 `rememberLazyListState()`，点击后在组合作用域协程内对同一状态调用 `animateScrollToItem(0)`。假定 ID 唯一且列表按需替换，产品中给最后一行留出浮动按钮空间。若要求“滑过第一个像素就出现”，阈值还要包含首项偏移。每次变化都必须展示的数字不适合照搬这个优化。

## 稳定性与复测

Kotlin 2.0.20 起强跳过默认开启。可重启函数即使有不稳定入参也可能跳过。稳定参数使用相等性比较，不稳定参数按实例比较。原地修改普通可变列表可能不触发观察，优先发布新值或使用可观察容器。只有满足契约才标注 `@Stable` 或 `@Immutable`。缓存昂贵计算时列出所有影响结果的键，避免把首次排序或 I/O 留在组合中。

用同一 Macrobenchmark 脚本和 `FrameTimingMetric()` 重复操作，保留原始跟踪。记录 `frameDurationCpuMs` 和 Android 12+ 的 `frameOverrunMs` 的 P50、P95、P99。后者为正表示超过帧截止时间，定位原因仍需回看慢帧。单次对比或不同刷新率下的均值不能证明优化有效。

报告写明设备与构建、操作和迭代次数、前后分位数、异常样本和跟踪路径。再复测回顶、插删和状态恢复，防止优化改变交互。参见[编码规则](../07-Development-Rules/compose-coding-rules.md)。
