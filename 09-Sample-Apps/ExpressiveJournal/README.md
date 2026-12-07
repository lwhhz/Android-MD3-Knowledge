# Expressive Journal

> 位置：`09-Sample-Apps/ExpressiveJournal/`
> 定位：本知识库的**网页示例**——用 Material 3 Expressive 的规格做一个纯静态多页博客。
> 建立时间：2026-11-23

| 首页 | 归档页 | 文章页 |
|---|---|---|
| ![首页](docs/shot-01-index.png) | ![归档](docs/shot-02-archive.png) | ![文章](docs/shot-03-article.png) |

| 深色主题 |
|---|
| ![深色](docs/shot-04-dark.png) |

## 1. 这个示例要证明什么

| 目标 | 怎么落地 |
|---|---|
| 规范能落到网页 | 色彩用角色名组织、字阶按 baseline 15 档映射、圆角严格取官方十档 |
| 零构建、打开即看 | 直接双击 `index.html`，不需要 node、不需要 npm install |
| 优先用 Expressive | 大圆角、高饱和动态配色、形状 morph 首屏、弹簧式过渡 |
| 有二级页面 | 首页 → 归档页（标签筛选 + 即时搜索）→ 6 篇专题 → 关于页 |

## 2. 目录结构

```
ExpressiveJournal/
├── index.html            首页：首屏形状舞台、数据条、头图文章、文章网格
├── articles.html         归档页：标签筛选、关键词即时搜索、空态
├── about.html            关于页：定位、技术实现、来源分级、配图授权
├── article/
│   ├── expressive.html   Expressive 全景
│   ├── color.html        26 个色彩角色
│   ├── typography.html   30 档字阶
│   ├── shape.html        十档圆角
│   ├── motion.html       弹簧动效
│   └── components.html   37 个组件
└── assets/
    ├── css/tokens.css    设计令牌（色彩 / 字阶 / 形状 / 间距 / 动效）
    ├── css/site.css      基础与组件
    ├── css/pages.css     二级页面与正文排版
    └── js/site.js        主题、菜单、滚动进入、进度、目录、复制、筛选
```

## 3. 设计决策（每条能追到知识库）

| 决策 | 依据 |
|---|---|
| 十档圆角 4/8/12/16/20/28/32/48/Full | `01-Foundations/shape-system.md`（官方正文原文） |
| 字阶 display → label 五组，Emphasized 只加字重 | `01-Foundations/typography.md` + `05-Design-Tokens/typography.json` |
| 角色名稳定、取值可按主题替换 | `01-Foundations/color-system.md`（动态取色改的是取值） |
| 弹簧参数近似而不是缓动时长 | `01-Foundations/motion.md`（官方已转入 motion physics） |
| 中文正文行高放宽到 1.72 | 官网口径：CJK 行高约需 +7% |

## 4. 明确没做的事

- 没有引入任何第三方库（无 UI 框架、无动画库、无图标包）。
- 没有做服务端渲染、没有做 PWA、没有离线缓存。
- 没有把 Expressive 的动效做成「逐帧弹簧」：CSS 只能近似，`motion.html` 里写明了这一点。
- 没有复刻官方色板：本站是按角色名组织的网页实现，不是 Material Theme Builder 导出值。

## 5. 图片

所有照片来自 Unsplash（Unsplash License，免费授权、可商用）。照片 ID 与用途见 `about.html#credits`。
网络无法访问图片 CDN 时，照片位会回退到 `assets/img/art-*.svg`——八张由站内生成、按主题配色的图形。回退有两条路径：容器上预置同款 SVG 背景（不依赖 JS），以及 `site.js` 在 `error` 时替换 `src`。所以无论照片是否加载成功，卡片都不会出现破图占位符。

## 6. 本地查看

```
# 任选一种
start index.html                 # Windows 直接打开
python -m http.server 8080       # 或起一个本地静态服务，再访问 http://localhost:8080
```

## 7. 主题偏好

切换主题会写入 `localStorage`（键名 `ej-theme`），跳转到任何页面都保持；优先级是 **`?theme=dark|light` 参数 > 上次保存的偏好 > 跟随系统**。`<head>` 里的内联脚本在样式表之前应用主题，避免先亮后暗的闪烁。

> 用 `file://` 直接打开时，个别浏览器会把每个文件的 localStorage 视为独立存储，跨页记忆可能失效；改用 `python -m http.server` 之类的本地服务最稳。

## 8. 已知限制

- 字体来自 Google Fonts CDN；离线时退回系统字体（PingFang SC / 微软雅黑），排版仍可用但观感不同。
- 归档搜索是纯前端字符串匹配，规模只适合当前 6 篇。
- 没有做 i18n，界面与内容均为中文。
