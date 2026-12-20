package com.androidmd3.voyage.ui.spec

import com.androidmd3.voyage.ui.spec.SpecApiStatus.Experimental
import com.androidmd3.voyage.ui.spec.SpecApiStatus.ExperimentalExpressive
import com.androidmd3.voyage.ui.spec.SpecApiStatus.NotApplicable
import com.androidmd3.voyage.ui.spec.SpecApiStatus.Stable as ApiStable
import com.androidmd3.voyage.ui.spec.SpecCategory.Actions
import com.androidmd3.voyage.ui.spec.SpecCategory.Communication
import com.androidmd3.voyage.ui.spec.SpecCategory.Containment
import com.androidmd3.voyage.ui.spec.SpecCategory.Navigation
import com.androidmd3.voyage.ui.spec.SpecCategory.Selection
import com.androidmd3.voyage.ui.spec.SpecCategory.TextInput
import com.androidmd3.voyage.ui.spec.SpecCoverage.Brief
import com.androidmd3.voyage.ui.spec.SpecCoverage.Deep
import com.androidmd3.voyage.ui.spec.SpecCoverage.Listed
import com.androidmd3.voyage.ui.spec.SpecStatus.ComposeUnavailable
import com.androidmd3.voyage.ui.spec.SpecStatus.Expressive
import com.androidmd3.voyage.ui.spec.SpecStatus.NotRecommended
import com.androidmd3.voyage.ui.spec.SpecStatus.Stable

/**
 * 37 个官方组件的规范目录。
 *
 * 数值只来自知识库 02-Components/ 与 03-Android-Compose/implementation-deltas.md；
 * 每条的来源与核验日期写在 SpecEntry.sources 里，不猜测、不补全。
 */
object SpecCatalog {

    val all: List<SpecEntry>
        get() = listOf(
        appBars,
        badges,
        bottomSheets,
        buttonGroups,
        buttons,
        cards,
        carousel,
        checkbox,
        chips,
        datePickers,
        dialogs,
        divider,
        extendedFab,
        fabMenu,
        fab,
        iconButtons,
        lists,
        loadingIndicator,
        menus,
        navigationBar,
        navigationDrawer,
        navigationRail,
        progressIndicators,
        radioButton,
        scrollFields,
        search,
        segmentedButton,
        sideSheets,
        sliders,
        snackbar,
        splitButton,
        switch,
        tabs,
        textFields,
        timePickers,
        toolbars,
        tooltips,
    )

    val byId: Map<String, SpecEntry>
        get() = all.associateBy { it.id }

    val deepCount: Int get() = all.count { it.coverage == Deep }
    val briefCount: Int get() = all.count { it.coverage == Brief }
    val listedCount: Int get() = all.count { it.coverage == Listed }

    private fun deep(
        id: String,
        nameZh: String,
        nameEn: String,
        category: SpecCategory,
        summary: String,
        specs: List<SpecRow>,
        dos: List<String>,
        donts: List<String>,
        a11y: List<String>,
        slug: String,
        usedInLabel: String,
        usedInRoute: String,
        status: SpecStatus = Stable,
        api: SpecApiStatus = ApiStable,
        checked: String = "2026-11-16",
        demoKey: String = id,
    ) = SpecEntry(
        id = id,
        nameZh = nameZh,
        nameEn = nameEn,
        category = category,
        coverage = Deep,
        status = status,
        apiStatus = api,
        summary = summary,
        specs = specs,
        dos = dos,
        donts = donts,
        a11y = a11y,
        sources = listOf(specSource(slug, checked), specSource(slug, checked, "specs"), composeSource()),
        demoKey = demoKey,
        usedInLabel = usedInLabel,
        usedInRoute = usedInRoute,
    )

    private fun brief(
        id: String,
        nameZh: String,
        nameEn: String,
        category: SpecCategory,
        summary: String,
        specs: List<SpecRow>,
        slug: String,
        status: SpecStatus = Stable,
        api: SpecApiStatus = ApiStable,
        checked: String = "2026-11-16",
    ) = SpecEntry(
        id = id,
        nameZh = nameZh,
        nameEn = nameEn,
        category = category,
        coverage = Brief,
        status = status,
        apiStatus = api,
        summary = summary,
        specs = specs,
        sources = listOf(specSource(slug, checked), composeSource()),
    )

    private fun listed(
        id: String,
        nameZh: String,
        nameEn: String,
        category: SpecCategory,
        summary: String,
        slug: String,
        status: SpecStatus = Stable,
        api: SpecApiStatus = ApiStable,
        checked: String = "2026-11-16",
    ) = SpecEntry(
        id = id,
        nameZh = nameZh,
        nameEn = nameEn,
        category = category,
        coverage = Listed,
        status = status,
        apiStatus = api,
        summary = summary,
        sources = listOf(specSource(slug, checked)),
    )

    // ---------------------------------------------------------------------
    // 导航
    // ---------------------------------------------------------------------

    private val appBars = deep(
        id = "app-bars",
        nameZh = "应用栏",
        nameEn = "App bars",
        category = Navigation,
        summary = "顶部标题与关键操作。当前推荐 small / medium flexible / large flexible；baseline medium/large 不再推荐。flexible 变体仍是 Expressive 实验 API，本范例用稳定的 LargeTopAppBar。",
        specs = listOf(
            SpecRow("Small / Search 高度", "64dp"),
            SpecRow("Medium flexible 高度", "112dp"),
            SpecRow("Large flexible 高度", "120dp"),
            SpecRow("图标", "24dp"),
            SpecRow("图标触控目标", "48dp"),
            SpecRow("手机端 trailing 图标", "最多 2 个 + 1 个头像"),
            SpecRow("标题行数", "flexible 最多 2 行；small 不换行"),
        ),
        dos = listOf("把标题和页面级操作放在这里", "滚动时用 surfaceContainer 表达层级"),
        donts = listOf("不要超过 2 个操作；必要时才用第 3 个", "不要用圆角容器包住 app bar"),
        a11y = listOf("每个图标按钮都要有 contentDescription", "标题不要用装饰性图标替代文本"),
        slug = "app-bars",
        usedInLabel = "首页顶栏",
        usedInRoute = "home",
        checked = "2026-11-16",
        // Medium/Large flexible 仍是 Expressive 实验 API；本范例首页用的是稳定 LargeTopAppBar。
    )

    private val navigationBar = deep(
        id = "navigation-bar",
        nameZh = "底部导航栏",
        nameEn = "Navigation bar",
        category = Navigation,
        summary = "Compact 窗口的 3–5 个一级目的地。Expressive 的 flexible 变体把指示器缩到 56dp、图标区 32dp。",
        specs = listOf(
            SpecRow("Baseline 高度", "80dp（12 + 32 + 4 + label + 16）"),
            SpecRow("指示器", "64 × 32dp"),
            SpecRow("图标", "24dp"),
            SpecRow("图标与标签间距", "4dp"),
            SpecRow("Flexible 指示器", "56dp"),
            SpecRow("Flexible 图标区", "32dp"),
            SpecRow("目的地数量", "3–5 个"),
        ),
        dos = listOf("保持标签可见，不要只留图标", "再次点击当前项时回到该页顶部"),
        donts = listOf("不要和 navigation rail 同时出现", "不要放 6 个以上目的地"),
        a11y = listOf("每一项要朗读「标签 + 选中状态」", "指示器同时用形状和位置表达选中，不只靠颜色"),
        slug = "navigation-bar",
        usedInLabel = "Compact 窗口底栏",
        usedInRoute = "home",
    )

    private val navigationRail = deep(
        id = "navigation-rail",
        nameZh = "导航栏（侧）",
        nameEn = "Navigation rail",
        category = Navigation,
        summary = "Medium 及以上窗口的侧边一级导航。Baseline 宽 80dp；Expressive 可展开到 220–360dp。",
        specs = listOf(
            SpecRow("Baseline 宽度", "80dp"),
            SpecRow("指示器", "56 × 32dp；左右留白 12dp"),
            SpecRow("标签间距 / 项目间距", "4dp / 12dp"),
            SpecRow("项目触控目标", "56dp"),
            SpecRow("Expanded 宽度", "220–360dp；Collapsed 96dp（视觉读取）"),
            SpecRow("Expanded 指示器 / 间距", "56dp / 16dp"),
            SpecRow("项目数量", "3–7 个"),
        ),
        dos = listOf("标签始终可见", "用 header 放品牌或账户入口"),
        donts = listOf("不要横向放置", "收起时不要隐藏整个 rail"),
        a11y = listOf("每个项目需要标签与选中状态语义", "侧边导航的焦点顺序从上到下"),
        slug = "navigation-rail",
        usedInLabel = "Medium+ 窗口侧栏",
        usedInRoute = "home",
    )

    private val navigationDrawer = listed(
        id = "navigation-drawer",
        nameZh = "导航抽屉",
        nameEn = "Navigation drawer",
        category = Navigation,
        summary = "5+ 个一级目的地或 2 层以上结构时使用；官方已不再推荐，优先用 expanded navigation rail。宽度 360dp，指示器 56 × 336dp，圆角 28dp。",
        slug = "navigation-drawer",
        status = NotRecommended,
    )

    private val tabs = deep(
        id = "tabs",
        nameZh = "标签页",
        nameEn = "Tabs",
        category = Navigation,
        summary = "同一层级内容的分组切换。设计稿文本态 48dp、图标+文本 64dp；Compose 的图标+文本 Tab 实测 72dp。",
        specs = listOf(
            SpecRow("文本态高度", "48dp"),
            SpecRow("图标+文本高度", "64dp", "72dp（Compose 实现值）"),
            SpecRow("图标", "24dp"),
            SpecRow("Primary 指示器", "3dp；Secondary 2dp"),
            SpecRow("指示器圆角", "3, 3, 0, 0；最短 24dp；两侧内缩 2dp"),
            SpecRow("图标与文字间距", "8dp"),
            SpecRow("固定标签", "建议 2–4 个；5 个以上用 scrollable"),
            SpecRow("Scrollable 起始偏移", "52dp"),
        ),
        dos = listOf("2–4 个固定标签", "标签文字保持短而稳定"),
        donts = listOf("不要把 tabs 当一级导航", "5 个以上改用 scrollable tabs"),
        a11y = listOf("朗读「标签 + 选中」", "不要只靠下划线颜色表达选中"),
        slug = "tabs",
        usedInLabel = "行程详情三个 Tab",
        usedInRoute = "trip/trip-kyoto",
    )

    private val search = deep(
        id = "search",
        nameZh = "搜索",
        nameEn = "Search",
        category = Navigation,
        summary = "跨内容的搜索入口。Contained 样式属于 Expressive；未聚焦栏高 56dp、宽 360–720dp。Compose 的 SearchBar / DockedSearchBar 仍需实验 opt-in。",
        specs = listOf(
            SpecRow("未聚焦高度", "56dp"),
            SpecRow("未聚焦宽度", "360–720dp"),
            SpecRow("未聚焦内边距", "24dp；聚焦后 12dp，内部再 16dp"),
            SpecRow("容器颜色角色", "surfaceContainerHigh"),
            SpecRow("文字对比度", "≥ 3:1"),
            SpecRow("Docked 高度", "最小 240dp，最大 2/3 屏高"),
            SpecRow("trailing 图标", "最多 2 个"),
        ),
        dos = listOf("输入去抖 250–400ms", "提供清空入口"),
        donts = listOf("不要让输入框与背景只差一个 surface 层级", "不要放超过 2 个 trailing 图标"),
        a11y = listOf("搜索框要有明确标签，不只靠提示文字", "结果数量变化用可朗读文本反馈"),
        slug = "search",
        usedInLabel = "发现页搜索",
        usedInRoute = "discover",
        api = Experimental,
    )

    private val toolbars = listed(
        id = "toolbars",
        nameZh = "工具条",
        nameEn = "Toolbars",
        category = Navigation,
        summary = "Expressive 新增的 docked / floating 工具条，高 64dp、外边距至少 16dp，和 top app bar 不是同一个组件。",
        slug = "toolbars",
        status = Expressive,
        api = ExperimentalExpressive,
    )

    // ---------------------------------------------------------------------
    // 操作
    // ---------------------------------------------------------------------

    private val buttons = deep(
        id = "buttons",
        nameZh = "按钮",
        nameEn = "Buttons",
        category = Actions,
        summary = "五种强调层级：filled / tonal / outlined / text / elevated。尺寸从 XS 到 XL，高度 32–136dp。",
        specs = listOf(
            SpecRow("XS / S / M / L / XL 高度", "32 / 40 / 56 / 96 / 136dp"),
            SpecRow("图标尺寸", "20 / 20 / 24 / 32 / 40dp"),
            SpecRow("默认圆角", "full"),
            SpecRow("水平内边距", "12 / 16 / 24 / 48 / 64dp"),
            SpecRow("图标与文字间距", "4 / 8 / 8 / 12 / 16dp"),
            SpecRow("标准图标", "20dp（Compose IconSize 为 18dp）"),
            SpecRow("Expressive 方形按钮圆角", "12 / 12 / 16 / 28 / 28dp"),
            SpecRow("按下态方形圆角", "8 / 8 / 12 / 16 / 16dp"),
        ),
        dos = listOf("一屏只保留一个 filled 主操作", "标签用动词开头"),
        donts = listOf("不要用多个同等级强调", "不要用按钮表达纯装饰"),
        a11y = listOf("触控目标 ≥ 48dp，XS/S 需要外扩", "禁用态不能只靠降低对比度，要保留可读标签"),
        slug = "buttons",
        usedInLabel = "编辑器保存按钮",
        usedInRoute = "trip_new",
    )

    private val iconButtons = deep(
        id = "icon-buttons",
        nameZh = "图标按钮",
        nameEn = "Icon buttons",
        category = Actions,
        summary = "只有图标的轻量操作。尺寸 XS–XL 为 32/40/56/96/136dp，XS/S 必须把触控目标补到 48dp。",
        specs = listOf(
            SpecRow("XS / S / M / L / XL", "32 / 40 / 56 / 96 / 136dp"),
            SpecRow("XS/S 触控目标", "≥ 48dp"),
            SpecRow("IconButton 默认目标", "48 × 48dp"),
            SpecRow("圆角", "full；方形 12 / 12 / 16 / 28 / 28dp"),
            SpecRow("状态层", "Hover 8%；Focus 10%；Pressed 10%"),
            SpecRow("颜色角色", "Filled primary / Tonal secondaryContainer / Outlined outlineVariant"),
        ),
        dos = listOf("每个图标都要有语义标签", "优先使用熟悉的系统图标"),
        donts = listOf("不要用图标按钮承载长文案操作", "不要省略 contentDescription"),
        a11y = listOf("contentDescription 描述结果，如「删除这条日程」", "相邻图标按钮之间至少留 8dp"),
        slug = "icon-buttons",
        usedInLabel = "行程页排序与设置",
        usedInRoute = "trips",
    )

    private val fab = deep(
        id = "floating-action-button",
        nameZh = "浮动操作按钮",
        nameEn = "Floating action button",
        category = Actions,
        summary = "页面最高频的单一创建动作。官方变体尺寸只在测量图里；Compose baseline 为 56 × 56dp，Small 变体已不再推荐。",
        specs = listOf(
            SpecRow("变体尺寸", "官方未给 dp（Specs 为测量图）"),
            SpecRow("Compose baseline", "56 × 56dp"),
            SpecRow("Small 变体", "不再推荐"),
            SpecRow("默认颜色", "primaryContainer / onPrimaryContainer"),
            SpecRow("可选颜色对", "secondary / tertiary container 与 primary / secondary / tertiary"),
            SpecRow("图标对比度", "≥ 3:1"),
            SpecRow("数量", "一屏一个；不可用时应隐藏而不是禁用"),
        ),
        dos = listOf("一屏最多一个 FAB", "用 extended 形态承载明确动词"),
        donts = listOf("不要放多个 FAB", "不要在 FAB 里放破坏性操作"),
        a11y = listOf("FAB 的 contentDescription 写动作，不写「加号」", "扩展 FAB 的文字要能被朗读"),
        slug = "floating-action-button",
        usedInLabel = "行程列表新建入口",
        usedInRoute = "trips",
        demoKey = "fab",
    )

    private val extendedFab = listed(
        id = "extended-fab",
        nameZh = "扩展浮动按钮",
        nameEn = "Extended FABs",
        category = Actions,
        summary = "带文字的 FAB。Baseline 高 56dp、最小宽 80dp、圆角 16dp、图标 24dp；Medium 80dp、Large 96dp。详细规格见 FAB 深做页。",
        slug = "extended-fab",
    )

    private val fabMenu = brief(
        id = "fab-menu",
        nameZh = "FAB 菜单",
        nameEn = "FAB menu",
        category = Actions,
        summary = "从一个 plain FAB 展开 2–6 个相关动作；属于 Expressive，Compose 仍需实验性 opt-in。",
        specs = listOf(
            SpecRow("关闭按钮", "56dp，图标 20dp"),
            SpecRow("菜单项高度", "56dp，图标 24dp"),
            SpecRow("项间距", "4dp；关闭按钮↔列表 8dp"),
            SpecRow("动作数量", "2–6 个"),
            SpecRow("外边距", "16dp；大窗口 24dp"),
        ),
        slug = "fab-menu",
        status = Expressive,
        api = ExperimentalExpressive,
    )

    private val splitButton = listed(
        id = "split-button",
        nameZh = "拆分按钮",
        nameEn = "Split button",
        category = Actions,
        summary = "主操作 + 展开菜单的组合，Expressive 新增。高度 32–136dp，两段间距 2dp；M3 传统组件里没有。",
        slug = "split-button",
        status = Expressive,
        api = ExperimentalExpressive,
    )

    private val buttonGroups = listed(
        id = "button-groups",
        nameZh = "按钮组",
        nameEn = "Button groups",
        category = Actions,
        summary = "标准组表达多个独立动作，connected 组表达互斥/多选选项并正式替代 segmented button。标准间距 18/12/8/8/8dp，connected 间距 2dp、最小宽 48dp。",
        slug = "button-groups",
        status = Expressive,
        api = ExperimentalExpressive,
    )

    private val segmentedButton = brief(
        id = "segmented-button",
        nameZh = "分段按钮",
        nameEn = "Segmented button",
        category = Actions,
        summary = "互斥选项的旧方案，官方已标注「不再推荐」，新设计用 connected button group 替代。高度 40dp。",
        specs = listOf(
            SpecRow("高度", "40dp"),
            SpecRow("描边", "1dp"),
            SpecRow("水平内边距", "最小 12dp"),
            SpecRow("元素间距", "8dp"),
            SpecRow("触控目标", "48dp"),
            SpecRow("分段数量", "2–5 个"),
            SpecRow("替代方案", "connected button group"),
        ),
        slug = "segmented-button",
        status = NotRecommended,
    )

    // ---------------------------------------------------------------------
    // 容器
    // ---------------------------------------------------------------------

    private val cards = deep(
        id = "cards",
        nameZh = "卡片",
        nameEn = "Cards",
        category = Containment,
        summary = "把相关内容组织成一个可扫读的容器。三种样式：elevated / filled / outlined。",
        specs = listOf(
            SpecRow("圆角", "12dp"),
            SpecRow("内容内边距", "16dp"),
            SpecRow("卡片间距", "8dp"),
            SpecRow("Filled 容器", "surfaceContainerHighest"),
            SpecRow("Elevated 层级", "1dp"),
            SpecRow("Outlined 边框", "outlineVariant 1dp"),
        ),
        dos = listOf("整张卡片可点，或只放操作，二选一", "标题与正文保持清晰层级"),
        donts = listOf("不要卡片里再套卡片", "不要同时让整卡和卡内按钮都可点"),
        a11y = listOf("整卡可点时合并子节点语义", "图片装饰性时 contentDescription = null"),
        slug = "cards",
        usedInLabel = "首页与行程卡片",
        usedInRoute = "home",
    )

    private val lists = deep(
        id = "lists",
        nameZh = "列表",
        nameEn = "Lists",
        category = Containment,
        summary = "单行 56dp、双行 72dp、三行 88dp；Expressive 增加分段式（segmented）列表。",
        specs = listOf(
            SpecRow("单行 / 双行 / 三行高度", "56 / 72 / 88dp"),
            SpecRow("文本起点", "16dp"),
            SpecRow("leading 顶部", "8dp；≥88dp 时 12dp"),
            SpecRow("trailing 终点", "24dp"),
            SpecRow("分隔线内缩", "16 / 24dp"),
            SpecRow("触控目标", "48dp"),
            SpecRow("选中容器", "primaryContainer / onPrimaryContainer"),
        ),
        dos = listOf("用 LazyColumn 虚拟化", "为每一项提供稳定 key"),
        donts = listOf("不要用 Column + forEach 渲染长列表", "不要把整屏内容塞进一个 ListItem"),
        a11y = listOf("每项合并为一条可朗读信息", "trailing 图标按钮要有独立标签"),
        slug = "lists",
        usedInLabel = "行程日程与清单",
        usedInRoute = "trip/trip-kyoto",
    )

    private val carousel = deep(
        id = "carousel",
        nameZh = "轮播",
        nameEn = "Carousel",
        category = Containment,
        summary = "横向浏览同层级内容，六种布局；紧凑屏最多同时显示 3 个舒适项。Compose 的 Carousel API 仍标实验性，本范例首页用 LazyRow 演示同一布局。",
        specs = listOf(
            SpecRow("项目圆角", "28dp"),
            SpecRow("项目间距", "8dp"),
            SpecRow("前后留白", "16dp"),
            SpecRow("Compact 可见项", "最多 3 个"),
            SpecRow("项目文字", "最多 2 行"),
        ),
        dos = listOf("在垂直滚动页里提供「查看全部」替代入口", "项目高度保持一致"),
        donts = listOf("不要让轮播自动无限循环", "不要用轮播承载必须逐项阅读的长文本"),
        a11y = listOf("朗读「第 x 项，共 y 项」", "提供不依赖横向滑动的替代路径"),
        slug = "carousel",
        usedInLabel = "首页灵感横向列表",
        usedInRoute = "home",
        api = Experimental,
    )

    private val dialogs = deep(
        id = "dialogs",
        nameZh = "对话框",
        nameEn = "Dialogs",
        category = Containment,
        summary = "需要用户明确确认的打断式决策。模态对话框层级 Level 3（6dp），圆角 28dp。",
        specs = listOf(
            SpecRow("圆角", "28dp"),
            SpecRow("最小 / 最大宽度", "280 / 560dp"),
            SpecRow("内容内边距", "24dp"),
            SpecRow("图标", "24dp"),
            SpecRow("元素间距", "标题↔正文 16dp；正文↔按钮 24dp；按钮之间 8dp"),
            SpecRow("操作数量", "最多 2 个"),
            SpecRow("层级", "Level 3（6dp）"),
        ),
        dos = listOf("标题说清楚要决定什么", "破坏性操作给出明确的动词"),
        donts = listOf("不要用对话框承载复杂表单", "不要叠两层对话框"),
        a11y = listOf("打开时把焦点移入，关闭后还给触发元素", "按钮顺序与视觉顺序一致"),
        slug = "dialogs",
        usedInLabel = "删除行程确认",
        usedInRoute = "trip/trip-kyoto",
    )

    private val bottomSheets = deep(
        id = "bottom-sheets",
        nameZh = "底部面板",
        nameEn = "Bottom sheets",
        category = Containment,
        summary = "从底部出现的补充内容或操作。模态面板 Level 1（1dp），顶部圆角 28dp；Compose 的 ModalBottomSheet 仍需实验 opt-in。",
        specs = listOf(
            SpecRow("最大宽度", "640dp"),
            SpecRow("顶部外边距", "默认 72dp；窗口 > 640dp 时左右各 56dp"),
            SpecRow("拖拽把手留白", "上下 22dp"),
            SpecRow("顶部圆角", "28dp"),
            SpecRow("模态层级", "Level 1（1dp）"),
            SpecRow("初始高度上限", "屏幕的 50%"),
        ),
        dos = listOf("用 skipPartiallyExpanded 明确是否允许半展开", "把主操作放在面板底部"),
        donts = listOf("不要在面板里再开一个模态面板", "不要用底部面板替代完整页面"),
        a11y = listOf("打开时朗读面板标题", "下滑关闭要能通过返回键完成"),
        slug = "bottom-sheets",
        usedInLabel = "日程详情与添加表单",
        usedInRoute = "trip/trip-kyoto",
        api = Experimental,
    )

    private val sideSheets = listed(
        id = "side-sheets",
        nameZh = "侧边面板",
        nameEn = "Side sheets",
        category = Containment,
        summary = "最大宽度 400dp 的侧边补充层；底部操作区 72dp，模态圆角 16dp。官方标注 Jetpack Compose 不可用，本范例不实现。",
        slug = "side-sheets",
        status = ComposeUnavailable,
        api = NotApplicable,
    )

    private val divider = brief(
        id = "divider",
        nameZh = "分隔线",
        nameEn = "Divider",
        category = Containment,
        summary = "1dp 的分组提示；用 outlineVariant，不要用 outline 画普通分隔线。",
        specs = listOf(
            SpecRow("厚度", "1dp"),
            SpecRow("颜色角色", "outlineVariant"),
            SpecRow("内缩（Specs）", "左 16dp / 右 0dp"),
            SpecRow("列表内缩约定", "16dp / 24dp"),
            SpecRow("Compose 组件", "HorizontalDivider / VerticalDivider"),
        ),
        slug = "divider",
    )

    // ---------------------------------------------------------------------
    // 沟通
    // ---------------------------------------------------------------------

    private val badges = brief(
        id = "badges",
        nameZh = "徽标",
        nameEn = "Badges",
        category = Communication,
        summary = "给图标或导航项附加数量/状态。小圆点 6dp，数字徽标 16dp。",
        specs = listOf(
            SpecRow("小徽标", "6dp，圆角 3dp"),
            SpecRow("数字徽标", "16dp，圆角 8dp，最大 16 × 34dp"),
            SpecRow("徽标偏移", "6 × 6dp（小）/ 14 × 12dp（数字）"),
            SpecRow("文字", "labelSmall，最多 4 个字符（含 +）"),
            SpecRow("颜色角色", "error / onError"),
        ),
        slug = "badges",
    )

    private val progressIndicators = brief(
        id = "progress-indicators",
        nameZh = "进度指示器",
        nameEn = "Progress indicators",
        category = Communication,
        summary = "确定/不确定进度。线性轨道 4dp；圆形默认 40dp；Expressive 增加 wavy 变体。",
        specs = listOf(
            SpecRow("轨道厚度", "4dp；前后留白 4dp；停止点 4dp"),
            SpecRow("圆形默认尺寸", "40dp；范围 24–240dp"),
            SpecRow("Wavy 尺寸", "48dp；振幅 1.6dp；波长 15dp"),
            SpecRow("颜色角色", "active primary / track secondaryContainer"),
            SpecRow("Wavy 变体", "Expressive，Compose 仍实验性"),
            SpecRow("线性最小宽度", "40dp"),
        ),
        slug = "progress-indicators",
        status = Stable,
    )

    private val loadingIndicator = listed(
        id = "loading-indicator",
        nameZh = "加载指示器",
        nameEn = "Loading indicator",
        category = Communication,
        summary = "Expressive 新增的 200ms–5s 等待指示；布局 48dp、可见形状 38dp。Compose 仍需实验性 opt-in。",
        slug = "loading-indicator",
        status = Expressive,
        api = ExperimentalExpressive,
    )

    private val snackbar = deep(
        id = "snackbar",
        nameZh = "Snackbar",
        nameEn = "Snackbar",
        category = Communication,
        summary = "轻量、不打断的反馈。单行 48dp；双行设计 64dp，Compose 实测 68dp。",
        specs = listOf(
            SpecRow("单行高度", "48dp"),
            SpecRow("双行高度", "64dp", "68dp（Compose 实现值）"),
            SpecRow("颜色角色", "inverseSurface / inverseOnSurface / inversePrimary"),
            SpecRow("圆角", "官方未给 dp"),
            SpecRow("自动消失", "4–10 秒；带操作时用 Indefinite"),
            SpecRow("操作按钮", "最多 1 个"),
        ),
        dos = listOf("删除等可逆操作用 Snackbar + 撤销", "文案短，说明发生了什么"),
        donts = listOf("不要用它承载必须确认的破坏性操作", "不要叠多条 Snackbar"),
        a11y = listOf("出现时礼貌播报，不抢焦点", "操作按钮要有可朗读标签"),
        slug = "snackbar",
        usedInLabel = "删除日程后的撤销",
        usedInRoute = "trip/trip-kyoto",
    )

    private val tooltips = listed(
        id = "tooltips",
        nameZh = "工具提示",
        nameEn = "Tooltips",
        category = Communication,
        summary = "补充解释图标或无文字控件。Plain tooltip 高 24dp、内边距 8dp；Compose 实测垂直 4dp + 水平 8dp；TooltipBox 仍需实验 opt-in。",
        slug = "tooltips",
        api = Experimental,
    )

    // ---------------------------------------------------------------------
    // 选择
    // ---------------------------------------------------------------------

    private val checkbox = brief(
        id = "checkbox",
        nameZh = "复选框",
        nameEn = "Checkbox",
        category = Selection,
        summary = "多选或勾选完成。方框 18dp，状态层 40dp，触控目标 48dp。",
        specs = listOf(
            SpecRow("方框", "18dp，圆角 2dp"),
            SpecRow("图标", "18dp"),
            SpecRow("状态层", "40dp"),
            SpecRow("触控目标", "48dp"),
        ),
        slug = "checkbox",
    )

    private val radioButton = brief(
        id = "radio-button",
        nameZh = "单选按钮",
        nameEn = "Radio button",
        category = Selection,
        summary = "互斥选项，至少 2 个、通常不超过 5 个；控件 20dp、触控目标 48dp。",
        specs = listOf(
            SpecRow("控件", "20dp"),
            SpecRow("触控目标", "48dp"),
            SpecRow("状态层", "40dp"),
            SpecRow("选项数量", "2–5 个，始终预选一个"),
            SpecRow("语义", "外层使用 selectableGroup()"),
        ),
        slug = "radio-button",
    )

    private val switch = brief(
        id = "switch",
        nameZh = "开关",
        nameEn = "Switch",
        category = Selection,
        summary = "即时生效的二元设置。轨道 52 × 32dp，滑块 24dp（选中）/ 16dp（未选中）。",
        specs = listOf(
            SpecRow("轨道", "32 × 52dp，描边 2dp"),
            SpecRow("滑块", "选中 24dp / 未选中 16dp；按下 28dp"),
            SpecRow("状态层", "40dp"),
            SpecRow("图标", "16dp"),
            SpecRow("触控目标", "48dp"),
        ),
        slug = "switch",
    )

    private val chips = deep(
        id = "chips",
        nameZh = "纸片",
        nameEn = "Chips",
        category = Selection,
        summary = "紧凑的筛选、输入或辅助操作。高 32dp、圆角 8dp；四种类型用途不同。",
        specs = listOf(
            SpecRow("高度", "32dp"),
            SpecRow("圆角", "8dp"),
            SpecRow("图标", "18dp"),
            SpecRow("水平内边距", "无图标 16dp / 有图标 8dp"),
            SpecRow("元素间距", "8dp；chip 之间至少 8dp"),
            SpecRow("触控目标", "≥ 48dp"),
            SpecRow("文字", "labelLarge，最多 20 个字符"),
        ),
        dos = listOf("筛选用 filter chip，并显示已选状态", "标签短，2–8 个字"),
        donts = listOf("不要把 chip 当按钮做页面主操作", "不要让 chip 行横向溢出屏幕"),
        a11y = listOf("filter chip 用 selected 语义表达选中", "选中状态不要只靠填充色"),
        slug = "chips",
        usedInLabel = "发现页筛选与行程筛选",
        usedInRoute = "discover",
    )

    private val menus = listed(
        id = "menus",
        nameZh = "菜单",
        nameEn = "Menus",
        category = Containment,
        summary = "临时的动作列表。宽 112–280dp、圆角 4dp、项高 48dp、水平内边距 12dp；菜单层级 Level 2（3dp）。",
        slug = "menus",
    )

    // ---------------------------------------------------------------------
    // 输入
    // ---------------------------------------------------------------------

    private val textFields = deep(
        id = "text-fields",
        nameZh = "文本输入框",
        nameEn = "Text fields",
        category = TextInput,
        summary = "收集文本。Filled / Outlined 两种；当前推荐使用 TextFieldState 系 API。",
        specs = listOf(
            SpecRow("默认高度", "56dp"),
            SpecRow("垂直内边距", "Filled 8dp"),
            SpecRow("水平内边距", "无图标 16dp / 有图标 12dp"),
            SpecRow("图标与文字间距", "16dp"),
            SpecRow("Outlined label 内缩", "4dp"),
            SpecRow("支持文本间距", "4dp；到计数器 16dp"),
            SpecRow("圆角", "官方未给 dp", "Compose 默认 4dp"),
            SpecRow("触控目标", "56dp；密度最低 48 × 48dp"),
        ),
        dos = listOf("每个字段有可见 label", "错误信息放在 supporting text"),
        donts = listOf("不要只用 placeholder 当 label", "不要把错误只标红不写原因"),
        a11y = listOf("label 与输入框关联，TalkBack 可朗读", "错误状态用 isError + 文本双信号"),
        slug = "text-fields",
        usedInLabel = "新建行程表单",
        usedInRoute = "trip_new",
        checked = "2026-11-22",
    )

    private val scrollFields = listed(
        id = "scroll-fields",
        nameZh = "滚动选择字段",
        nameEn = "Scroll fields",
        category = TextInput,
        summary = "Expressive 新增的滚动数字/时间选择。小 100dp、中 144dp、大 186dp；必须同时提供文本输入路径。",
        slug = "scroll-fields",
        status = Expressive,
        checked = "2026-11-22",
    )

    private val datePickers = deep(
        id = "date-pickers",
        nameZh = "日期选择器",
        nameEn = "Date pickers",
        category = TextInput,
        summary = "选择单个日期或日期范围。模态设计 360 × 524dp，Compose 实测 360 × 568dp；Compose 日期选择器长期标 Experimental。",
        specs = listOf(
            SpecRow("模态尺寸", "360 × 524dp", "360 × 568dp（Compose 实现值）"),
            SpecRow("Docked 尺寸", "360 × 460dp"),
            SpecRow("圆角", "28dp"),
            SpecRow("日期格", "40dp；触控目标 48dp"),
            SpecRow("层级", "Level 3（6dp）"),
            SpecRow("范围选择", "DateRangePicker"),
        ),
        dos = listOf("新建行程用范围选择，减少两次弹窗", "默认选中合理日期"),
        donts = listOf("不要让用户手输日期格式", "不要允许结束早于开始"),
        a11y = listOf("选择器要朗读当前选中日期", "键盘输入模式要可用"),
        slug = "date-pickers",
        usedInLabel = "新建行程日期范围",
        usedInRoute = "trip_new",
        api = Experimental,
    )

    private val timePickers = deep(
        id = "time-pickers",
        nameZh = "时间选择器",
        nameEn = "Time pickers",
        category = TextInput,
        summary = "钟面或键盘输入选择时间；Expressive 增加可滚动的 time picker；Compose API 长期标 Experimental。",
        specs = listOf(
            SpecRow("容器内边距", "24dp"),
            SpecRow("时间选择器", "96 × 80dp；24 小时制 114 × 80dp"),
            SpecRow("AM/PM", "52 × 80dp（竖）/ 216 × 38dp（横）"),
            SpecRow("表盘", "256dp；手柄 48dp；中心点 8dp；轨道 2dp"),
            SpecRow("输入字段", "96 × 72dp"),
            SpecRow("触控目标", "≥ 48dp"),
            SpecRow("Expressive 变体", "scrollable time picker"),
        ),
        dos = listOf("提供钟面与键盘输入两种方式", "24 小时制与设备设置一致"),
        donts = listOf("不要让用户自己拼 HH:mm 字符串", "不要在钟面上放次要设置"),
        a11y = listOf("每个数字与 AM/PM 都要可朗读", "键盘输入可完成整个流程"),
        slug = "time-pickers",
        usedInLabel = "添加日程的时间",
        usedInRoute = "trip/trip-kyoto",
        checked = "2026-11-22",
        api = Experimental,
    )

    private val sliders = listed(
        id = "sliders",
        nameZh = "滑块",
        nameEn = "Sliders",
        category = TextInput,
        summary = "在连续区间内取值。轨道高度 XS–XL 为 16/24/40/56/96dp，手柄高 44/44/52/68/108dp、宽 4dp。",
        slug = "sliders",
    )
}
