# 示例应用

这些示例展示如何把设计决策落实到具体任务中。官方示例另见 [Compose Samples 索引](../04-Official-Samples/README.md)。

| 想研究的问题 | 示例 | 运行方式 |
|---|---|---|
| 卡片背景模糊、渐变、颗粒与系统版本回退 | [Mist · 雾镜](Mist/README.md) | Android · Compose UI Alpha，[下载 APK 与独立源码](https://github.com/lwhhz/Android-MD3-Knowledge/releases/tag/sample-mist-v1.0.0)，建议 Android 13+ |
| 行程列表、表单、返回、状态恢复与窗口适配 | [Voyage · 行迹](Voyage/README.md) | Android · Compose，应用内「规范」页含 37 项组件目录 |
| 设备照片与视频、访问授权、全屏查看和裁剪 | [PrismGallery · Prism 相册](PrismGallery/README.md) | Android · Compose，验证媒体功能需要相应的测试素材与授权 |
| 内容排版、主题与多页导航 | [ExpressiveJournal](ExpressiveJournal/README.md) | 静态网页，HTML / CSS / 原生 JS |
| 演出排期、阵容筛选、票数与凭证流程 | [Offbeat · 离拍](Offbeat/README.md) | 静态单页，HTML / CSS / 原生 JS |

## 如何对照

1. 打开示例的 README，查看运行步骤、截图和已记录的限制。Android 依赖以各自工程配置为准，当前可选版本见[版本快照](../00-Metadata/version-tracking.md#current)。
2. 找到要观察的状态或操作，对照[组件索引](../02-Components/README.md)和[实现差异](../03-Android-Compose/implementation-deltas.md)。目录收录不代表每项都有可操作演示。
3. 网页可以参考色彩、层级和动效。Android 的返回行为、窗口边衬、原生语义和 API 可用性需在 Android 环境另验。示例里的产品决策不能直接当作官方要求。
