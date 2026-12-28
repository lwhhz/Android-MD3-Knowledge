# 状态式文本输入与表单校验

适用 Material 3 1.5.0、Foundation 1.13.1。2026-12-27 对照[官方迁移指南](https://developer.android.com/develop/ui/compose/text/migrate-state-based)、[Foundation 发布记录](https://developer.android.com/jetpack/androidx/releases/compose-foundation#1.13.0-alpha03)与[状态保存指南](https://developer.android.com/develop/ui/compose/state-saving)。字段外观见[文本框](../02-Components/text-fields.md)。

## 先决定谁持有草稿

| 需求 | 选择 | 恢复边界 |
|---|---|---|
| 页面内临时输入 | `rememberTextFieldState()` | 通过可保存状态机制恢复。调用点离开且其状态被丢弃时不能依赖它 |
| 多步表单共用 | 由同一作用域的 ViewModel 持有 `TextFieldState` | 可跨配置变更。需要进程重建时另用 `SavedStateHandle` 配合 `TextFieldState.Saver`，或只保存必要字段并重建 |
| 编辑长文 | 数据层按草稿 ID 保存正文 | 恢复 ID 后读取草稿，处理远端版本冲突，不把全文塞进 Bundle |

一个字段只保留一份可编辑状态。异步数据到达时，`initialText` 不会主动覆盖正在编辑的值。只在首次加载且字段尚未修改、切换记录或用户主动重置时通过 `edit` 更新。切换 ID 时同步处理光标与错误状态。

## 示例 · 8 位取件码

此例约定只收 ASCII 数字，粘贴超限时整次拒绝。原始值 `12345678` 展示为 `1234 5678`。提交事件传原始字符串，保留前导零。需要 Compose Runtime、Material 3、Foundation，输入扩展从 `androidx.compose.foundation.text.input.*` 导入。以下为界面片段，服务端校验与请求去重由调用方处理。

```kotlin
@Composable
fun PickupCode(onSubmit: (String) -> Unit) {
    val code = rememberTextFieldState()
    var attempted by rememberSaveable { mutableStateOf(false) }
    val valid = code.text.length == 8 && code.text.all { it in '0'..'9' }
    val showError = attempted && !valid
    Column {
        OutlinedTextField(
            state = code,
            label = { Text("取件码") },
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            inputTransformation = InputTransformation.maxLengthReject(8).then(
                InputTransformation {
                    if (asCharSequence().any { it !in '0'..'9' }) revertAllChanges()
                }
            ),
            outputTransformation = OutputTransformation {
                if (length > 4) insert(4, " ")
            },
            isError = showError,
            supportingText = { Text(if (showError) "请输入完整的 8 位数字" else "仅限 8 位数字") }
        )
        Button(onClick = {
            attempted = true
            if (valid) onSubmit(code.text.toString())
        }) { Text("确认") }
    }
}
```

## 三个容易漏测的边界

1. **输入与展示分离**。过滤发生在用户编辑时，程序调用 `edit` 可绕过输入过滤，所以提交时也检查格式。展示空格由 `OutputTransformation` 插入，不手算光标偏移。
2. **粘贴语义**。空字段粘贴 9 位数字，本例保持空值。允许部分输入时可选择 `maxLengthTrim(8)`，需向用户说明截断。按用户感知字符计数的备注要单独定义 emoji、组合字符和服务端长度规则。
3. **异步校验**。请求绑定提交时的值。返回后仅在值和请求标识仍匹配时展示错误，修改后移除旧错误。提交中按业务需要禁用重复提交。

验收时依次覆盖空提交、粘贴带空格内容、前导零、分隔处退格、选区替换、旋转、后台进程重建和软键盘遮挡。可直接使用[自动化测试示例](ui-testing.md)。
