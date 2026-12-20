# m3.material.io 页面覆盖映射

> 基于自动抓取整理，保留历史正文测量值。数据来源：`https://m3.material.io/sitemap.xml`（**2026-11-16 首抓 375 页；2026-11-22 复核重抓 385 页**），页面正文经 headless Chrome 渲染后提取（innerText，窗口 1440×900）。
> 表中「正文字符」为各页 innerText 长度；2026-11-22 新增页用重抓值，老页面保留 11-16 值。内容差异清单见 `site-changes-2026-11-22.md`。
> 2026-12-14 与 12-01 基线比对 [sitemap](https://m3.material.io/sitemap.xml)：仍为 385 条，动效页地址由 `applying-easing-and-duration` 改为 `applying-easing-duration`，旧址返回 HTTP 301。下表更新了该地址，正文字符数仍沿用历史抓取值。

> 2026-12-20 复核 [sitemap](https://m3.material.io/sitemap.xml) 的 URL 集合。与 12 月 14 日记录相比新增 [2026 Wrapped](https://m3.material.io/2026-wrapped)。本轮未比较页面正文、设计数值或组件可用性。

- 收录 **386 个 URL**。表中路径相对于 `https://m3.material.io/`。
- **376 条**有知识库落点，**10 条**尚无落点。存在索引记录不代表正文已完整核验。
- 历史抓取中有 **8 条**返回 404 或空壳，其中两条也有博客索引记录。新地址尚无正文测量值。

## 分区统计

| 分区 | 页面数 | 正文总字符 | 落点目录 |
|---|---|---|---|
| 首页 | 1 | 3,828 | README.md |
| 2026-wrapped | 1 | 未测 | 待核验 |
| styles | 38 | 217,017 | 多个 |
| foundations | 72 | 339,127 | 多个（含 2026-11 新增 desktop 4 页） |
| components | 150 | 696,161 | 多个（含 2026-11 新增 scroll-fields 4 页） |
| develop | 5 | 12,505 | 03-Android-Compose |
| blog | 113 | 883,677 | 00-Metadata |
| building-with-m3-expressive | 1 | 800 | — |
| m3-expressive-motion-theming | 1 | 800 | — |
| material-is-compose-first | 1 | 800 | — |
| whats-new-at-io26 | 1 | 800 | — |
| compose-material-3-is-stable | 1 | 800 ⚠️ 空壳 | 实际内容在 `/blog/compose-material-3-is-stable` |
| enhance-your-component-designs-with-parametric-prototyping | 1 | 800 ⚠️ 空壳 | 实际内容在 `/blog/enhance-your-component-designs-with-parametric-prototyping` |

## 首页（1 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `/` | 3,828 | `README.md` |

## 2026-wrapped（1 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `2026-wrapped` | 未测 | — |

## styles（38 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `styles` | 1,820 | — |
| `styles/color/advanced/adjust-existing-colors` | 8,459 | `01-Foundations/color-system.md` |
| `styles/color/advanced/apply-colors` | 7,022 | `01-Foundations/color-system.md` |
| `styles/color/advanced/define-new-colors` | 5,784 | `01-Foundations/color-system.md` |
| `styles/color/advanced/overview` | 2,661 | `01-Foundations/color-system.md` |
| `styles/color/choosing-a-scheme` | 3,876 | `01-Foundations/color-system.md` |
| `styles/color/dynamic/choosing-a-source` | 2,837 | `01-Foundations/color-system.md` |
| `styles/color/dynamic/content-based-source` | 2,595 | `01-Foundations/color-system.md` |
| `styles/color/dynamic/user-generated-source` | 6,180 | `01-Foundations/color-system.md` |
| `styles/color/resources` | 1,807 | `01-Foundations/color-system.md` |
| `styles/color/roles` | 15,980 | `01-Foundations/color-system.md` |
| `styles/color/static/baseline` | 4,458 | `01-Foundations/color-system.md` |
| `styles/color/static/custom-brand` | 5,590 | `01-Foundations/color-system.md` |
| `styles/color/system/how-the-system-works` | 13,145 | `01-Foundations/color-system.md` |
| `styles/color/system/overview` | 4,388 | `01-Foundations/color-system.md` |
| `styles/elevation/applying-elevation` | 5,431 | `01-Foundations/elevation.md` |
| `styles/elevation/overview` | 3,905 | `01-Foundations/elevation.md` |
| `styles/elevation/tokens` | 2,476 | `01-Foundations/elevation.md` |
| `styles/icons/applying-icons` | 9,688 | `01-Foundations/icons.md` |
| `styles/icons/designing-icons` | 6,697 | `01-Foundations/icons.md` |
| `styles/icons/overview` | 2,496 | `01-Foundations/icons.md` |
| `styles/motion/easing-and-duration/applying-easing-duration` | 5,644 | `01-Foundations/motion.md` |
| `styles/motion/easing-and-duration/tokens-specs` | 5,401 | `01-Foundations/motion.md` |
| `styles/motion/overview/how-it-works` | 7,651 | `01-Foundations/motion.md` |
| `styles/motion/overview/specs` | 3,541 | `01-Foundations/motion.md` |
| `styles/motion/transitions/applying-transitions` | 9,174 | `01-Foundations/motion.md` |
| `styles/motion/transitions/transition-patterns` | 9,451 | `01-Foundations/motion.md` |
| `styles/shape/corner-radius-scale` | 6,018 | `01-Foundations/shape-system.md` |
| `styles/shape/overview-principles` | 5,702 | `01-Foundations/shape-system.md` |
| `styles/shape/shape-morph` | 1,930 | `01-Foundations/shape-system.md` |
| `styles/spacing/applying-spacing` | 3,831 | `01-Foundations/spacing.md` |
| `styles/spacing/overview` | 5,061 | `01-Foundations/spacing.md` |
| `styles/spacing/tokens` | 2,753 | `01-Foundations/spacing.md` |
| `styles/typography/applying-type` | 9,335 | `01-Foundations/typography.md` |
| `styles/typography/editorial-treatments` | 6,625 | `01-Foundations/typography.md` |
| `styles/typography/fonts` | 4,167 | `01-Foundations/typography.md` |
| `styles/typography/overview` | 4,301 | `01-Foundations/typography.md` |
| `styles/typography/type-scale-tokens` | 9,137 | `01-Foundations/typography.md` |

## foundations（72 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `foundations` | 1,685 | — |
| `foundations/building-for-all/co-design` | 2,405 | `01-Foundations/accessibility.md` |
| `foundations/building-for-all/user-needs` | 1,920 | `01-Foundations/accessibility.md` |
| `foundations/content-design/alt-text` | 10,752 | `01-Foundations/content-design.md` |
| `foundations/content-design/global-writing/overview` | 1,361 | `01-Foundations/content-design.md` |
| `foundations/content-design/global-writing/word-choice` | 4,742 | `01-Foundations/content-design.md` |
| `foundations/content-design/notifications` | 6,915 | `01-Foundations/content-design.md` |
| `foundations/content-design/overview` | 1,267 | `01-Foundations/content-design.md` |
| `foundations/content-design/style-guide/grammar-and-punctuation` | 7,510 | `01-Foundations/content-design.md` |
| `foundations/content-design/style-guide/ux-writing-best-practices` | 2,759 | `01-Foundations/content-design.md` |
| `foundations/content-design/style-guide/word-choice` | 2,749 | `01-Foundations/content-design.md` |
| `foundations/customization` | 6,092 | `01-Foundations/design-principles.md` |
| `foundations/design-tokens/how-to-use-tokens` | 3,617 | `01-Foundations/design-tokens.md` |
| `foundations/design-tokens/overview` | 10,009 | `01-Foundations/design-tokens.md` |
| `foundations/designing/color-contrast` | 4,261 | `01-Foundations/layout.md` |
| `foundations/designing/elements` | 4,893 | `01-Foundations/layout.md` |
| `foundations/designing/flow` | 5,149 | `01-Foundations/layout.md` |
| `foundations/designing/overview` | 2,186 | `01-Foundations/layout.md` |
| `foundations/designing/structure` | 8,275 | `01-Foundations/layout.md` |
| `foundations/glossary` | 14,069 | `00-Metadata/glossary.md` |
| `foundations/interaction/gestures` | 3,184 | `01-Foundations/interaction-states.md` |
| `foundations/interaction/inputs` | 9,118 | `01-Foundations/interaction-states.md` |
| `foundations/interaction/selection` | 3,652 | `01-Foundations/interaction-states.md` |
| `foundations/desktop/overview` | 3,887 | `01-Foundations/desktop.md` |
| `foundations/desktop/layout` | 2,666 | `01-Foundations/desktop.md` |
| `foundations/desktop/components` | 4,036 | `01-Foundations/desktop.md` |
| `foundations/desktop/interaction` | 5,237 | `01-Foundations/desktop.md` |
| `foundations/interaction/states/applying-states` | 8,360 | `01-Foundations/interaction-states.md` |
| `foundations/interaction/states/overview` | 1,860 | `01-Foundations/interaction-states.md` |
| `foundations/interaction/states/state-layers` | 3,135 | `01-Foundations/interaction-states.md` |
| `foundations/layout/bidirectionality-rtl` | 8,856 | `01-Foundations/layout.md` |
| `foundations/layout/breakpoints/compact` | 2,168 | `01-Foundations/layout.md` |
| `foundations/layout/breakpoints/expanded` | 2,979 | `01-Foundations/layout.md` |
| `foundations/layout/breakpoints/large-extra-large` | 3,943 | `01-Foundations/layout.md` |
| `foundations/layout/breakpoints/medium` | 3,796 | `01-Foundations/layout.md` |
| `foundations/layout/breakpoints/overview` | 9,797 | `01-Foundations/layout.md` |
| `foundations/layout/canonical-examples/feed` | 2,902 | `01-Foundations/layout.md` |
| `foundations/layout/canonical-examples/list-detail` | 5,199 | `01-Foundations/layout.md` |
| `foundations/layout/canonical-examples/overview` | 3,321 | `01-Foundations/layout.md` |
| `foundations/layout/canonical-examples/supporting-pane` | 2,866 | `01-Foundations/layout.md` |
| `foundations/layout/grids-spacing/density` | 6,767 | `01-Foundations/layout.md` |
| `foundations/layout/grids-spacing/grids` | 4,685 | `01-Foundations/layout.md` |
| `foundations/layout/grids-spacing/overview` | 1,804 | `01-Foundations/layout.md` |
| `foundations/layout/grids-spacing/spacing` | 4,291 | `01-Foundations/layout.md` |
| `foundations/layout/layout-overview/adaptive-design` | 6,471 | `01-Foundations/layout.md` |
| `foundations/layout/layout-overview/overview` | 4,437 | `01-Foundations/layout.md` |
| `foundations/layout/layout-overview/parts-of-layout` | 4,411 | `01-Foundations/layout.md` |
| `foundations/layout/scaffold/bars` | 2,003 | `01-Foundations/layout.md` |
| `foundations/layout/scaffold/overview` | 1,671 | `01-Foundations/layout.md` |
| `foundations/layout/scaffold/panes` | 10,566 | `01-Foundations/layout.md` |
| `foundations/layout/scaffold/rails` | 2,239 | `01-Foundations/layout.md` |
| `foundations/overview/assistive-technology` | 2,668 | `01-Foundations/accessibility.md` |
| `foundations/overview/principles` | 3,766 | `01-Foundations/design-principles.md` |
| `foundations/usability/applying-m3-expressive` | 6,702 | `01-Foundations/design-principles.md` |
| `foundations/usability/overview` | 6,702 | `01-Foundations/design-principles.md` |
| `foundations/watches/foundations` | 4,128 | `01-Foundations/watches.md` |
| `foundations/watches/layout` | 4,527 | `01-Foundations/watches.md` |
| `foundations/watches/overview` | 2,730 | `01-Foundations/watches.md` |
| `foundations/watches/styles` | 4,596 | `01-Foundations/watches.md` |
| `foundations/writing/best-practices` | 3,753 | `01-Foundations/content-design.md` |
| `foundations/writing/text-resizing` | 5,267 | `01-Foundations/content-design.md` |
| `foundations/writing/text-truncation` | 3,139 | `01-Foundations/content-design.md` |
| `foundations/xr/components/app-bars` | 5,767 | `01-Foundations/xr.md` |
| `foundations/xr/components/dialogs` | 5,092 | `01-Foundations/xr.md` |
| `foundations/xr/components/nav-bar` | 5,268 | `01-Foundations/xr.md` |
| `foundations/xr/components/nav-rail` | 7,234 | `01-Foundations/xr.md` |
| `foundations/xr/components/overview` | 1,656 | `01-Foundations/xr.md` |
| `foundations/xr/components/toolbars` | 5,794 | `01-Foundations/xr.md` |
| `foundations/xr/design/accessibility` | 3,293 | `01-Foundations/xr.md` |
| `foundations/xr/design/interaction` | 4,739 | `01-Foundations/xr.md` |
| `foundations/xr/design/layout` | 5,538 | `01-Foundations/xr.md` |
| `foundations/xr/design/overview` | 4,057 | `01-Foundations/xr.md` |

## components（150 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `components` | 4,221 | — |
| `components/all-buttons` | 5,139 | `02-Components/buttons.md` |
| `components/app-bars/accessibility` | 3,682 | `02-Components/app-bars.md` |
| `components/app-bars/guidelines` | 10,797 | `02-Components/app-bars.md` |
| `components/app-bars/overview` | 3,449 | `02-Components/app-bars.md` |
| `components/app-bars/specs` | 7,573 | `02-Components/app-bars.md` |
| `components/badges/accessibility` | 2,426 | `02-Components/badge.md` |
| `components/badges/guidelines` | 4,099 | `02-Components/badge.md` |
| `components/badges/overview` | 1,867 | `02-Components/badge.md` |
| `components/badges/specs` | 3,537 | `02-Components/badge.md` |
| `components/bottom-sheets/accessibility` | 2,507 | `02-Components/bottom-sheet.md` |
| `components/bottom-sheets/guidelines` | 8,241 | `02-Components/bottom-sheet.md` |
| `components/bottom-sheets/overview` | 1,913 | `02-Components/bottom-sheet.md` |
| `components/bottom-sheets/specs` | 2,646 | `02-Components/bottom-sheet.md` |
| `components/button-groups/accessibility` | 2,505 | `02-Components/button-group.md` |
| `components/button-groups/guidelines` | 6,620 | `02-Components/button-group.md` |
| `components/button-groups/overview` | 2,266 | `02-Components/button-group.md` |
| `components/button-groups/specs` | 5,866 | `02-Components/button-group.md` |
| `components/buttons/accessibility` | 2,710 | `02-Components/buttons.md` |
| `components/buttons/guidelines` | 11,335 | `02-Components/buttons.md` |
| `components/buttons/overview` | 3,055 | `02-Components/buttons.md` |
| `components/buttons/specs` | 6,663 | `02-Components/buttons.md` |
| `components/cards/accessibility` | 4,979 | `02-Components/cards.md` |
| `components/cards/guidelines` | 11,812 | `02-Components/cards.md` |
| `components/cards/overview` | 1,956 | `02-Components/cards.md` |
| `components/cards/specs` | 3,826 | `02-Components/cards.md` |
| `components/carousel/accessibility` | 4,996 | `02-Components/carousel.md` |
| `components/carousel/guidelines` | 9,716 | `02-Components/carousel.md` |
| `components/carousel/overview` | 3,385 | `02-Components/carousel.md` |
| `components/carousel/specs` | 5,637 | `02-Components/carousel.md` |
| `components/checkbox/accessibility` | 3,099 | `02-Components/selection-controls.md` |
| `components/checkbox/guidelines` | 3,528 | `02-Components/selection-controls.md` |
| `components/checkbox/overview` | 1,840 | `02-Components/selection-controls.md` |
| `components/checkbox/specs` | 2,591 | `02-Components/selection-controls.md` |
| `components/chips/accessibility` | 5,913 | `02-Components/chips.md` |
| `components/chips/guidelines` | 13,773 | `02-Components/chips.md` |
| `components/chips/overview` | 2,236 | `02-Components/chips.md` |
| `components/chips/specs` | 6,226 | `02-Components/chips.md` |
| `components/date-pickers/accessibility` | 6,391 | `02-Components/date-time-picker.md` |
| `components/date-pickers/guidelines` | 7,837 | `02-Components/date-time-picker.md` |
| `components/date-pickers/overview` | 2,357 | `02-Components/date-time-picker.md` |
| `components/date-pickers/specs` | 5,729 | `02-Components/date-time-picker.md` |
| `components/dialogs/accessibility` | 4,251 | `02-Components/dialogs.md` |
| `components/dialogs/guidelines` | 12,194 | `02-Components/dialogs.md` |
| `components/dialogs/overview` | 2,004 | `02-Components/dialogs.md` |
| `components/dialogs/specs` | 3,649 | `02-Components/dialogs.md` |
| `components/divider/accessibility` | 1,127 | `02-Components/divider.md` |
| `components/divider/guidelines` | 3,616 | `02-Components/divider.md` |
| `components/divider/overview` | 1,743 | `02-Components/divider.md` |
| `components/divider/specs` | 2,039 | `02-Components/divider.md` |
| `components/extended-fab/accessibility` | 3,208 | `02-Components/extended-fab.md` |
| `components/extended-fab/guidelines` | 7,030 | `02-Components/extended-fab.md` |
| `components/extended-fab/overview` | 2,903 | `02-Components/extended-fab.md` |
| `components/extended-fab/specs` | 5,770 | `02-Components/extended-fab.md` |
| `components/fab-menu/accessibility` | 3,261 | `02-Components/fab-menu.md` |
| `components/fab-menu/guidelines` | 6,024 | `02-Components/fab-menu.md` |
| `components/fab-menu/overview` | 2,361 | `02-Components/fab-menu.md` |
| `components/fab-menu/specs` | 3,947 | `02-Components/fab-menu.md` |
| `components/floating-action-button/accessibility` | 3,630 | `02-Components/fab.md` |
| `components/floating-action-button/guidelines` | 6,622 | `02-Components/fab.md` |
| `components/floating-action-button/overview` | 2,697 | `02-Components/fab.md` |
| `components/floating-action-button/specs` | 4,699 | `02-Components/fab.md` |
| `components/icon-buttons/accessibility` | 2,963 | `02-Components/icon-buttons.md` |
| `components/icon-buttons/guidelines` | 7,108 | `02-Components/icon-buttons.md` |
| `components/icon-buttons/overview` | 2,853 | `02-Components/icon-buttons.md` |
| `components/icon-buttons/specs` | 6,897 | `02-Components/icon-buttons.md` |
| `components/lists/accessibility` | 7,035 | `02-Components/lists.md` |
| `components/lists/guidelines` | 11,686 | `02-Components/lists.md` |
| `components/lists/overview` | 2,997 | `02-Components/lists.md` |
| `components/lists/specs` | 10,644 | `02-Components/lists.md` |
| `components/loading-indicator/accessibility` | 2,737 | `02-Components/loading-indicator.md` |
| `components/loading-indicator/guidelines` | 6,756 | `02-Components/loading-indicator.md` |
| `components/loading-indicator/overview` | 2,265 | `02-Components/loading-indicator.md` |
| `components/loading-indicator/specs` | 2,522 | `02-Components/loading-indicator.md` |
| `components/menus/accessibility` | 4,335 | `02-Components/menus.md` |
| `components/menus/guidelines` | 9,706 | `02-Components/menus.md` |
| `components/menus/overview` | 2,784 | `02-Components/menus.md` |
| `components/menus/specs` | 6,470 | `02-Components/menus.md` |
| `components/navigation-bar/accessibility` | 4,185 | `02-Components/navigation-bar.md` |
| `components/navigation-bar/guidelines` | 9,936 | `02-Components/navigation-bar.md` |
| `components/navigation-bar/overview` | 2,929 | `02-Components/navigation-bar.md` |
| `components/navigation-bar/specs` | 5,349 | `02-Components/navigation-bar.md` |
| `components/navigation-drawer/accessibility` | 4,728 | `02-Components/navigation-drawer.md` |
| `components/navigation-drawer/guidelines` | 10,282 | `02-Components/navigation-drawer.md` |
| `components/navigation-drawer/overview` | 2,794 | `02-Components/navigation-drawer.md` |
| `components/navigation-drawer/specs` | 3,693 | `02-Components/navigation-drawer.md` |
| `components/navigation-rail/accessibility` | 4,644 | `02-Components/navigation-rail.md` |
| `components/navigation-rail/guidelines` | 11,255 | `02-Components/navigation-rail.md` |
| `components/navigation-rail/overview` | 3,231 | `02-Components/navigation-rail.md` |
| `components/navigation-rail/specs` | 5,739 | `02-Components/navigation-rail.md` |
| `components/progress-indicators/accessibility` | 3,198 | `02-Components/progress-indicator.md` |
| `components/progress-indicators/guidelines` | 8,231 | `02-Components/progress-indicator.md` |
| `components/progress-indicators/overview` | 2,971 | `02-Components/progress-indicator.md` |
| `components/progress-indicators/specs` | 3,615 | `02-Components/progress-indicator.md` |
| `components/radio-button/accessibility` | 3,742 | `02-Components/selection-controls.md` |
| `components/radio-button/guidelines` | 3,633 | `02-Components/selection-controls.md` |
| `components/radio-button/overview` | 1,702 | `02-Components/selection-controls.md` |
| `components/radio-button/specs` | 2,540 | `02-Components/selection-controls.md` |
| `components/scroll-fields/overview` | 1,834 | `02-Components/scroll-fields.md` |
| `components/scroll-fields/specs` | 2,633 | `02-Components/scroll-fields.md` |
| `components/scroll-fields/guidelines` | 5,610 | `02-Components/scroll-fields.md` |
| `components/scroll-fields/accessibility` | 2,145 | `02-Components/scroll-fields.md` |
| `components/search/accessibility` | 2,955 | `02-Components/search-bar.md` |
| `components/search/guidelines` | 9,177 | `02-Components/search-bar.md` |
| `components/search/overview` | 2,974 | `02-Components/search-bar.md` |
| `components/search/specs` | 6,557 | `02-Components/search-bar.md` |
| `components/segmented-buttons/accessibility` | 3,703 | `02-Components/segmented-button.md` |
| `components/segmented-buttons/guidelines` | 5,311 | `02-Components/segmented-button.md` |
| `components/segmented-buttons/overview` | 2,810 | `02-Components/segmented-button.md` |
| `components/segmented-buttons/specs` | 3,245 | `02-Components/segmented-button.md` |
| `components/side-sheets/accessibility` | 2,145 | `02-Components/side-sheet.md` |
| `components/side-sheets/guidelines` | 6,092 | `02-Components/side-sheet.md` |
| `components/side-sheets/overview` | 1,927 | `02-Components/side-sheet.md` |
| `components/side-sheets/specs` | 3,396 | `02-Components/side-sheet.md` |
| `components/sliders/accessibility` | 3,483 | `02-Components/slider.md` |
| `components/sliders/guidelines` | 7,661 | `02-Components/slider.md` |
| `components/sliders/overview` | 3,275 | `02-Components/slider.md` |
| `components/sliders/specs` | 3,738 | `02-Components/slider.md` |
| `components/snackbar/accessibility` | 4,455 | `02-Components/snackbar.md` |
| `components/snackbar/guidelines` | 8,820 | `02-Components/snackbar.md` |
| `components/snackbar/overview` | 1,820 | `02-Components/snackbar.md` |
| `components/snackbar/specs` | 2,204 | `02-Components/snackbar.md` |
| `components/split-button/accessibility` | 2,822 | `02-Components/split-button.md` |
| `components/split-button/guidelines` | 3,951 | `02-Components/split-button.md` |
| `components/split-button/overview` | 2,040 | `02-Components/split-button.md` |
| `components/split-button/specs` | 4,226 | `02-Components/split-button.md` |
| `components/switch/accessibility` | 3,392 | `02-Components/selection-controls.md` |
| `components/switch/guidelines` | 4,501 | `02-Components/selection-controls.md` |
| `components/switch/overview` | 2,118 | `02-Components/selection-controls.md` |
| `components/switch/specs` | 3,420 | `02-Components/selection-controls.md` |
| `components/tabs/accessibility` | 4,694 | `02-Components/tabs.md` |
| `components/tabs/guidelines` | 7,979 | `02-Components/tabs.md` |
| `components/tabs/overview` | 1,820 | `02-Components/tabs.md` |
| `components/tabs/specs` | 3,855 | `02-Components/tabs.md` |
| `components/text-fields/accessibility` | 4,343 | `02-Components/text-fields.md` |
| `components/text-fields/guidelines` | 11,578 | `02-Components/text-fields.md` |
| `components/text-fields/overview` | 1,790 | `02-Components/text-fields.md` |
| `components/text-fields/specs` | 6,088 | `02-Components/text-fields.md` |
| `components/time-pickers/accessibility` | 3,528 | `02-Components/date-time-picker.md` |
| `components/time-pickers/guidelines` | 7,063 | `02-Components/date-time-picker.md` |
| `components/time-pickers/overview` | 1,849 | `02-Components/date-time-picker.md` |
| `components/time-pickers/specs` | 5,459 | `02-Components/date-time-picker.md` |
| `components/toolbars/accessibility` | 2,506 | `02-Components/toolbars.md` |
| `components/toolbars/guidelines` | 12,526 | `02-Components/toolbars.md` |
| `components/toolbars/overview` | 3,392 | `02-Components/toolbars.md` |
| `components/toolbars/specs` | 5,569 | `02-Components/toolbars.md` |
| `components/tooltips/accessibility` | 2,748 | `02-Components/tooltip.md` |
| `components/tooltips/guidelines` | 5,109 | `02-Components/tooltip.md` |
| `components/tooltips/overview` | 1,966 | `02-Components/tooltip.md` |
| `components/tooltips/specs` | 2,995 | `02-Components/tooltip.md` |

## develop（5 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `develop` | 2,276 | `03-Android-Compose/platforms.md` |
| `develop/android/jetpack-compose` | 3,295 | `03-Android-Compose/platforms.md` |
| `develop/android/mdc-android` | 2,617 | `03-Android-Compose/platforms.md` |
| `develop/flutter` | 2,495 | `03-Android-Compose/platforms.md` |
| `develop/web` | 1,822 | `03-Android-Compose/platforms.md` |

## blog（113 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `blog` | 16,984 | `00-Metadata/blog-index.md` |
| `blog/2023-google-fonts-redesign` | 3,509 | `00-Metadata/blog-index.md` |
| `blog/24-hour-clock-design-research` | 8,297 | `00-Metadata/blog-index.md` |
| `blog/5-steps-large-screen-apps` | 13,753 | `00-Metadata/blog-index.md` |
| `blog/accessibility-awareness-day-2022` | 3,437 | `00-Metadata/blog-index.md` |
| `blog/android-dark-theme-tutorial` | 17,004 | `00-Metadata/blog-index.md` |
| `blog/android-material-motion` | 13,850 | `00-Metadata/blog-index.md` |
| `blog/android-material-theme-color` | 15,968 | `00-Metadata/blog-index.md` |
| `blog/android-material-theme-shape` | 19,296 | `00-Metadata/blog-index.md` |
| `blog/android-material-theme-type` | 13,688 | `00-Metadata/blog-index.md` |
| `blog/android-stable-release-1-10-0` | 4,532 | `00-Metadata/blog-index.md` |
| `blog/android-stable-release-1-12-0` | 9,127 | `00-Metadata/blog-index.md` |
| `blog/android-stable-release-1-2` | 9,389 | `00-Metadata/blog-index.md` |
| `blog/android-stable-release-1-3-0` | 8,434 | `00-Metadata/blog-index.md` |
| `blog/android-stable-release-1-4` | 6,703 | `00-Metadata/blog-index.md` |
| `blog/android-stable-release-1-5` | 4,007 | `00-Metadata/blog-index.md` |
| `blog/android-stable-release-1-6-1` | 4,498 | `00-Metadata/blog-index.md` |
| `blog/android-stable-release-1-7-0` | 3,873 | `00-Metadata/blog-index.md` |
| `blog/android-stable-release-1-8-0` | 4,830 | `00-Metadata/blog-index.md` |
| `blog/android-stable-release-1-9-0` | 4,457 | `00-Metadata/blog-index.md` |
| `blog/announcing-material-you` | 8,173 | `00-Metadata/blog-index.md` |
| `blog/asset-people-1` | 6,931 | `00-Metadata/blog-index.md` |
| `blog/asset-people-2` | 5,534 | `00-Metadata/blog-index.md` |
| `blog/asset-people-3` | 8,811 | `00-Metadata/blog-index.md` |
| `blog/atkinson-hyperlegible-design` | 9,066 | `00-Metadata/blog-index.md` |
| `blog/color-fonts-are-here` | 6,963 | `00-Metadata/blog-index.md` |
| `blog/dark-theme-design-tutorial-video` | 1,464 | `00-Metadata/blog-index.md` |
| `blog/data-visualization-accessibility` | 7,223 | `00-Metadata/blog-index.md` |
| `blog/derek-brahney-interview` | 5,838 | `00-Metadata/blog-index.md` |
| `blog/design-material-theme-color` | 8,217 | `00-Metadata/blog-index.md` |
| `blog/design-material-theme-shape` | 5,845 | `00-Metadata/blog-index.md` |
| `blog/design-material-theme-type` | 8,461 | `00-Metadata/blog-index.md` |
| `blog/designer-toolbox-figma-android-studio-relay` | 7,843 | `00-Metadata/blog-index.md` |
| `blog/designing-text-visual-acuity-research` | 21,045 | `00-Metadata/blog-index.md` |
| `blog/designtocode` | 3,887 | `00-Metadata/blog-index.md` |
| `blog/device-metrics` | 6,739 | `00-Metadata/blog-index.md` |
| `blog/digital-wellbeing-design-systems` | 8,054 | `00-Metadata/blog-index.md` |
| `blog/digital-wellbeing-face-retouching` | 7,291 | `00-Metadata/blog-index.md` |
| `blog/digital-wellbeing-ux-principles` | 6,483 | `00-Metadata/blog-index.md` |
| `blog/dynamic-color-harmony` | 9,343 | `00-Metadata/blog-index.md` |
| `blog/finding-ethical-design` | 5,274 | `00-Metadata/blog-index.md` |
| `blog/fonts-are-software-video` | 2,167 | `00-Metadata/blog-index.md` |
| `blog/get-google-fonts-update` | 5,281 | `00-Metadata/blog-index.md` |
| `blog/get-started` | 800 ⚠️ 404/空 | `00-Metadata/blog-index.md` |
| `blog/google-design-tutorial-video` | 1,234 | `00-Metadata/blog-index.md` |
| `blog/google-fonts-dark-theme` | 7,686 | `00-Metadata/blog-index.md` |
| `blog/google-fonts-knowledge` | 3,318 | `00-Metadata/blog-index.md` |
| `blog/google-fonts-material-icons` | 3,617 | `00-Metadata/blog-index.md` |
| `blog/google-fonts-pairing-figma` | 4,507 | `00-Metadata/blog-index.md` |
| `blog/google-io-2024` | 3,790 | `00-Metadata/blog-index.md` |
| `blog/google-material-custom-theme` | 10,139 | `00-Metadata/blog-index.md` |
| `blog/how-to-gemini-app-compose-material-design-3` | 13,664 | `00-Metadata/blog-index.md` |
| `blog/how-to-make-text-more-accessible` | 7,101 | `00-Metadata/blog-index.md` |
| `blog/inclusive-imagery-at-google` | 7,229 | `00-Metadata/blog-index.md` |
| `blog/interview-oddfellows-m3-art-style` | 6,822 | `00-Metadata/blog-index.md` |
| `blog/introducing-symbols` | 6,927 | `00-Metadata/blog-index.md` |
| `blog/jamie-chung-photography-interview` | 5,761 | `00-Metadata/blog-index.md` |
| `blog/jetpack-compose-beta` | 10,536 | `00-Metadata/blog-index.md` |
| `blog/jetpack-compose-catalog` | 4,167 | `00-Metadata/blog-index.md` |
| `blog/localization-principles-techniques` | 11,637 | `00-Metadata/blog-index.md` |
| `blog/m3-a11y` | 3,326 | `00-Metadata/blog-index.md` |
| `blog/material-3-carousel-research-design` | 11,645 | `00-Metadata/blog-index.md` |
| `blog/material-3-compose-1-1` | 12,924 | `00-Metadata/blog-index.md` |
| `blog/material-3-compose-1-2` | 3,992 | `00-Metadata/blog-index.md` |
| `blog/material-3-compose-1-3` | 12,126 | `00-Metadata/blog-index.md` |
| `blog/material-3-compose-stable` | 9,818 | `00-Metadata/blog-index.md` |
| `blog/material-3-figma-design-kit` | 3,471 | `00-Metadata/blog-index.md` |
| `blog/material-3-slot-components-figma` | 4,827 | `00-Metadata/blog-index.md` |
| `blog/material-ads-2022` | 4,442 | `00-Metadata/blog-index.md` |
| `blog/material-density-web` | 6,231 | `00-Metadata/blog-index.md` |
| `blog/material-design-2022-roundup` | 10,032 | `00-Metadata/blog-index.md` |
| `blog/material-design-awards-2021` | 5,075 | `00-Metadata/blog-index.md` |
| `blog/material-design-blog-welcome` | 2,946 | `00-Metadata/blog-index.md` |
| `blog/material-design-for-large-screens` | 7,032 | `00-Metadata/blog-index.md` |
| `blog/material-design-wordpress-plugin` | 3,821 | `00-Metadata/blog-index.md` |
| `blog/material-design-wordpress-plugin-030` | 2,904 | `00-Metadata/blog-index.md` |
| `blog/material-design-xr-dev-preview` | 7,734 | `00-Metadata/blog-index.md` |
| `blog/material-design-youtube-channel` | 1,882 | `00-Metadata/blog-index.md` |
| `blog/material-google-io21` | 5,280 | `00-Metadata/blog-index.md` |
| `blog/material-google-io22` | 4,921 | `00-Metadata/blog-index.md` |
| `blog/material-google-io23` | 5,403 | `00-Metadata/blog-index.md` |
| `blog/material-icons-sehee-lee-interview` | 10,082 | `00-Metadata/blog-index.md` |
| `blog/material-io-redesign` | 9,653 | `00-Metadata/blog-index.md` |
| `blog/material-partner-studies` | 10,156 | `00-Metadata/blog-index.md` |
| `blog/material-theme-builder` | 6,118 | `00-Metadata/blog-index.md` |
| `blog/material-theme-builder-2-color-match` | 5,417 | `00-Metadata/blog-index.md` |
| `blog/material-you-large-screens` | 4,907 | `00-Metadata/blog-index.md` |
| `blog/mda-2020-winners` | 6,330 | `00-Metadata/blog-index.md` |
| `blog/mda-2021-winners` | 7,008 | `00-Metadata/blog-index.md` |
| `blog/migrate-android-material-components` | 28,680 | `00-Metadata/blog-index.md` |
| `blog/migrating-material-3` | 11,708 | `00-Metadata/blog-index.md` |
| `blog/motion-research-container-transform` | 4,957 | `00-Metadata/blog-index.md` |
| `blog/noto-announcement` | 4,841 | `00-Metadata/blog-index.md` |
| `blog/readability-consortium` | 3,880 | `00-Metadata/blog-index.md` |
| `blog/readability-research` | 14,022 | `00-Metadata/blog-index.md` |
| `blog/readex-pro-legibility-arabic-type-design` | 15,923 | `00-Metadata/blog-index.md` |
| `blog/reduce-reflow-with-web-fonts` | 5,768 | `00-Metadata/blog-index.md` |
| `blog/relay-in-alpha` | 2,914 | `00-Metadata/blog-index.md` |
| `blog/relay-ravn-case-study` | 6,587 | `00-Metadata/blog-index.md` |
| `blog/research-state-of-design-systems-2020` | 13,741 | `00-Metadata/blog-index.md` |
| `blog/roboto-flex` | 15,006 | `00-Metadata/blog-index.md` |
| `blog/roboto-serif` | 8,568 | `00-Metadata/blog-index.md` |
| `blog/science-of-color-design` | 13,086 | `00-Metadata/blog-index.md` |
| `blog/search.html` | 800 ⚠️ 404/空 | `00-Metadata/blog-index.md` |
| `blog/shantell-martin-variable-font` | 17,470 | `00-Metadata/blog-index.md` |
| `blog/sil-typefaces` | 12,191 | `00-Metadata/blog-index.md` |
| `blog/start-building-with-material-you` | 6,917 | `00-Metadata/blog-index.md` |
| `blog/ten-steps-ios-android-design` | 10,540 | `00-Metadata/blog-index.md` |
| `blog/testing-material-3` | 9,824 | `00-Metadata/blog-index.md` |
| `blog/tone-based-surface-color-m3` | 3,420 | `00-Metadata/blog-index.md` |
| `blog/whats-new-design-kit` | 5,054 | `00-Metadata/blog-index.md` |
| `blog/why-we-recommend-material-design-components-android` | 5,835 | `00-Metadata/blog-index.md` |
| `blog/year-in-the-life-material-design-advocate` | 11,461 | `00-Metadata/blog-index.md` |

## building-with-m3-expressive（1 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `building-with-m3-expressive` | 800 ⚠️ 404/空 | — |

## m3-expressive-motion-theming（1 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `m3-expressive-motion-theming` | 800 ⚠️ 404/空 | — |

## material-is-compose-first（1 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `material-is-compose-first` | 800 ⚠️ 404/空 | — |

## whats-new-at-io26（1 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `whats-new-at-io26` | 800 ⚠️ 404/空 | — |

## 2026-11-22 新增的空壳 slug（2 页）

| 页面 | 正文字符 | 收录位置 |
|---|---:|---|
| `compose-material-3-is-stable` | 800 ⚠️ 空壳 | — |
| `enhance-your-component-designs-with-parametric-prototyping` | 800 ⚠️ 空壳 | — |

> 这两条是 sitemap 漏写 `/blog` 前缀的空壳；实体页在 `/blog/compose-material-3-is-stable` 与 `/blog/enhance-your-component-designs-with-parametric-prototyping`。

## 抓取时已失效的页面

以下 URL 在历史抓取时返回空壳或错误页。引用前需重新确认。

| 页面 |
|---|
| `blog/get-started` |
| `blog/search.html` |
| `building-with-m3-expressive` |
| `m3-expressive-motion-theming` |
| `material-is-compose-first` |
| `whats-new-at-io26` |
| `compose-material-3-is-stable` |
| `enhance-your-component-designs-with-parametric-prototyping` |
