package com.telog1204.kashikari.domain

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.util.Locale

/** 記録の日時（エポックミリ秒）の表示と変更。 */
object RecordDateTime {
    fun toZoned(epochMillis: Long, zone: ZoneId): ZonedDateTime =
        Instant.ofEpochMilli(epochMillis).atZone(zone)

    /** 編集画面の日付。例：2026年12月9日（水） */
    fun dateLabel(date: LocalDate): String {
        val weekday = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.JAPANESE)
        return "${date.year}年${date.monthValue}月${date.dayOfMonth}日（$weekday）"
    }

    /** 編集画面の時刻。例：13:05、9:05 */
    fun timeLabel(time: LocalTime): String = "${time.hour}:${time.minute.toString().padStart(2, '0')}"

    /** 時刻はそのままで、日付だけを変える */
    fun withDate(epochMillis: Long, date: LocalDate, zone: ZoneId): Long =
        toZoned(epochMillis, zone).with(date).toInstant().toEpochMilli()

    /** 日付はそのままで、時刻（時・分）だけを変える。秒は0にする。 */
    fun withTime(epochMillis: Long, hour: Int, minute: Int, zone: ZoneId): Long =
        toZoned(epochMillis, zone)
            .withHour(hour)
            .withMinute(minute)
            .withSecond(0)
            .withNano(0)
            .toInstant()
            .toEpochMilli()
}
