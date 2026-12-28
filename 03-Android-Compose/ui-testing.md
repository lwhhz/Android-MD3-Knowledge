# Compose UI 自动化与视觉回归

2026-12-27 对照[测试配置](https://developer.android.com/develop/ui/compose/testing)、[测试 API](https://developer.android.com/develop/ui/compose/testing/apis)、[无障碍检查](https://developer.android.com/develop/ui/compose/accessibility/testing)和[截图测试](https://developer.android.com/training/testing/ui-tests/screenshot)。以下为测试方案，代码编译与设备执行分开记录。

## 从一条业务断言开始

对[取件码表单](text-input.md)，要验证空提交被拦截、一次输入 9 位时整次拒绝、前导零不丢失、展示空格不会进入结果。测试文件放在应用模块的 `src/androidTest`，使用项目的 AndroidJUnitRunner、JUnit 4 和同一 Compose BOM。添加 `androidTestImplementation("androidx.compose.ui:ui-test-junit4")`。使用空测试宿主时另加 `debugImplementation("androidx.compose.ui:ui-test-manifest")`。

以下片段面向 Compose UI 1.13.1，使用 `androidx.compose.ui.test.junit4.v2.createComposeRule`、`androidx.compose.ui.test.*` 和 JUnit 的 `Rule`、`Test`、`Assert.assertEquals`。假设测试界面只有一个可编辑字段。正式多字段表单改用能唯一标识目标的语义或测试标签，文案从测试语言对应的资源获取。

```kotlin
class PickupCodeTest {
    @get:Rule val rule = createComposeRule()

    @Test fun submitOnlyCompleteRawCode() {
        val submitted = mutableListOf<String>()
        rule.setContent { MaterialTheme { PickupCode { submitted.add(it) } } }
        val field = rule.onNode(hasSetTextAction())
        val submit = rule.onNodeWithText("确认")
        submit.performClick()
        rule.onNodeWithText("请输入完整的 8 位数字").assertIsDisplayed()
        rule.runOnIdle { assertEquals(emptyList<String>(), submitted) }
        field.performTextInput("012345678")
        submit.performClick()
        rule.runOnIdle { assertEquals(emptyList<String>(), submitted) }
        field.performTextInput("01234567")
        submit.performClick()
        rule.runOnIdle { assertEquals(listOf("01234567"), submitted) }
    }
}
```

在目标工程运行 `gradlew.bat :app:connectedDebugAndroidTest`，按实际模块、变体和设备选择调整。定位失败先打印语义树 `rule.onRoot().printToLog("Form")`。父节点合并语义时再查 `useUnmergedTree = true`。明确异步完成条件，使用测试时钟或等待可观察状态，避免固定休眠。

## 一项改动要保留哪些证据

| 层次 | 操作 | 证据与边界 |
|---|---|---|
| 交互 | 追加 9 位粘贴、选区替换、重复提交、旋转恢复用例 | 记录原始回调、错误状态、焦点。语义输入不能替代真实输入法或剪贴板 |
| 无障碍 | 在兼容的设备测试中增加 `androidx.compose.ui:ui-test-junit4-accessibility`，对 AndroidComposeTestRule 启用 `enableAccessibilityChecks()` 后触发操作 | 保存报告。另用 TalkBack 和键盘走完错误提示、修正与提交 |
| 视觉 | 固定预览数据，分别保存空、错误、已填的参考图 | 比较标签换行、边界、留白和前景色。截图无法证明事件和读屏行为 |

## 截图差异的处理流程

1. 用仓库已有的截图测试框架固定渲染环境、窗口 dp、密度、字体、区域、系统版本与主题。固定动态色种子或关闭动态色，停止不确定动画，使用本地测试数据。
2. 最小组合建议包含窄屏浅色、窄屏深色大字、宽屏和 RTL。以页面、状态、配置命名。比较同一渲染器生成的参考图和当前图，保留差异图。
3. 先排除机器字体和渲染环境变化，再定位布局或颜色回归。仅有经确认的设计变更才更新基线，记录理由。不要通过放宽全局阈值掩盖局部错位。
4. 结果按[评审清单](../07-Development-Rules/ui-review-checklist.md)区分已执行、失败与未验证项。
