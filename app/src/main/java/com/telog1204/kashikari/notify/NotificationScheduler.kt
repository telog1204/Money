package com.telog1204.kashikari.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import com.telog1204.kashikari.data.RecordRepository
import com.telog1204.kashikari.data.SettingsRepository
import com.telog1204.kashikari.domain.NotificationSchedule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.ZoneId

/** 定期通知の予定をアラームに入れ、時刻になったら残りを通知する（設計書 8章） */
class NotificationScheduler(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val recordRepository: RecordRepository,
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val mutex = Mutex()

    /** 今の設定に合わせて、次の予定を入れ直す（オフなら取り消す）。何度呼んでもよい。 */
    suspend fun sync() = mutex.withLock {
        val at = settingsRepository.scheduleNotification(System.currentTimeMillis(), ZoneId.systemDefault())
        if (at == null) cancel() else register(at)
    }

    /** [scheduledAt] の予定のアラームが届いた */
    suspend fun onAlarm(scheduledAt: Long) {
        if (settingsRepository.takeNotification(scheduledAt, System.currentTimeMillis())) {
            val balance = recordRepository.balance.first()
            val skipZero = settingsRepository.notificationSettings.first().skipZero
            if (NotificationSchedule.shouldNotify(balance, skipZero)) {
                BalanceNotification.show(context, balance)
            } else {
                // 前回の通知が残っていると、古い金額が今の残りに見えるので消す
                BalanceNotification.dismiss(context)
            }
        }
        sync()
    }

    /**
     * 正確でないアラームを2つ重ねて入れ、先に届いたほうで通知する。
     * - setWindow は10分以内に届くが、省電力状態（Doze）の間は届かない
     * - setAndAllowWhileIdle は省電力状態でも届くが、ふだんは1時間ほど遅れることがある
     */
    private fun register(at: Long) {
        alarmManager.setWindow(AlarmManager.RTC_WAKEUP, at, WINDOW_MILLIS, pendingIntent(REQUEST_WINDOW, at))
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pendingIntent(REQUEST_WHILE_IDLE, at))
    }

    private fun cancel() {
        alarmManager.cancel(pendingIntent(REQUEST_WINDOW, 0))
        alarmManager.cancel(pendingIntent(REQUEST_WHILE_IDLE, 0))
    }

    private fun pendingIntent(requestCode: Int, scheduledAt: Long): PendingIntent = PendingIntent.getBroadcast(
        context,
        requestCode,
        NotificationAlarmReceiver.intent(context, scheduledAt),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private companion object {
        /** Android 12 以上で指定できる、いちばん短い幅 */
        const val WINDOW_MILLIS = 10L * 60 * 1000

        const val REQUEST_WINDOW = 1
        const val REQUEST_WHILE_IDLE = 2
    }
}
