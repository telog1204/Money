package com.telog1204.kashikari

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock

/** スマホの標準の時計アプリのタイマーを始める（設計書 6.1）。アプリの中では時間を数えない。 */
object TimerLauncher {
    /** 始められたら true。受け取れるアプリがないときは false。 */
    fun start(context: Context, name: String, minutes: Int): Boolean {
        val intent = Intent(AlarmClock.ACTION_SET_TIMER)
            .putExtra(AlarmClock.EXTRA_LENGTH, minutes * 60)
            .putExtra(AlarmClock.EXTRA_MESSAGE, name)
            .putExtra(AlarmClock.EXTRA_SKIP_UI, true)
        if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            false
        } catch (e: SecurityException) {
            false
        }
    }

    const val FAILED_MESSAGE = "タイマーを開始できませんでした"
}
