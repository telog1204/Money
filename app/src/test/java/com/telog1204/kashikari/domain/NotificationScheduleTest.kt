package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class NotificationScheduleTest {
    private val tokyo = ZoneId.of("Asia/Tokyo")

    private val daily = NotificationTiming(frequency = NotificationFrequency.DAILY)
    private val sunday = NotificationTiming(frequency = NotificationFrequency.WEEKLY, dayOfWeek = DayOfWeek.SUNDAY)

    private fun monthly(day: Int) = NotificationTiming(frequency = NotificationFrequency.MONTHLY, dayOfMonth = day)

    private fun at(text: String, zone: ZoneId = tokyo): Long =
        LocalDateTime.parse(text).atZone(zone).toInstant().toEpochMilli()

    private fun local(millis: Long, zone: ZoneId = tokyo): String =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDateTime().toString()

    private fun next(timing: NotificationTiming, after: String): String =
        local(NotificationSchedule.next(timing, at(after), tokyo))

    @Test
    fun daily() {
        assertEquals("2026-12-24T21:00", next(daily, "2026-12-24T20:59:59"))
        // ちょうどの時刻は、もう過ぎたものとして次の日にする
        assertEquals("2026-12-25T21:00", next(daily, "2026-12-24T21:00"))
        assertEquals("2027-01-01T21:00", next(daily, "2026-12-31T21:30"))
    }

    @Test
    fun weekly() {
        // 2026-12-27 は日曜日
        assertEquals("2026-12-27T21:00", next(sunday, "2026-12-24T12:00"))
        assertEquals("2026-12-27T21:00", next(sunday, "2026-12-27T20:59"))
        assertEquals("2027-01-03T21:00", next(sunday, "2026-12-27T21:00"))
        assertEquals("2026-12-28T21:00", next(sunday.copy(dayOfWeek = DayOfWeek.MONDAY), "2026-12-27T21:00"))
    }

    @Test
    fun monthly() {
        assertEquals("2026-12-28T21:00", next(monthly(28), "2026-12-24T12:00"))
        assertEquals("2027-01-15T21:00", next(monthly(15), "2026-12-24T12:00"))
        assertEquals("2027-01-24T21:00", next(monthly(24), "2026-12-24T21:00"))
        assertEquals("2027-02-28T21:00", next(monthly(28), "2027-01-28T21:00"))
    }

    @Test
    fun endOfMonth() {
        val last = monthly(NotificationTiming.LAST_DAY_OF_MONTH)
        assertEquals("2026-12-31T21:00", next(last, "2026-12-24T12:00"))
        assertEquals("2027-01-31T21:00", next(last, "2026-12-31T21:00"))
        assertEquals("2027-02-28T21:00", next(last, "2027-01-31T21:00"))
        assertEquals("2027-03-31T21:00", next(last, "2027-02-28T21:00"))
        assertEquals("2027-04-30T21:00", next(last, "2027-04-01T00:00"))
        // うるう年
        assertEquals("2028-02-29T21:00", next(last, "2028-02-28T21:00"))
    }

    @Test
    fun hourAndMinute() {
        assertEquals("2026-12-24T07:05", next(daily.copy(hour = 7, minute = 5), "2026-12-24T07:04"))
        assertEquals("2026-12-25T00:00", next(daily.copy(hour = 0, minute = 0), "2026-12-24T00:00"))
        assertEquals("2026-12-24T23:59", next(daily.copy(hour = 23, minute = 59), "2026-12-24T23:58"))
    }

    @Test
    fun usesLocalTimeOfTheZone() {
        val newYork = ZoneId.of("America/New_York")
        val after = at("2026-12-24T12:00")
        assertEquals("2026-12-24T21:00", local(NotificationSchedule.next(daily, after, newYork), newYork))
        // 夏時間で飛ばされる時刻（2027-03-14 2:30）でも止まらず、その日のうちに通知する
        val skipped = daily.copy(hour = 2, minute = 30)
        val first = NotificationSchedule.next(skipped, at("2027-03-14T00:00", newYork), newYork)
        assertEquals("2027-03-14T03:30", local(first, newYork))
        assertEquals("2027-03-15T02:30", local(NotificationSchedule.next(skipped, first, newYork), newYork))
    }

    private fun target(now: String, scheduledAt: String?, notifiedAt: String?): String = local(
        NotificationSchedule.target(sunday, at(now), tokyo, scheduledAt?.let { at(it) }, notifiedAt?.let { at(it) }),
    )

    @Test
    fun targetIsNextWhenNothingIsWaiting() {
        assertEquals("2026-12-27T21:00", target("2026-12-24T12:00", null, null))
        assertEquals("2027-01-03T21:00", target("2026-12-27T21:03", null, "2026-12-27T21:00"))
    }

    @Test
    fun targetKeepsLateNotificationUntilItIsShown() {
        // アラームが届く前にアプリが起動しても、その回を捨てない
        assertEquals("2026-12-27T21:00", target("2026-12-27T21:03", "2026-12-27T21:00", "2026-12-20T21:00"))
        // 電源が切れていて、次の日の朝に入れた
        assertEquals("2026-12-27T21:00", target("2026-12-28T07:00", "2026-12-27T21:00", null))
        assertEquals("2026-12-27T21:00", target("2026-12-28T21:00", "2026-12-27T21:00", null))
        // 1日より遅れたら、その回は飛ばす
        assertEquals("2027-01-03T21:00", target("2026-12-28T21:01", "2026-12-27T21:00", null))
    }

    @Test
    fun targetIsRecalculatedForFutureSchedule() {
        // タイムゾーンが変わったあとなど、先の予定は今の設定から計算し直す
        assertEquals("2026-12-27T21:00", target("2026-12-24T12:00", "2026-12-27T13:00", null))
    }

    @Test
    fun targetDoesNotRepeatAfterClockIsSetBack() {
        assertEquals("2027-01-03T21:00", target("2026-12-27T20:59:58", null, "2026-12-27T21:00"))
    }

    @Test
    fun zeroBalance() {
        assertFalse(NotificationSchedule.shouldNotify(BigInteger.ZERO, skipZero = true))
        assertTrue(NotificationSchedule.shouldNotify(BigInteger.ZERO, skipZero = false))
        assertTrue(NotificationSchedule.shouldNotify(BigInteger.valueOf(-1), skipZero = true))
    }

    @Test
    fun format() {
        assertEquals("毎週 日曜日 21:00", NotificationFormat.timing(NotificationTiming()))
        assertEquals("毎日 9:05", NotificationFormat.timing(daily.copy(hour = 9, minute = 5)))
        assertEquals("毎月 15日 21:00", NotificationFormat.timing(monthly(15)))
        assertEquals("毎月 月末 21:00", NotificationFormat.timing(monthly(NotificationTiming.LAST_DAY_OF_MONTH)))
    }

    @Test
    fun weekdaysStartFromSunday() {
        assertEquals("日月火水木金土", NotificationTiming.WEEKDAYS.joinToString("") { NotificationFormat.shortWeekday(it) })
    }
}
