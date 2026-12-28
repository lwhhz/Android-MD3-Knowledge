# 自定义组件 · 带颜色标记的筛选项

2026-12-27 复核[手势层级](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures)、[绘制修饰符](https://developer.android.com/develop/ui/compose/graphics/draw/modifiers)、[自定义布局](https://developer.android.com/develop/ui/compose/layouts/custom)和[语义](https://developer.android.com/develop/ui/compose/accessibility/semantics)。示例面向 Material 3 1.5.0、Compose 1.13.1。

## 先选最少的自定义代码

- 多选筛选直接用 [FilterChip](../02-Components/chips.md)。已有选中语义与点击行为，只需给前导槽添加装饰。
- 需要不同的整行选择布局时，可在父容器用 `toggleable` 或 `selectable`。同一动作只有一个交互入口，子图标不再独立拦截点击。单选组另配 `selectableGroup`。
- 只有常规布局或高层手势无法表达需求时，才考虑 `Layout`、`pointerInput`。自绘和原始指针处理不会自动提供完整的焦点、键盘和读屏操作。

## 例子 · 保留语义，只自绘标记

```kotlin
@Composable
fun CategoryFilter(
    label: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val accent = MaterialTheme.colorScheme.primary
    FilterChip(
        selected = selected,
        onClick = { onSelectedChange(!selected) },
        label = { Text(label) },
        modifier = modifier,
        enabled = enabled,
        leadingIcon = {
            Canvas(Modifier.size(16.dp)) {
                val ink = accent.copy(alpha = if (enabled) 1f else 0.38f)
                if (selected) drawCircle(ink)
                else drawCircle(
                    color = ink,
                    radius = size.minDimension / 2 - 1.dp.toPx(),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx())
                )
            }
        }
    )
}
```

16dp、线宽和禁用透明度是本例的项目选择。外部持有 `selected`，回调只报告意图。实心和空心提供颜色之外的线索。圆形无独立操作，名称来自可见标签，避免再为圆点设置重复描述。自绘色不会自动套用所有 Chip 内容色，需检查浅深色和动态色下的实际对比度。

## 布局和手势升级路径

如果产品需要章标贴在标签尾部，先尝试 `Row` 与槽位。确需自定义测量时，先测章标，给标签分配扣除间距后的非负剩余宽度。父宽无界时单独处理，避免对无限约束做普通减法。遵守父约束，每个子项在一次普通测量中只测一次，使用 `placeRelative` 支持 RTL。不要让绘制超出布局边界后仍假定对应区域可以点击。

需要拖动排序时，把拖动放在独立手柄上，给键盘和读屏用户提供“上移 / 下移”操作。验证滑动列表时不会误触筛选。复杂路径可用 `drawWithCache` 复用，简单圆点直接绘制即可。

## 验收

用[测试指南](ui-testing.md)检查同一标签只有一个可操作节点，选中、取消、禁用均可辨认，禁用时不回调。测长标签、RTL、放大字体、相邻触控范围及方向键焦点。交互视觉参考[状态说明](../01-Foundations/interaction-states.md)。
