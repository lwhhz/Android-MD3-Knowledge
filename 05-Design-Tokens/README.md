# Design Tokens

> 核验日期：2026-11-14 ｜ 2026-11-16 校对：与 `00-Metadata/version-tracking.md` 的勾选状态同步（动效数值已取、形状十档已确认）

## 基本原则

**颜色不存值，结构存值。**

M3 的颜色是语义角色，Dynamic color 开启后同一角色在不同设备上就是不同颜色。在这个库里固化十六进制值，只会在换主题、换设备、开启动态取色时全部错位。

| 令牌类 | 是否存值 | 原因 |
|---|---|---|
| 颜色 | ❌ 只存角色名 | 受 dynamic color 影响，值不稳定 |
| 字阶 | ✅ 结构 + 数值 | 30 档 = 15 baseline + 15 emphasized；**Compose 实现值已逐档核对**（material3 1.5.0 sources jar，2026-11-22，30/30 一致）；官网设计值仍只在图片/令牌模块 |
| 形状 | ✅ 存值 | **十档圆角**（0/4/8/12/16/20/28/32/48/full），2026-11-16 已确认；[主题映射](../01-Foundations/shape-system.md)按依赖区分，1.5.0 有八个属性 |
| 动效 | ✅ 存族 + 值，标注代际 | **spring 数值已获取**（12 组 damping/stiffness，见 `motion.json`，`verified: true`）；easing + duration 标为 legacy，仍用于平台转场 |

## 使用流程

1. **颜色** → 用 [Material Theme Builder](https://m3.material.io/theme-builder) 生成 `ColorScheme`，粘贴到项目 `ui/theme/Color.kt`，在 `colors.json` 只登记「用哪个角色做什么」。
2. **字阶** → 从 `typography.json` 取值构造 `Typography`，更换品牌字体后复核行高与字距。构造器差异见[字阶实现](../03-Android-Compose/typography.md)。
3. **形状** → 先查 [shapes.json](shapes.json) 的 `compose_mapping`。1.5.0 的 None / Full 使用 `RectangleShape` / `CircleShape`，预发布属性见[形状说明](../01-Foundations/shape-system.md)。
4. **动效** → 先读 `01-Foundations/motion.md` 的判断规则，新代码优先用 `motion.json` 的 spring 数值；easing/duration 仅用于平台转场（legacy，官方标 no longer maintained）。

## 禁止

- 从设计稿截图吸色，然后写成「官方色值」。
- 把第三方 Figma 复刻 Kit 的令牌标为官方。
- 只存一组值就宣称「完整 MD3 色彩系统」——缺深色主题和 dynamic color 的都不算。
- 把品牌自定义令牌和官方令牌混在同一个文件里。自定义令牌请单独放 `brand.json`（本库未提供，按需新建），并注明「本项目品牌，非 MD3 官方」。

## 校验

改完令牌后，按[评审清单](../07-Development-Rules/ui-review-checklist.md)核对浅色、深色及启用动态色后的回退路径。
