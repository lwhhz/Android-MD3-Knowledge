# Navigation 3 · 列表、详情与外部链接

2026-12-27 对照 [1.2.2 稳定线](https://developer.android.com/jetpack/androidx/releases/navigation3#1.2.2)、[接入指南](https://developer.android.com/guide/navigation/navigation-3/get-started)、[基础模型](https://developer.android.com/guide/navigation/navigation-3/basics)。既有 `NavHost` 工程先看 [Navigation 2](navigation.md)。同一个返回动作只交给一个栈处理。

## 从一条可恢复的路径开始

在应用模块声明 `androidx.navigation3:navigation3-runtime:1.2.2` 和 `androidx.navigation3:navigation3-ui:1.2.2`，启用匹配 Kotlin 版本的序列化插件。按项目版本目录管理，不能靠 Compose BOM 推出 Navigation 3 版本。核心类型在 `androidx.navigation3.runtime`，`NavDisplay` 在 `androidx.navigation3.ui`，注解用 `kotlinx.serialization.Serializable`。

以下单窗格片段基于官方 API 整理，未在本地编译。两个按钮模拟进入笔记和返回，实际页面按 ID 读取数据。根页退出交给宿主。

```kotlin
@Serializable data object Notes : NavKey
@Serializable data class Note(val id: String) : NavKey

@Composable
fun NotesFlow() {
    val stack = rememberNavBackStack(Notes)
    val pop: () -> Unit = {
        if (stack.size > 1) stack.removeLastOrNull()
    }
    NavDisplay(
        backStack = stack,
        onBack = pop,
        entryProvider = entryProvider {
            entry<Notes> {
                Button(onClick = {
                    val target = Note("42")
                    if (stack.lastOrNull() != target) stack.add(target)
                }) { Text("打开笔记 42") }
            }
            entry<Note> { note ->
                Button(onClick = pop) { Text("从笔记 ${note.id} 返回列表") }
            }
        }
    )
}
```

[保存返回栈](https://developer.android.com/guide/navigation/navigation-3/save-state)要求上述键实现 `NavKey` 并可序列化。栈恢复的是页面身份。详情内容重新查询，列表滚动位置和编辑草稿另测。若每个条目需要独立的 ViewModel，按同页指南配置生命周期集成与条目装饰器。不要把整个业务对象或 Activity 放进键。

## 从链接打开同一条笔记

以 `https://example.com/note/42` 为例。外部入口沿用 [Manifest 过滤器和域名验证](navigation.md#深链)。Navigation 3 的[深链支持](https://developer.android.com/guide/navigation/navigation-3/deep-links)自 1.2.0 引入，下面是本库的路由策略示例。

1. 冷启动从 Activity 的 Intent 构造 `DeepLinkRequest`。复用 Activity 时还要处理 `onNewIntent`。只消费新事件，避免在每次重组或旋转时重放启动链接。
2. 用 `UriDeepLinkMatcher` 将路径占位符 `{id}` 映射到 `Note.id`。多个匹配器可对匹配结果用 `maxOrNull()` 选最佳项。核对协议、域名、ID 格式及当前账号权限，再展示内容。
3. 冷启动需要返回列表时用 `withBackStack` 生成 `[Notes, Note("42")]`。已在应用内时按产品约定追加或替换，栈顶相同就去重。未命中时冷启动进入列表，热启动保留现有页面并提示。
4. 未登录时暂存经验证的目标 ID，登录后重新校验。目标被删或无权访问时给出可回到列表的路径，退出账号时清理旧账号的栈和草稿。

## 验收

| 操作 | 预期 |
|---|---|
| 连点同一目标、再按返回 | 只需一次就回列表，根栈非空 |
| 详情旋转、系统回收后从最近任务恢复 | 同一个 ID，未重复压栈。进程恢复与强制停止分开测试 |
| 预测性返回滑动后取消，再完成 | 取消保留详情，完成只出栈一次。不要在手势进度回调里删键 |
| 从双栏缩成单栏 | 保留选中 ID 与正确返回顺序，另查[自适应布局](adaptive-layout.md) |

1.3.0-alpha07 的预测性返回参数变化单列在[预发布说明](navigation.md#试用-navigation-3-时的兼容性)，稳定工程无需为该重载改签名。
