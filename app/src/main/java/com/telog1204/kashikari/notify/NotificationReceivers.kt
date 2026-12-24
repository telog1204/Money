package com.telog1204.kashikari.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.telog1204.kashikari.KashikariApplication
import kotlinx.coroutines.launch

/** 定期通知の時刻に届くアラームを受け取る */
class NotificationAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val scheduledAt = intent.getLongExtra(EXTRA_SCHEDULED_AT, 0)
        launchWithScheduler(context) { it.onAlarm(scheduledAt) }
    }

    companion object {
        private const val EXTRA_SCHEDULED_AT = "scheduledAt"

        fun intent(context: Context, scheduledAt: Long): Intent =
            Intent(context, NotificationAlarmReceiver::class.java).putExtra(EXTRA_SCHEDULED_AT, scheduledAt)
    }
}

/**
 * 再起動、アプリの更新、時刻やタイムゾーンの変更のあとに、定期通知の予定を入れ直す。
 * アラームは再起動すると消え、時計が変わると予定の時刻とずれるため。
 */
class NotificationRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        launchWithScheduler(context) { it.sync() }
    }
}

/** 終わるまでアプリが止められないようにして、[block] を画面の外で動かす */
private fun BroadcastReceiver.launchWithScheduler(
    context: Context,
    block: suspend (NotificationScheduler) -> Unit,
) {
    val app = context.applicationContext as KashikariApplication
    val pendingResult = goAsync()
    app.appScope.launch {
        try {
            block(app.notificationScheduler)
        } finally {
            pendingResult.finish()
        }
    }
}
