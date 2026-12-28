# Compose Navigation 实现

- [Navigation 2 深链](https://developer.android.com/guide/navigation/design/deep-link) · [Navigation 3 实战](navigation3.md)
- 核验日期：2026-11-14 ｜ 版本相关：类型安全路由需 navigation-compose 2.8+；Navigation 3 为独立新库，见文末

## 类型安全路由

用 Kotlin Serialization 定义目的地，不用字符串拼路由：

```kotlin
@Serializable object Home
@Serializable data class NoteDetail(val noteId: String)
@Serializable data class Search(val query: String? = null)
```

```kotlin
val navController = rememberNavController()

NavHost(navController = navController, startDestination = Home) {
    composable<Home> {
        HomeScreen(onNoteClick = { id -> navController.navigate(NoteDetail(id)) })
    }
    composable<NoteDetail> { backStackEntry ->
        val route: NoteDetail = backStackEntry.toRoute()
        NoteDetailScreen(noteId = route.noteId)
    }
}
```

好处：参数类型在编译期检查，重构时不会漏改字符串。

## 返回栈控制

```kotlin
navController.navigate(NoteDetail(id)) {
    launchSingleTop = true          // 重复导航不叠栈
    popUpTo<Home> { inclusive = false }  // 清到某个目的地
}
```

常见需求与写法：

| 需求 | 写法 |
|---|---|
| 防重复点击叠栈 | `launchSingleTop = true` |
| 提交成功后返回并清空表单页 | `popUpTo<Form> { inclusive = true }` |
| 登录后清空整个栈 | `popUpTo(navController.graph.id) { inclusive = true }` |
| Tab 切换保留各自状态 | `popUpTo(startDestination) { saveState = true }` + `restoreState = true` |

## 底部导航与返回栈

这是最容易出错的地方。切 Tab 时如果不处理，会重建页面、丢滚动位置和输入内容：

```kotlin
fun navigateToTab(route: Any) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
```

三行缺一不可：`saveState` 保存离开时的状态，`restoreState` 回来时恢复，`launchSingleTop` 防叠栈。

## ViewModel 作用域

```kotlin
composable<NoteDetail> {
    val vm: NoteDetailViewModel = viewModel()   // 默认作用域 = 该 NavBackStackEntry
}
```

- 默认作用域是当前 `NavBackStackEntry`：离开目的地、从返回栈移除后销毁。
- 需要跨目的地共享时，把 `viewModelStoreOwner` 指定为父 graph 的 entry，**不要**用 Activity 作用域偷懒——会导致状态永不清除。

## 嵌套图

按功能模块拆：

```kotlin
navigation<SettingsGraph>(startDestination = SettingsHome) {
    composable<SettingsHome> { }
    composable<SettingsAccount> { }
}
```

嵌套图的价值：共享 ViewModel 作用域、整体清理返回栈、按模块拆分代码。

## 深链

2026-12-27 核对[官方深链指南](https://developer.android.com/guide/navigation/design/deep-link)。以下为 Navigation Compose 2.8+ 的编程式导航图。把上面的详情目的地替换为此段，沿用 `NoteDetail(val noteId: String)`，示例链接为 `https://example.com/note/42`。

```kotlin
composable<NoteDetail>(
    deepLinks = listOf(navDeepLink<NoteDetail>(basePath = "https://example.com/note"))
) { entry ->
    val route = entry.toRoute<NoteDetail>()
    NoteDetailScreen(noteId = route.noteId)
}
```

要从外部唤起应用，还需在接收链接的 Activity 内声明匹配的过滤器。保留已有的启动过滤器，外部入口 Activity 需允许导出。替换示例域名，并在目的地校验 ID、登录态和访问权限。

```xml
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="https" android:host="example.com" android:pathPrefix="/note/" />
</intent-filter>
```

只有 XML 导航图才通过 `<nav-graph>` 生成过滤器。上面的过滤器不能保证浏览器自动交给应用打开。需要直接打开时按 [Android App Links](https://developer.android.com/training/app-links/verify-applinks) 配置域名验证。分别测冷启动和后台恢复，覆盖未登录、已登录、无权访问、错误路径和目标已删除。

## 常见错误

1. 用字符串路由 `"detail/$id"`，参数类型全靠运行时解析，拼错不报错。
2. 切 Tab 不保存/恢复状态。
3. 用 Activity 作用域的 ViewModel，退出登录后数据还在。
4. `popUpTo` 写错目的地，返回键直接退出应用。
5. 在 `composable` 外面创建 ViewModel，作用域错误导致内存泄漏。
6. 深链没有兜底：目标内容不存在时白屏。

## Navigation 3（已有稳定版）

Navigation 3 由开发者持有返回栈，键类型与保存策略由应用定义。1.2+ 支持深链匹配。Material Adaptive 库已与其集成处理双栏场景。

2026-12-14 核对[官方发布说明](https://developer.android.google.cn/jetpack/androidx/releases/navigation3?hl=en)：Navigation 3 已有稳定线，具体版本见[版本追踪](../00-Metadata/version-tracking.md)的「当前快照」。稳定版和 Alpha 并行发布，不要把 Alpha 专属 API 当作稳定版能力。

Navigation 3 与 Navigation 2 的返回栈模型不同。选型时仍需评估迁移成本及深链需求；已有稳定版不代表现有项目必须迁移。本页示例使用 Navigation 2。新工程参见 [Navigation 3 的返回栈、深链与恢复](navigation3.md)。

### 试用 Navigation 3 时的兼容性

2026-12-20 复核[官方发布记录](https://developer.android.com/jetpack/androidx/releases/navigation3#1.3.0-alpha07)。1.2.2 仍是稳定版。12 月 16 日的 **1.3.0-alpha07** 为 `NavDisplay` 新增 `predictivePopTransformSpec`。原先通过位置参数或尾随 lambda 传入 `predictivePopTransitionSpec` 的调用需要改用命名参数或迁移到新接口。复测时覆盖手势完成、取消及回退后的状态。

本节针对 Navigation 3 预发布版。不要把这些参数写入本页的 Navigation 2 示例。

## 检查项

- [ ] 路由用类型安全方式定义
- [ ] Tab 切换保留状态
- [ ] 返回键行为逐页验证过
- [ ] ViewModel 作用域正确
- [ ] 深链四种状态都测过
- [ ] 目标内容缺失时有兜底
