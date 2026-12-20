package com.androidmd3.voyage.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 日期格式化与分组纯函数（有单测）。 */
object DateUtils {

    private val monthDay = DateTimeFormatter.ofPattern("M月d日", Locale.CHINA)
    private val monthDayWeek = DateTimeFormatter.ofPattern("M月d日 EEE", Locale.CHINA)
    private val iso = DateTimeFormatter.ISO_LOCAL_DATE

    fun formatDate(date: LocalDate): String = date.format(monthDay)

    fun formatDayHeader(date: LocalDate): String = date.format(monthDayWeek)

    fun formatIso(date: LocalDate): String = date.format(iso)

    fun parseIso(value: String): LocalDate? = runCatching { LocalDate.parse(value, iso) }.getOrNull()

    fun formatRange(start: LocalDate, end: LocalDate): String {
        if (start == end) return formatDate(start)
        return if (start.year == end.year) {
            "${formatDate(start)} – ${formatDate(end)}"
        } else {
            "${start.year}年${formatDate(start)} – ${end.year}年${formatDate(end)}"
        }
    }

    fun relativeLabel(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
        today -> "今天"
        today.minusDays(1) -> "昨天"
        today.plusDays(1) -> "明天"
        else -> formatDayHeader(date)
    }

    fun dayLabel(index: Int, date: LocalDate): String = "第 ${index + 1} 天 · ${formatDayHeader(date)}"

    /** 编辑器里按开始/结束日期生成连续的日期列表。 */
    fun dateRange(start: LocalDate, end: LocalDate): List<LocalDate> {
        if (end.isBefore(start)) return listOf(start)
        return generateSequence(start) { it.plusDays(1) }
            .takeWhile { !it.isAfter(end) }
            .toList()
    }
}
