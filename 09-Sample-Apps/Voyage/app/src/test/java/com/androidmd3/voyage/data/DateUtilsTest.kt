package com.androidmd3.voyage.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DateUtilsTest {

    private val date = LocalDate.of(2026, 12, 22)

    @Test
    fun formatRange_sameDay_returnsOneDate() {
        assertEquals("12月22日", DateUtils.formatRange(date, date))
    }

    @Test
    fun formatRange_sameYear_usesEnDash() {
        assertEquals("12月22日 – 12月26日", DateUtils.formatRange(date, date.plusDays(4)))
    }

    @Test
    fun formatRange_differentYear_includesBothYears() {
        assertEquals(
            "2026年12月30日 – 2027年1月2日",
            DateUtils.formatRange(LocalDate.of(2026, 12, 30), LocalDate.of(2027, 1, 2)),
        )
    }

    @Test
    fun dateRange_isInclusive() {
        val days = DateUtils.dateRange(date, date.plusDays(4))
        assertEquals(5, days.size)
        assertEquals(date, days.first())
        assertEquals(date.plusDays(4), days.last())
    }

    @Test
    fun dateRange_sameDay_returnsSingleDay() {
        assertEquals(listOf(date), DateUtils.dateRange(date, date))
    }

    @Test
    fun dateRange_endBeforeStart_fallsBackToStart() {
        assertEquals(listOf(date), DateUtils.dateRange(date, date.minusDays(3)))
    }

    @Test
    fun relativeLabel_todayAndNeighbours() {
        assertEquals("今天", DateUtils.relativeLabel(date, date))
        assertEquals("昨天", DateUtils.relativeLabel(date.minusDays(1), date))
        assertEquals("明天", DateUtils.relativeLabel(date.plusDays(1), date))
    }
}
