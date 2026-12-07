package com.androidmd3.prism.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/** 纯函数测试：不触碰 android.* 类，可在 JVM 上直接跑（AGP 9 需显式声明 JUnit，见 app/build.gradle.kts）。 */
class DateGroupsTest {

    @Test
    fun `formatSize uses binary units`() {
        assertEquals("未知", formatSize(0))
        assertEquals("512 B", formatSize(512))
        assertEquals("1.0 KB", formatSize(1024))
        assertEquals("2.0 KB", formatSize(2048))
        assertEquals("5.0 MB", formatSize(5L * 1024 * 1024))
        assertEquals("1.5 GB", formatSize((1.5 * 1024 * 1024 * 1024).toLong()))
    }

    @Test
    fun `dayHeaderLabel is relative for today and yesterday`() {
        val today = LocalDate.of(2026, 11, 23)
        assertEquals("今天", dayHeaderLabel(today, today))
        assertEquals("昨天", dayHeaderLabel(today.minusDays(1), today))
        assertEquals("2026年11月20日 星期五", dayHeaderLabel(today.minusDays(3), today))
    }

    @Test
    fun `formatTimestamp respects the given zone`() {
        val instant = java.time.Instant.parse("2026-11-23T02:30:00Z")
        val shanghai = formatTimestamp(instant.toEpochMilli(), ZoneId.of("Asia/Shanghai"))
        assertEquals("2026年11月23日 10:30", shanghai)
        val utc = formatTimestamp(instant.toEpochMilli(), ZoneId.of("UTC"))
        assertEquals("2026年11月23日 02:30", utc)
    }
}
