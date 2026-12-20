# OFFBEAT 离拍 · 2026 冬季现场季

> 位置：`09-Sample-Apps/Offbeat/`<br>
> 形态：Material 3 Expressive **产品场景**示例 · 独立单页 · 零构建 HTML / CSS / 原生 JS<br>
> 建立时间：2026-12-14<br>
> 定位：一个虚构的独立音乐现场季，用真实任务（看排期 → 筛阵容 → 试听 → 算票 → 确认凭证）串起知识库里的 Expressive 组件与动效规则。

![浅色首屏](docs/shot-01-hero-light.png)

| 阵容与筛选 | 票务与数量选择 |
|---|---|
| ![阵容](docs/shot-02-lineup-light.png) | ![票务](docs/shot-03-tickets-light.png) |

| 深色首屏 | 移动导航 | 移动底部面板 |
|---|---|---|
| ![深色首屏](docs/shot-04-hero-dark.png) | ![移动导航](docs/shot-05-mobile-nav.png) | ![移动底部面板](docs/shot-06-mobile-sheet.png) |

## 1. 这个示例回答什么

**一个真实产品怎么把最新的 Expressive 组件用得不生硬，同时保留大胆、高对比的视觉个性？**

| 目标 | 在页面里的落点 |
|---|---|
| 产品场景优先 | 不是组件陈列柜：先看三夜、筛阵容、点一行试听、算票档与数量、生成演示凭证 |
| 大胆高对比 | 酸橙黄 / 钴蓝 / 朱橙 / 墨黑 / 骨白的品牌色块，超大黑体字、票根与印刷海报元素；明暗两套主题 |
| 动画丰富且完整 | 首屏入场与海报倾斜、走马灯、Split Button、FAB Menu、轮播吸附、主题圆形揭示、滚轮字段、底部面板拖拽、Shape morph 加载、本地合成声场与 64 条环形频谱 |
| 真实可操作 | 可切换主题、筛选阵容、切换即兴片段、暂停 / 继续 / 关闭试听、选票档与数量、输入校验、确认并生成假凭证 |
| 零外部依赖 | 无 npm、无字体 CDN、无图片外链、无音频文件、无图标字体；所有图形是内联 SVG / CSS，图标是自绘 SVG |
| 不是官方实现 | 所有 Expressive 组件均为网页近似实现；状态与限制见下方「与知识库对照」 |

所有活动、艺人、场地、票价、凭证编号和二维码均为**虚构演示数据**。二维码不可扫描，凭证不能入场；试听是浏览器实时合成的节拍，不是任何虚构艺人的真实作品。

## 2. 直接查看

```powershell
# 方式 A：双击
start index.html

# 方式 B：本地静态服务（推荐；主题持久化更稳定）
python -m http.server 8080
# 打开 http://localhost:8080/
```

- **主题**：默认跟随系统；切换后写入 `localStorage`（键 `offbeat-theme`）；`?theme=dark|light` 可强制覆盖。`file://` 下个别浏览器会按文件隔离 `localStorage`，此时可用本地静态服务，或使用查询参数。
- **主题动效**：支持 View Transitions API 的浏览器用圆形揭示；不支持或开启「减少动态效果」时直接切换。
- **试听**：点击阵容任意一行或蓝色 Deck 上的播放按钮后，由 Web Audio 在本地合成节拍；没有任何网络请求。浏览器不支持 Web Audio 时会用 Snackbar 提示，页面其余部分不受影响。
- **浏览器**：按 2026 年现代浏览器（Chrome / Edge / Firefox / Safari 的新版本）编写；实际只在 Chrome 159 上做了自动化验证，详见第 9 节。

## 3. 页面结构与数据

| 区块 | 用户能做什么 |
|---|---|
| Hero | 看主题、日期、地点、规模；打开 Split Button 选择票档或直接进入票务面板；跳到阵容 |
| 三夜轮播 `#nights` | 左右滑动查看三夜；用上一夜 / 下一夜按钮或拖动；「订这一夜」打开票务面板并预选单夜票；「看阵容」筛到对应夜晚并滚动过去 |
| 阵容 `#lineup` | 用 Connected Button Group 按日期筛选；点任意一行开始 / 暂停该艺人的生成式试听；可清空到「全部」 |
| 本地合成 `#listen` | 播放 / 暂停、换一段即兴片段；看环形频谱与波浪进度；切到任意阵容行会自动换到那一夜的调子 |
| 票务 `#tickets` | 选票档、调整 1–6 张票数（拨动、键盘、滚轮、文本输入）、看合计；打开票务面板，确认后生成演示凭证 |
| 页脚 | 看实现说明、知识库、官方入口；回到顶部 |

**虚构数据**

- 日期：2026.12.18（周五）—12.20（周日）；地点：上海 · 滨江声仓（虚构）。
- 三夜：开灯夜 / 失真夜 / 余波夜；每夜 4 组，共 12 组虚构艺人。
- 票档：单夜票 ¥268；三日通票 ¥598；双人通票 ¥1,096。
- 数量上限 6 张；超过 6 张时字段会把值夹到上限，文本输入 1–6 之外会显示内联错误。

## 4. 与知识库对照：最新 Expressive 组件怎么落地

> 重要前提：知识库明确记录 Split Button、FAB Menu、Loading Indicator 的 **Web Expressive 暂不可用**，Shape morph 的 Web 也标为不可用；Button Group 与 Scroll Fields 在库中没有官方 Web Expressive 实现的记录。因此，本页的对应组件全部是**按知识库规范自行编写的网页近似实现**，不是 Google 官方 Web 组件，也不代表 Compose API 的运行时行为。

| 页面里的用法 | 知识库依据 | 实现要点 / 与官方的差异 |
|---|---|---|
| **Split Button**（Hero「预留席位」+ 下拉菜单） | [split-button.md](../../02-Components/split-button.md)、[expressive-components.md](../../02-Components/expressive-components.md) | M 档：56px 高、2px 段间距、相邻内角 4px、hover / pressed 内角变 12px、触控扩展；尾部只能是菜单图标，展开时用 **standard** 动效旋转 180°；菜单 4px 间距、与尾部对齐。读屏可分别操作两段；菜单用 `role="menu"` 管理初始焦点、方向键与 Escape。Web Expressive 不可用 → 网页近似。 |
| **FAB Menu**（右下角分享菜单） | [fab-menu.md](../../02-Components/fab-menu.md)、[expressive-components.md](../../02-Components/expressive-components.md) | 触发 FAB 固定 56px；只在 Hero 离开视口后出现；**3 项**（在同一类别「分享演出」内）且有文字标签与图标；右侧 16px（≥840px 时 24px）边距；菜单项 56px、间距 4px。它不出现于 Hero；试听播放器或对话框打开时隐藏，避免与播放器 / 模态抢焦点；页面没有 navigation rail。Web Expressive 不可用 → 用 `role="group"` 的披露式菜单近似（不是完整 ARIA menu 组件）。 |
| **Loading Indicator**（「确认预留」按钮内） | [loading-indicator.md](../../02-Components/loading-indicator.md) | 只用于不可知进度的 1.4 秒演示等待；圆形容器 + 自绘 7 形 morph 循环（`role="progressbar"`，带加载对象标签）；等待结束后直接进入成功结果，**没有** 从 loading 切到 determinate progress；减少动态效果时保持静态形状。Loading Indicator 在 material3 1.5.0 仍为实验 API；Web 不可用 → 网页近似；7 个轮廓是自行生成的，不是官方 MaterialShapes 几何数据。 |
| **Connected Button Group**（阵容日期筛选、票档选择） | [button-group.md](../../02-Components/button-group.md) | 组内 2px 间距、按钮最小高度 48px；容器撑满所在区域且不换行；选中态把当前段 morph 成全圆角，未选中保持外圆内方；单选用 `aria-pressed`，方向键移动焦点、Enter / Space 选择；组容器不加焦点。Connected 只用于「选项」（日期、票档），标准动作仍是普通按钮。 |
| **Scroll Field**（票数 1–6） | [scroll-fields.md](../../02-Components/scroll-fields.md) | 三行视觉：上方未选中值、居中放大的当前值、下方未选中值；拨动 / 滚轮（仅在字段获得焦点时，避免劫持页面滚动）/ ↑↓ / Home / End 调整；必须有第二条输入路径：键盘图标按钮切到文本框，1–6 之外显示内联错误并保留焦点；中心是 `role="spinbutton"`；上限 6 张、不循环。Web 无官方实现 → 网页近似。 |
| **Shape morph**（首屏印章、加载指示器） | [shape-system.md](../../01-Foundations/shape-system.md)、[expressive-components.md](../../02-Components/expressive-components.md) | 自研 48 点径向形变：7 个轮廓（圆、方圆形、四叶、七角星、花边、椭圆、水滴）→ Catmull-Rom 采样 → 三次贝塞尔路径。首屏印章在切换主题、播放 / 暂停时换形；加载器在等待时换形。该能力在知识库标注的 Compose / Web 状态均不是稳定能力；本页不复制 MaterialShapes 数据。 |
| **波浪进度**（试听进度） | [progress-indicator / 波浪进度相关条目](../../02-Components/progress-indicator.md)、[expressive-components.md](../../02-Components/expressive-components.md) | 两条重复路径的 SVG 波浪：轨道 + 裁剪填充；`role="progressbar"` 带 0–100 的 `aria-valuenow`；播放时波浪移动，暂停时静止；减少动态效果时关闭平移动画。按官方式样做网页近似，不是 Compose 的 `LinearWavyProgressIndicator`。 |
| **主题 / 动效 / 形状 / 色彩令牌** | [motion.json](../../05-Design-Tokens/motion.json)、[typography.json](../../05-Design-Tokens/typography.json)、[shapes.json](../../05-Design-Tokens/shapes.json)、[color-system.md](../../01-Foundations/color-system.md) | CSS 变量直接对应知识库数值：Expressive / Standard 的 spatial / effects Web 等效曲线；两类轴分工明确（位移可过冲，颜色 / 透明度不过冲）；十档圆角中实际使用了 4 / 8 / 12 / 16 / 20 / 28 / 32 / Full；光暗 26 角色语义色；标题使用字阶的粗体（emphasized）方向。 |
| **Carousel**（三夜排期） | [carousel.md](../../02-Components/carousel.md) | 非全屏近似：条目 28px 圆角、8px 间距、横向吸附；当前项标记加尺寸反馈（减少动态效果时取消）；标题行外的上一夜 / 下一夜按钮提供非横向滑动入口；索引通过 `role="status"` 更新；没有用视差（官方规范里有视差，本页为减少在竖向页面中的运动负担而省略）。 |
| **Bottom Sheet → Side Sheet**（票务面板） | [bottom-sheet.md](../../02-Components/bottom-sheet.md)、[side-sheet.md](../../02-Components/side-sheet.md) | 紧凑 / 中等断点：底部面板，初始高度 **50svh**，最大宽度 640px，顶部圆角 28px，`surfaceContainerLow` 容器；48px 拖拽手柄（点击 / 拖拽 / Enter / Space 切换高度，向下拖关闭、上拉展开）；点遮罩必关、Escape 关闭、成功时扩展到 88svh。≥840px 切为右侧模态 Side Sheet：宽度不超过 400px、左侧 16px 圆角、全高、有关闭按钮。焦点由原生 `dialog` 约束，打开后落在关闭按钮，关闭后回到触发元素。 |
| **Snackbar**（分享反馈） | [snackbar.md](../../02-Components/snackbar.md) | 反色角色（inverseSurface / inverseOnSurface）；无图标、无动作、4.5 秒自动消失；同一时刻只保留一条；播放器打开时自动上移避开；`role="status"`。 |
| **按钮按下形变** | [buttons.md](../../02-Components/buttons.md)、[shape-system.md](../../01-Foundations/shape-system.md) | 圆角按钮按下时从 Pill 变为 12px 内圆角再弹回（M 档按下 C 行值）；点击位移用 Expressive spatial 曲线，颜色 / 不透明度只用 effects 曲线。 |
| **底部面板 / Dialog 的焦点与键盘** | [dialogs.md](../../02-Components/dialogs.md)、[accessibility.md](../../01-Foundations/accessibility.md)、[android-ui-rules.md](../../07-Development-Rules/android-ui-rules.md) | 用原生 `<dialog>` 的 top layer；打开时焦点进入面板，Escape 关闭，关闭后把焦点还给触发元素；遮罩可关闭；关闭动画期间阻止重复关闭；确认按钮处于「进度中」时用 `aria-busy` + `aria-disabled` 保持焦点，不把焦点丢到 body。 |

版本状态只按知识库快照记录，没有在这里猜版本号：本页本身不依赖任何 Compose artifact，故不声明依赖版本；对照请读 [version-tracking.md](../../00-Metadata/version-tracking.md)（2026-12-14 复核：`androidx.compose.material3` **1.5.0 Stable** / **1.6.0-alpha02 Alpha**；`compose-bom` **2026.12.00**）。加载指示器、MaterialShapes 的实验注解状态见 [expressive-components.md](../../02-Components/expressive-components.md)（1.5.0 仍包含相关内容）；Scroll Fields 的 API 注解在知识库中未逐参数核验，本页不据此判断 Compose 稳定性。

## 5. 动效清单：每一处为什么动

| 动效 | 触发 / 位置 | 它回答的问题 | 减弱动效时 |
|---|---|---|---|
| 主标题逐字入场、海报落入、蓝色圆盘 / 星形 / 印章入场 | 首屏首次加载 | 注意力转移：先看标题与海报；只发生一次 | 移除位移与旋转，内容直接呈现 |
| 海报随指针轻微倾斜（±10° / ±8°） | 首屏海报；仅 `hover: hover` 且 `pointer: fine` | 状态 / 空间：海报是一个可被「拿起」的物件（装饰，不影响理解） | 关闭 |
| 印章换形 | 切换主题、播放 / 暂停 | 环境 / 状态变化：与主题及声场状态同步 | 直接换形，无插值 |
| 顶部关键词走马灯 | Hero 下方 | 注意力转移：重复关键数字；纯装饰，内容对读屏隐藏 | 停止，隐藏第二组与暂停按钮 |
| Split Button 尾段旋转 180°、菜单展开 | 打开票档菜单 | 状态变了：菜单已展开；按知识库用 **standard** 动效 | 取消过渡；菜单直接显示 |
| FAB 旋转成关闭图标、菜单项错峰浮入 | 分享菜单打开 / 关闭 | 来自哪里：菜单从 FAB 展开；关闭后收回 | 无动画 |
| 轮播条目吸附、当前项轻微放大、计数字更新 | 点箭头 / 滑动 | 去了哪里：当前观看的是哪一夜 | 取消缩放与平滑滚动（`auto`） |
| 按钮 / 图标按钮按下的圆角 morph | 所有按钮、图标按钮、分段选项 | 状态变了：按下 / 选中反馈；松开后弹回 | 瞬时切换 |
| 主题圆形揭示（View Transition） | 点击主题按钮 | 状态变了：主题切换的起点与范围 | 直接切换主题 |
| 票务面板滑入 / 收起、背景淡入、成功时扩展 | 打开 / 关闭 / 确认 | 来自哪里与状态：面板从底部或右侧进入；成功后展示凭证 | 瞬时出现 / 消失 |
| 数量值弹一下、合计跳动 | 滚轮字段或数量变化 | 状态变了：当前值与合计已更新 | 取消跳动 |
| 加载指示器 7 形 morph 循环 | 「确认预留」后的 1.4 秒等待 | 进行中：正在处理、进度不可知；不切换为 determinate | 静止形状 |
| 合成器频谱 64 条柱、播放器均衡器小柱、波浪进度 | 播放 / 暂停 / 换段 | 状态与进行中：声音正在发生、进度在哪里 | 频谱与均衡器静止；波浪停止平移，保留进度位置 |
| 票务面板拖拽（仅紧凑布局） | 拖动手柄 | 状态：面板高度变化 / 关闭 | 取消拖拽过渡；仍可用按钮、手柄点击与 Escape 完成同样的事 |
| FAB 出现在 Hero 之后 | 滚出首屏 | 注意力转移：全局入口只在不再遮挡主转化区时出现 | 无入场动画 |

动效数值：

- 位移 / 缩放 / 旋转使用知识库的 Expressive spatial Web 曲线（fast 350ms、default 500ms、slow 650ms）；颜色 / 透明度只使用 effects 曲线（150 / 200 / 300ms，y 值不超过 1）。
- Split Button 尾段旋转按知识库要求使用 **standard** 默认 spatial 曲线（500ms）；关闭动作比打开更快（如票务面板进入 500ms、退出 300ms）。
- 不使用逐帧弹簧库：CSS 用官方给出的等效曲线近似，JS 只负责交互驱动的路径、拖拽、画布与状态。
- 所有 `prefers-reduced-motion: reduce` 下的规则见 [site.css](assets/css/site.css) 末尾的 reduced-motion 区块；JS 同时在切换主题、初始化形状、轮播滚动、试听频谱和面板时序上读取同一媒体查询。

## 6. 设计系统怎么落

**色彩**（[tokens.css](assets/css/tokens.css)）

- 浅色与深色各用一套语义角色：`primary / onPrimary / primaryContainer / onPrimaryContainer` … `surfaceContainerLowest..Highest`、`outline / outlineVariant`、`inverse*`、`error*`。页面组件只读语义变量；知识库中「container 不能直接当文字色」的规则在页面里被遵守。
- 固定品牌色块（钴蓝阵容区、墨黑试听区、橙色票根、酸橙黄海报）在两种主题中保持品牌身份；它们的 `on-*` 文字色固定并已逐对检查对比度。
- 关键对比（WCAG 相对亮度计算）：浅色 `onSurface` 16.2:1、`onSurfaceVariant` 7.0:1；深色 17.1:1 / 11.4:1；固定区 `bone on blue` 6.97:1、`acid on blue` 6.72:1、`ink on orange` 6.07:1、`bone on ink` 16.93:1。
- 2026-12-14 用脚本扫描了初始状态可见文本节点的计算颜色与最近不透明背景色：浅色 / 深色各 0 个低于阈值。它不是完整的 WCAG / axe 审计，也没有覆盖所有对话框状态。

**字体**（[typography.json](../../05-Design-Tokens/typography.json)）

- 本地字体栈：`Arial Black` → `Noto Sans SC Black` → `Noto Sans SC` → `PingFang SC` → `Microsoft YaHei UI`；UI 正文字体栈以 `Segoe UI` / `Noto Sans SC` 开头；等宽小字用 `Cascadia Mono` / `Consolas` 兜底。**没有网络字体**。
- 15 档 baseline 字阶以 rem 变量提供；Emphasized 采用字重加粗方向；中文正文行高按知识库的语言系数放宽（正文 1.65 / 1.62）。
- Hero 与区块标题使用 `clamp()` 的编辑式展示扩展（下限分别对齐 displayLarge 57px 与 displaySmall 36px），这是网页场景的产品决策，不是额外的 M3 字阶。

**形状**（[shapes.json](../../05-Design-Tokens/shapes.json)）

- 十档全部写入 tokens；页面实际使用 4px（Split Button 内角）、8px（标签 / 输入框小圆角）、12px（按钮按下态 / 菜单项圆角）、16px（面板内角 / Side Sheet 圆角 / 数量高亮）、20px（卡片 / 轮播项按下）、28px（轮播项 / 底部面板顶部）、32px（海报 / 票根 / Deck 容器）、Full（胶囊按钮）。没有 10 / 11 / 13 这类中间值。
- 形状变化只用于交互状态（按钮按下、选中、加载、主题）与结构适应（面板圆角），不做与状态无关的随机 morph。

**间距与布局**

- `space25`–`space900` 使用知识库 8dp 体系（`space100 = 8`，4 / 6 / 10 / 12 / 14 为嵌套单位）；页面级留白与栅格使用 `clamp()`，栅格在 1440px 时两侧总留白为 176px，给固定 FAB 留出车道，避免它在桌面端压住列表动作。
- 布局：Hero 双栏（≲1220px 时元信息改为纵向行，≲980px 时 Hero 单栏）、Night 轮播横向出血、阵容双列（≲980px 单列）、试听与票务双列（≲980px 单列）。所有断点按窗口宽度，不按设备名。

**主题与数据**

- 主题优先级：`?theme=` 参数 > `localStorage` 上次选择 > 系统偏好；系统偏好只在没有保存过手动选择时跟随。
- 所有数据都在 HTML / JS 内；`aria-live` 区域、订单状态和对话框焦点都由原生控件驱动。

## 7. 交互与状态：加载 / 空 / 错 / 有内容

| 状态 | 页面里的落点 |
|---|---|
| 有内容 | 三夜库、12 组阵容、票档、生成式试听、成功凭证 |
| 加载 | 确认预留按钮内的 Loading Indicator + `aria-busy`；1.4 秒后切到成功；**不在加载中切 determinate** |
| 空 | 阵容空态组件已实现（`#lineup-empty`，带「查看全部阵容」恢复按钮）；当前静态数据不会触发，代码在无匹配日期时显示它 |
| 错误 | 票数文本输入非法时显示内联错误、`aria-invalid`、焦点回到输入框；Web Audio 不可用或启动失败时用 Snackbar 给出可理解提示并保持页面可用 |
| 减少动态效果 | 所有装饰性位移、旋转、走马灯、频谱动画、形状 morph、主题揭示被禁用或降级；加载流程仍会完成，不依赖动画完成业务 |
| 焦点与键盘 | 跳过链接、可见 3px 焦点环、原生 `<dialog>` 焦点域、关闭后焦点归还；Split / FAB / 轮播 / 滚轮字段 / 分组均支持键盘替代；拖拽手柄可点击并与 Enter / Space 等效 |

- 可点击区域最小 48px；`.btn--s` 与 `.icon-btn--s` 的视觉高度为 40px，同时用 `::before` 扩大 4px 热区到 48px；数量字段的上下按钮、拖拽手柄与分段按钮为 48px，FAB 为 56px。
- 选中的第二信号：`aria-pressed` + 形状 / 颜色变化；加载中按钮保留文字「正在锁定席位」；错误态同时使用文案、边框粗细与 `aria-invalid`。

## 8. 文件结构

```
Offbeat/
├── index.html               单页语义结构与内联 SVG 图标库
├── README.md                本文件
├── assets/
│   ├── css/
│   │   ├── tokens.css       语义色、字阶、十档形状、8dp 间距、官方 Web 动效曲线
│   │   └── site.css         组件、布局、动效、断点、reduced-motion
│   └── js/
│       └── app.js           主题、形状引擎、分享、Split / FAB、票务、导航与面板、Web Audio 合成器
└── docs/
    ├── shot-01-hero-light.png
    ├── shot-02-lineup-light.png
    ├── shot-03-tickets-light.png
    ├── shot-04-hero-dark.png
    ├── shot-05-mobile-nav.png
    └── shot-06-mobile-sheet.png
```

没有 `package.json` / 构建脚本；没有第三方 CSS、JS、字体、图标包、图片或音频。`app.js` 的组织顺序：theme → shape morph → shared feedback → header / ticker → FAB / share → split button → segmented groups → order / scroll field → carousel → lineup → synth engine → player / canvas → dialogs → boot。

## 9. 实际验证记录

**验证环境**：Playwright 1.65.0 + Google Chrome 159（headless），2026-12-14；人工查看截图。测试脚本不在仓库内（它是临时验证工具，不是页面运行依赖）。

| 检查 | 结果 |
|---|---|
| 视口 320×720、360×800、390×844、768×1024、1024×900、1280×800、1440×900、1920×1080 | 均无页面级横向溢出；`documentElement.scrollWidth ≤ innerWidth`（`scrollbar-gutter: stable` 会占用少量宽屏滚动条槽） |
| 将根元素字号设为 200%（模拟文本放大）在 1440 与 390 宽下 | 无页面级横向溢出；未做完整的 200% 下全流程操作验证，也不声称覆盖所有 OS 级文本放大行为 |
| 主题 | 切换 / 记忆 / 刷新后保持 / `?theme=dark|light` 覆盖 / 系统 `prefers-color-scheme: dark` 生效 |
| Split Button | 菜单打开、首项聚焦、Escape 关闭并回到尾部按钮；菜单项打开票务面板；关闭后焦点回到 Split 主段 |
| 票务面板 | 打开 / Escape / 遮罩点击 / 关闭按钮 / 焦点归还；底部 50svh 初高、点击手柄展开到 88svh、上拉展开、适度下拉收起、大幅下拉关闭；处理中按 Escape 会取消计时，稍后不会弹出成功；重开为确认态；成功态生成 `OBF-26-<票档>-<数量>-<随机码>` 与确定性假二维码 SVG |
| 滚动字段 | ↑ / End 键、拖拽、聚焦后的滚轮已测；Home 已在代码中实现但未单独自动化点测；文本模式非法输入出现错误并保留焦点；合法输入按 Enter 应用并回到滚轮；错误与合计联动 |
| 分组键盘 | 方向键只移动焦点，Enter 选择；`aria-pressed` 与合计保持同步 |
| 阵容与合成器 | 日期筛选、空的显示数量、行点击启动 / 暂停 / 切换、换一段、进度前进、播放器出现与关闭、FAB 在播放器期间隐藏并在关闭后回归；全程无控制台 / 页面错误 |
| FAB | 依次打开、Tab 进入第一项、Escape 关闭并还焦点；复制链接 / 复制邀请文案 / 保存海报触发 Snackbar 与 SVG 下载 |
| 移动导航 | 打开、初始焦点在关闭按钮、链接关闭后滚动并聚焦目标标题、导航内 CTA 关闭导航后打开票务面板并最终把焦点还给菜单按钮 |
| 网络 | 页面请求只包含 4 个本地文件（`index.html`、`tokens.css`、`site.css`、`app.js`）；无外部请求 |
| DOM 基础无障碍 | 无重复 `id`；可见控件都有可访问名称；输入框有标签；`dialog` 都有可访问名称 |
| 减少动态效果 | 模拟媒体查询后，走马灯 / 逐字入场 / 轮播缩放 / 导航 / 进度波浪均停止；票务面板瞬开、加载路径不变形但流程仍完成 |
| 计算的文字对比度初扫 | 初始状态浅色 / 深色各 0 个未达阈值的可见文本节点（脚本只处理实色背景叶子文本） |

**没有验证 / 明确限制**

- 没有在 Firefox、Safari、真实手机、屏幕阅读器（VoiceOver / TalkBack / NVDA）或硬件音频输出上实测；Web Audio 的实际音色会随设备与音量设置不同。
- 没有做完整的 axe / WCAG 审计；第 9 节的对比度扫描不代表全站 WCAG 合规声明。
- 票务面板 / 侧面板的按钮区高度、Split Button 的尺寸档位是网页近似，不是所有官方 Measurements 的逐像素复刻。
- 在窄屏上，固定 FAB 仍可能在滚动过程中与右下角的内容短暂重叠（桌面端通过 88px 页边距避开了列表操作区）；这是固定操作按钮的常见取舍，目前没有做「进入列表区自动隐藏」的滚动避让。
- 阵容空态当前无法通过正常数据触发；错误态只覆盖票数输入与 Web Audio 不可用，没有网络错误路径（页面无网络请求）。
- 没有做国际化、真实售票 / 支付、日历导出、PWA、动态取色、路由或服务端。
- 没有改动 `09-Sample-Apps/README.md` 的总目录与仓库 `CHANGELOG.md`；如果要把 Offbeat 加入索引或变更日志，建议作为单独的小改动提交。

## 10. 规范依据与版本口径

主要依据（均来自本仓库知识库；本页不复制官方文档全文）：

- 动效：[01-Foundations/motion.md](../../01-Foundations/motion.md)、[05-Design-Tokens/motion.json](../../05-Design-Tokens/motion.json)
- 形状：[01-Foundations/shape-system.md](../../01-Foundations/shape-system.md)、[05-Design-Tokens/shapes.json](../../05-Design-Tokens/shapes.json)
- 字体与色彩：[01-Foundations/typography.md](../../01-Foundations/typography.md)、[05-Design-Tokens/typography.json](../../05-Design-Tokens/typography.json)、[01-Foundations/color-system.md](../../01-Foundations/color-system.md)
- 间距与布局：[01-Foundations/spacing.md](../../01-Foundations/spacing.md)、[01-Foundations/layout.md](../../01-Foundations/layout.md)
- Expressive 组件状态：[02-Components/expressive-components.md](../../02-Components/expressive-components.md)、[split-button.md](../../02-Components/split-button.md)、[fab-menu.md](../../02-Components/fab-menu.md)、[loading-indicator.md](../../02-Components/loading-indicator.md)、[button-group.md](../../02-Components/button-group.md)、[scroll-fields.md](../../02-Components/scroll-fields.md)、[carousel.md](../../02-Components/carousel.md)、[bottom-sheet.md](../../02-Components/bottom-sheet.md)、[side-sheet.md](../../02-Components/side-sheet.md)、[snackbar.md](../../02-Components/snackbar.md)
- 规则与验收：[07-Development-Rules/android-ui-rules.md](../../07-Development-Rules/android-ui-rules.md)、[07-Development-Rules/ui-review-checklist.md](../../07-Development-Rules/ui-review-checklist.md)、[01-Foundations/accessibility.md](../../01-Foundations/accessibility.md)
- 版本口径：[00-Metadata/version-tracking.md](../../00-Metadata/version-tracking.md)（2026-12-14 复核）

知识库本身是个人整理笔记，不是 Google 官方资料包。官方入口：[m3.material.io](https://m3.material.io/) · [Compose Material3 release notes](https://developer.android.google.cn/jetpack/androidx/releases/compose-material3?hl=en)。

### 外部方案调研（仅记录，未采用）

按项目约束在开工前做了同类开源方案检索；检索日期 2026-12-14，数据来自 GitHub 仓库元数据与说明。**本页没有下载、复制、引入或改写任何这些项目的代码、样式、字体或资产**，全部自研；仅把「零依赖 + 官方规范」作为依据。

| 项目 | 许可证 | 维护活跃度（检索时） | 功能匹配 / 未采用原因 |
|---|---|---|---|
| [matraic/m3e](https://github.com/matraic/m3e) | MIT | 约 366 stars，最近 push 2026-12-14 | Expressive Web Components（Lit / TypeScript），匹配度高；需引入 npm 组件依赖，与零依赖手写约束冲突；不是官方规范。 |
| [ShinChven/m3-expressive](https://github.com/ShinChven/m3-expressive) | 未声明 | 2 stars，最近 push 2026-11-15 | React / Vue / CSS 的 Expressive 组件、弹簧与 shape morph；许可证缺失，不可采用或借鉴。 |
| [kyra-labs/m3exp-web](https://github.com/kyra-labs/m3exp-web) | Apache-2.0 | 约 9 stars，最近 push 2026-10-22 | 与 Compose 对齐的 token / CSS / 自定义元素；对齐目标为 1.5.0-beta01，有版本漂移风险，且体系较重。 |
| [mobalti/web-expressive](https://github.com/mobalti/web-expressive) | MIT | 0 stars，最近 push 2026-12-06 | HTML / CSS 优先的工具箱；采用度低。 |
| [material-components/material-web](https://github.com/material-components/material-web) | Apache-2.0 | 约 11.5k stars，最近 push 2026-12-12 | 官方 Material Web Components，但知识库记录 Expressive 新增件的 Web 支持不足；需要依赖与组件覆盖评估。 |
| [henkpb/micl](https://github.com/henkpb/micl) | MIT | 约 34 stars，最近 push 2026-09-27 | 用 CSS `d` 做形状 morph 的思路参考；不是完整 Expressive 组件方案。 |

这 6 个项目均未被本页使用；项目名称与数据仅作为调研记录保留。最终采用方式：**完全自研，仅依据 Android MD3 Knowledge Base 与官方 Material 规范**。

## 11. 许可与免责

- 页面代码与自绘 SVG 随本知识库示例目录提供，供学习与对照；不包含任何第三方素材。
- 全部活动、演出者、场地、时间、票价、凭证与二维码为虚构演示数据；页面不是 Google 官方示例，也不代表真实售票、入场或艺人信息。
- 生成式试听是本地算法节拍，不代表任何真实音乐作品；访问页面不需要网络。
