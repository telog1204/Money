package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class RecordDateTimeTest {
    private val zone = ZoneId.of("Asia/Tokyo")
    private fun millis(dt: LocalDateTime) = dt.atZone(zone).toInstant().toEpochMilli()
    private fun local(millis: Long) = RecordDateTime.toZoned(millis, zone).toLocalDateTime()

    @Test
    fun labels() {
        assertEquals("2026年12月9日（水）", RecordDateTime.dateLabel(LocalDate.of(2026, 12, 9)))
        assertEquals("13:05", RecordDateTime.timeLabel(LocalTime.of(13, 5)))
        assertEquals("9:00", RecordDateTime.timeLabel(LocalTime.of(9, 0)))
    }

    @Test
    fun changeDateKeepsTime() {
        val original = millis(LocalDateTime.of(2026, 12, 9, 13, 5, 30))
        val changed = RecordDateTime.withDate(original, LocalDate.of(2026, 11, 30), zone)
        assertEquals(LocalDateTime.of(2026, 11, 30, 13, 5, 30), local(changed))
    }

    @Test
    fun changeTimeKeepsDate() {
        val original = millis(LocalDateTime.of(2026, 12, 9, 13, 5, 30))
        val changed = RecordDateTime.withTime(original, 8, 45, zone)
        assertEquals(LocalDateTime.of(2026, 12, 9, 8, 45, 0), local(changed))
    }
}
