# m3.material.io 全站 innerText 基线（2026-12-01）

> 自动抓取产物，不是文档。用途：为下一轮站点复核提供**可做文本级 diff 的基线**。
> 站点内容版权归 Google；本目录仅作个人知识库的核验证据，不构成转载。

## 抓取口径

| 项 | 值 |
|---|---|
| 抓取时间 | 2026-12-01 13:1x（本地时间，UTC+8） |
| 来源 | `https://m3.material.io/sitemap.xml`，**385 页**（与 2026-11-22 相同，无新增/删除） |
| 通道 | headless Chrome + 原生 CDP：`Target.createTarget` → `attachToTarget(flatten)` → `Page.navigate` → 轮询 `Runtime.evaluate('document.body.innerText')` → `closeTarget` |
| 渲染参数 | `--headless=new --window-size=1440,900`、并发 6 路、每页最少等待 6s 至正文长度稳定 |
| 本机特殊处理 | Chrome DNS 被挡，需 `--host-resolver-rules="MAP m3.material.io <IP>"`；详见 `../version-tracking.md` 的「2026-12-01 复核」节 |
| 成功 | **385/385**（失败 0） |
| 正文总字符 | **2,173,618**（innerText，未剥离导航噪音） |

## 目录结构

| 路径 | 内容 |
|---|---|
| `text/*.txt` | 385 页 innerText 全文。文件名 = URL 路径把 `/` 换成 `_`（根路径为 `index.txt`） |
| `summary.json` | 每页 `url` / `ok` / `innerTextLen`（**比对用这个字段**）/ `chars`（去空行后）/ `ms` |

## 下一轮怎么做增量复核

1. 重抓一轮，先比 `summary.json` 的 `innerTextLen`：与`../site-map.md` 或本目录对应值差异 ≥2% 的页面挑出来。
2. 对挑出的页面做 5-gram Jaccard 文本相似度（阈值经验值 0.98），定位真正改写的段落。
3. 只对第 2 步确认的页面做人工阅读与知识库回写。

## 已知限制

- **只存文本，不存 HTML/图片**。测量图、颜色卡等视觉内容无法据此复核。
- 导航噪音未剥离：每页前 20–30 行是 `Skip to main content` / `On this page` / 顶栏，做 diff 前建议先切掉。
- 页面是流式渲染，个别页（如 time-pickers/specs、tooltips/specs）字数会在 ±3% 内抖动，**单次采样不足以定案，需重复采样**。
- 2026-11-16 与 2026-11-22 两轮的抓取原文存在 `%TEMP%`，已被系统清理；**本目录是当前唯一的全站文本基线**。
