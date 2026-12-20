package com.androidmd3.voyage.data.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** 目的地。艺术图由主题色 + 形状生成，不依赖网络图片。 */
data class Destination(
    val id: String,
    val name: String,
    val region: String,
    val summary: String,
    val tags: List<String>,
    val bestSeason: String,
    val rating: Float,
    val artSeed: Int,
)

enum class ItineraryCategory(val label: String) {
    Sight("景点"),
    Food("餐饮"),
    Transport("交通"),
    Stay("住宿"),
    Note("备注"),
}

data class ItineraryItem(
    val id: String,
    val time: String,
    val title: String,
    val category: ItineraryCategory,
    val note: String = "",
    val done: Boolean = false,
)

data class TripDay(
    val date: LocalDate,
    val items: List<ItineraryItem>,
)

data class ChecklistItem(
    val id: String,
    val text: String,
    val done: Boolean = false,
)

data class Trip(
    val id: String,
    val title: String,
    val destinationId: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val travelers: Int = 1,
    val notes: String = "",
    val days: List<TripDay> = emptyList(),
    val checklist: List<ChecklistItem> = emptyList(),
    val favorite: Boolean = false,
) {
    val dayCount: Int
        get() = (ChronoUnit.DAYS.between(startDate, endDate) + 1).toInt().coerceAtLeast(1)

    val totalItems: Int
        get() = days.sumOf { it.items.size }

    val doneItems: Int
        get() = days.sumOf { day -> day.items.count { it.done } }

    val progress: Float
        get() = if (totalItems == 0) 0f else doneItems.toFloat() / totalItems

    fun status(today: LocalDate = LocalDate.now()): TripStatus = when {
        today.isBefore(startDate) -> TripStatus.Upcoming
        today.isAfter(endDate) -> TripStatus.Past
        else -> TripStatus.Ongoing
    }
}

enum class TripStatus(val label: String) {
    Upcoming("即将出发"),
    Ongoing("进行中"),
    Past("已结束"),
}

enum class TripFilter(val label: String) {
    All("全部"),
    Upcoming("即将出发"),
    Ongoing("进行中"),
    Past("已结束"),
}

enum class TripSort(val label: String) {
    StartDate("出发日期"),
    Title("名称"),
    Progress("完成度"),
}

/** 目的地的展示标签，供发现页筛选。 */
val Destination.filterTags: List<String>
    get() = tags + bestSeason
