package com.androidmd3.voyage.ui.spec

enum class SpecCategory(val label: String) {
    Actions("操作"),
    Communication("沟通"),
    Containment("容器"),
    Navigation("导航"),
    Selection("选择"),
    TextInput("输入"),
}

enum class SpecCoverage(val label: String) {
    Deep("深做"),
    Brief("简版"),
    Listed("收录"),
}

enum class SpecStatus(val label: String) {
    Stable("稳定"),
    Expressive("Expressive"),
    NotRecommended("不再推荐"),
    Deprecated("已弃用"),
    ComposeUnavailable("Compose 不可用"),
}

enum class SpecApiStatus(val label: String) {
    Stable("API Stable"),
    Experimental("API Experimental"),
    ExperimentalExpressive("API Experimental Expressive"),
    NotApplicable("—"),
}

data class SpecRow(
    val label: String,
    val design: String,
    val compose: String? = null,
)

data class SpecSource(
    val title: String,
    val url: String,
    val checkedDate: String,
)

data class SpecEntry(
    val id: String,
    val nameZh: String,
    val nameEn: String,
    val category: SpecCategory,
    val coverage: SpecCoverage,
    val status: SpecStatus,
    val apiStatus: SpecApiStatus,
    val summary: String,
    val specs: List<SpecRow> = emptyList(),
    val dos: List<String> = emptyList(),
    val donts: List<String> = emptyList(),
    val a11y: List<String> = emptyList(),
    val sources: List<SpecSource> = emptyList(),
    val demoKey: String? = null,
    val usedInLabel: String? = null,
    val usedInRoute: String? = null,
) {
    val searchable: String
        get() = "$nameZh $nameEn ${category.label} $summary"
}

fun specSource(
    slug: String,
    checkedDate: String = "2026-11-16",
    page: String = "overview",
): SpecSource = SpecSource(
    title = "Material 3 · $slug / $page",
    url = "https://m3.material.io/components/$slug/$page",
    checkedDate = checkedDate,
)

fun composeSource(): SpecSource = SpecSource(
    title = "androidx.compose.material3 · API reference",
    url = "https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary",
    checkedDate = "2026-12-07",
)
