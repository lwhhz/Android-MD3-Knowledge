# Android MD3 Knowledge Base

面向 Android 原生应用开发的 Material Design 3 知识库，重点为 Google 官方设计规范与 Jetpack Compose 实现。本仓库是个人整理，不是 Google 官方发布的资料包。

## 这个库解决什么问题

让 AI（或人）在写 Android UI 时**不靠记忆编造**规范：尺寸从哪来、颜色用哪个角色、API 是不是还实验性、版本号是多少——每条都要能追到官方来源。

## 快速开始

1. 阅读 `AI-INSTRUCTIONS.md`，将其设为云端 AI 项目指令。
2. 从 `00-Metadata/sources.yaml` 进入官方资料。
3. 按下表查对应层，不要跳层。
4. 通过 `接入教程.md` 上传 GitHub 并接入 ChatGPT / Claude / Gemini。
5. 更新时记录检查日期、官方来源、版本状态和变化。
6. 推送前先 `git fetch && git rebase origin/main`——远端有 GitHub Action 会自动提交 `04-Official-Samples/` 索引，直接 push 会被拒。

## 内容状态

| 目录 | 状态 | 说明 |
|---|---|---|
| `00-Metadata/` | ✅ 可用 | 来源索引、版本快照、术语表、**站点覆盖映射（385 页；2026-12-01 复核无增减）**、站点变更清单、博客索引、**全站文本基线** |
| `01-Foundations/` | ✅ 可用 | **16 篇**基础系统：色彩 / 字体 / 形状 / 层级 / 动效 / 间距 / 图标 / 布局 / 交互状态 / 内容设计 / 无障碍 / 令牌 / 原则 / 手表 / XR / **桌面（2026-11 新增）** |
| `02-Components/` | ✅ 可用 | **35 篇**；官方 37 个组件全覆盖（含 Expressive 新增：Split Button / FAB Menu / Loading Indicator / Button Group / **Scroll Fields**） |
| `03-Android-Compose/` | ✅ 可用 | **11 篇**实现指南 + 平台对照，代码为主（新增 **Compose 1.13 迁移**、**A2UI**） |
| `04-Official-Samples/` | ✅ 索引 | 官方示例的 pinned commit + 结构索引（不镜像源码，上游约 106MB） |
| `05-Design-Tokens/` | ✅ 可用 | 字阶、形状有值；颜色只存角色 |

| `06-Figma-Resources/` | ✅ 可用 | 官方 specs 测量图 19 张（android-compose 归档已于 2026-11-22 移出仓库） |
| `07-Development-Rules/` | ✅ 可用 | 决策规则、编码规则、评审清单 |
| `08-Original-Sources/` | ✅ 可用 | 官方链接汇总 |

## 阅读路径

| 你要做的事 | 先看 |
|---|---|
| 做一个新界面 | `07/android-ui-rules.md` → `01/design-principles.md` |
| 写 Compose 代码 | `07/compose-coding-rules.md` → `03/components-api.md` |
| 评审一个界面 | `07/ui-review-checklist.md` |
| 定主题配色 | `01/color-system.md` → `03/color-scheme.md` |
| 处理键盘 / 系统栏 | `03/window-insets.md` |
| 适配平板 / 折叠屏 | `03/adaptive-layout.md` → `01/layout.md` |
| 定间距 / 字号 | `01/spacing.md` → `01/typography.md` |
| 写文案 / 通知文本 | `01/content-design.md` |
| 处理 hover / 按下 / 禁用 | `01/interaction-states.md` |
| 表盘 / XR 形态 | `01/watches.md` / `01/xr.md` |
| 查版本号 / API 状态 | `00/version-tracking.md` → `00/sources.yaml` |
| 想看官方示例索引 | `04-Official-Samples/README.md`（示例归档已移出仓库） |
| 核对设计值与 Compose 实现值 | `03-Android-Compose/implementation-deltas.md` |

## 资料原则

- 设计规范以 Material Design 官方网站为准。
- Android API、依赖版本和弃用状态以 Android Developers / AndroidX Release Notes 为准。
- 官方示例项目是实现参考，不自动等同于最新规范。
- 次级来源（周报、博客转述）只用于定位变更，不作为结论依据。
- 本仓库不镜像 Google 官网全部内容；网页规范需定期复核。

## 重要前提

Material Design 官网是 Angular 应用，正文需 JS 渲染——直接 `curl` 只能拿到标题。本库 2026-11-16 用 headless Chrome + CDP 把 sitemap 里**全部 375 个页面**渲染后取正文（约 219 万字符），逐页对照写入，覆盖映射见 `00-Metadata/site-map.md`。

2026-11-22 复核：sitemap 增至 **385 页**（新增 Scroll fields 4 页、Desktop 4 页、2 篇博客），已重爬全站并与 11-16 抓取做逐页文本比对，变更清单见 `00-Metadata/site-changes-2026-11-22.md`。

2026-12-01 再复核：sitemap 仍为 **385 页**（无新增/删除），全站 innerText 基线（385 页、约 217 万字符）存档于 `00-Metadata/site-baseline-2026-12-01/`，供下一轮做文本级 diff。

本库中所有数值型结论都标注了核验日期与核验方式；**未能在官方页面目视确认的，都写明了「⚠️ 推断」或「待人工确认」**——请保持这个习惯，不要把次级来源的转述改写成「Material 规定」。

尚未核实的部分集中在 `00-Metadata/version-tracking.md` 的「待核验清单」。**Expressive 组件按用户约定跟进官方 Maven 最新版本**（执行口径见 version-tracking.md 的 2026-11-16 追加节）。2026-12-02 官方又发一版：Compose 核心 **1.13.1**（补丁）、material3 **1.6.0-alpha02**；稳定线 BOM 为 **2026.12.00**（material3 1.5.0 + Compose 1.13.1），预发布线 `compose-bom-alpha:2026.12.00` → material3 1.6.0-alpha02。

> **本机环境提示（2026-12-07）**：`github.com` 的 DNS 在本机会解析到不可达 IP，`git push` 需临时用 `-c http.curloptResolve="github.com:443:<IP>"` 指定 IP；`gradlew` 在含中文的路径下会失败，需改用 `java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain`。两条的细节与实测值见 `00-Metadata/version-tracking.md` 的「其它本机环境坑」。
