package com.androidmd3.prism.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 时间线按天分组用的工具。全部是纯函数，便于单元测试（见 app/src/test）。 */

private val headerFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy年M月d日 EEEE", Locale.CHINA)

private val shortFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINA)

fun MediaItem.day(zone: ZoneId = ZoneId.systemDefault()): LocalDate =
    Instant.ofEpochMilli(lastModified).atZone(zone).toLocalDate()

/** 今天/昨天用相对说法，更早用绝对日期。 */
fun dayHeaderLabel(
    date: LocalDate,
    today: LocalDate = LocalDate.now(),
): String = when (date) {
    today -> "今天"
    today.minusDays(1) -> "昨天"
    else -> date.format(headerFormatter)
}

/** 详情面板里用的完整日期时间。 */
fun formatTimestamp(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    Instant.ofEpochMilli(epochMillis).atZone(zone)
        .format(DateTimeFormatter.ofPattern("yyyy年M月d日 HH:mm", Locale.CHINA))

fun formatShortDate(date: LocalDate): String = date.format(shortFormatter)

/** 把字节数格式化成人类可读体积。 */
fun formatSize(bytes: Long): String {
    if (bytes <= 0L) return "未知"
    val units = arrayOf("B", "KB", "MB", "GB")
    var value = bytes.toDouble()
    var unit = 0
    while (value >= 1024 && unit < units.lastIndex) {
        value /= 1024
        unit++
    }
    return if (unit == 0) "${bytes} B" else String.format(Locale.US, "%.1f %s", value, units[unit])
}

/** 按天分组，保持传入顺序（调用方已排序）。 */
fun groupByDay(items: List<MediaItem>): List<Pair<LocalDate, List<MediaItem>>> =
    items.groupBy { it.day() }
        .toSortedMap(compareByDescending { it })
        .map { (date, list) -> date to list }
