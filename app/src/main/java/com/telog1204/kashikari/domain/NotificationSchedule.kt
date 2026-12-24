package com.telog1204.kashikari.domain

import java.math.BigInteger
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

/** 定期通知の頻度（設計書 8章） */
enum class NotificationFrequency(val label: String) {
    DAILY("毎日"),
    WEEKLY("毎週"),
    MONTHLY("毎月"),
}

/**
 * 定期通知のタイミング。
 * 今の頻度で使わない項目（毎日のときの曜日など）も、頻度を戻したときのために残しておく。
 */
data class NotificationTiming(
    val frequency: NotificationFrequency = NotificationFrequency.WEEKLY,
    val dayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
    /** 1〜28、または月末（[LAST_DAY_OF_MONTH]） */
    val dayOfMonth: Int = 1,
    val hour: Int = 21,
    val minute: Int = 0,
) {
    companion object {
        /** 月末。日数が足りない月は、その月の最後の日になる */
        const val LAST_DAY_OF_MONTH = 31

        /** 月末のほかに選べる日 */
        val DAYS_OF_MONTH = 1..28

        /** 曜日を選ぶときの並び（日〜土） */
        val WEEKDAYS: List<DayOfWeek> = (0L..6L).map { DayOfWeek.SUNDAY.plus(it) }
    }
}

/** 定期通知の設定 */
data class NotificationSettings(
    val enabled: Boolean = false,
    val timing: NotificationTiming = NotificationTiming(),
    /** 残りが0円のときは通知しない */
    val skipZero: Boolean = false,
)

/** 定期通知をいつ出すかの計算。日時はエポックミリ秒で表す。 */
object NotificationSchedule {
    /** 時刻を過ぎてからでも通知する長さ。これより遅れたら、その回は飛ばす */
    const val LATE_LIMIT_MILLIS = 24L * 60 * 60 * 1000

    /** [after] より後で、いちばん早い通知の日時 */
    fun next(timing: NotificationTiming, after: Long, zone: ZoneId): Long {
        val time = LocalTime.of(timing.hour, timing.minute)
        return dates(timing, Instant.ofEpochMilli(after).atZone(zone).toLocalDate())
            .map { ZonedDateTime.of(it, time, zone).toInstant().toEpochMilli() }
            .first { it > after }
    }

    /**
     * アラームに入れる日時。
     *
     * [scheduledAt] は登録してある予定のうち、まだ通知していないもの。[notifiedAt] は最後に通知した予定。
     *
     * 予定はアプリの起動や再起動のたびに入れ直すが、アラームは時刻より少し遅れて届く。
     * 時刻を過ぎた予定をそこで捨てると、その回の通知が抜けるので、通知するまでは同じ日時を返す。
     */
    fun target(
        timing: NotificationTiming,
        now: Long,
        zone: ZoneId,
        scheduledAt: Long?,
        notifiedAt: Long?,
    ): Long {
        if (scheduledAt != null && scheduledAt <= now && now - scheduledAt <= LATE_LIMIT_MILLIS) return scheduledAt
        val next = next(timing, now, zone)
        // 時計が少し戻されたときに、通知し終えた回をもう一度通知しない
        return if (next == notifiedAt) next(timing, next, zone) else next
    }

    fun shouldNotify(balance: BigInteger, skipZero: Boolean): Boolean = !(skipZero && balance.signum() == 0)

    /** 通知する日の並び。最初の日は [from] より前のこともある */
    private fun dates(timing: NotificationTiming, from: LocalDate): Sequence<LocalDate> = when (timing.frequency) {
        NotificationFrequency.DAILY -> generateSequence(from) { it.plusDays(1) }
        NotificationFrequency.WEEKLY ->
            generateSequence(from.with(TemporalAdjusters.nextOrSame(timing.dayOfWeek))) { it.plusWeeks(1) }
        NotificationFrequency.MONTHLY ->
            generateSequence(YearMonth.from(from)) { it.plusMonths(1) }
                .map { it.atDay(minOf(timing.dayOfMonth, it.lengthOfMonth())) }
    }
}

/** 定期通知のタイミングの表示 */
object NotificationFormat {
    /** 設定画面の表示。例：毎日 21:00 / 毎週 日曜日 21:00 / 毎月 15日 21:00 / 毎月 月末 21:00 */
    fun timing(timing: NotificationTiming): String {
        val day = when (timing.frequency) {
            NotificationFrequency.DAILY -> null
            NotificationFrequency.WEEKLY -> weekday(timing.dayOfWeek)
            NotificationFrequency.MONTHLY -> dayOfMonth(timing.dayOfMonth)
        }
        return listOfNotNull(timing.frequency.label, day, time(timing)).joinToString(" ")
    }

    fun time(timing: NotificationTiming): String = RecordDateTime.timeLabel(LocalTime.of(timing.hour, timing.minute))

    /** 例：日曜日 */
    fun weekday(day: DayOfWeek): String = day.getDisplayName(TextStyle.FULL, Locale.JAPANESE)

    /** 例：日 */
    fun shortWeekday(day: DayOfWeek): String = day.getDisplayName(TextStyle.SHORT, Locale.JAPANESE)

    /** 例：15日 / 月末 */
    fun dayOfMonth(day: Int): String = if (day == NotificationTiming.LAST_DAY_OF_MONTH) "月末" else "${day}日"
}
