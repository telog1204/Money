package com.telog1204.kashikari

import android.app.Application
import android.content.res.Configuration
import androidx.glance.appwidget.updateAll
import com.telog1204.kashikari.data.AppDatabase
import com.telog1204.kashikari.data.PresetRecorder
import com.telog1204.kashikari.data.PresetRepository
import com.telog1204.kashikari.data.RecordRepository
import com.telog1204.kashikari.data.SettingsRepository
import com.telog1204.kashikari.notify.BalanceNotification
import com.telog1204.kashikari.notify.NotificationScheduler
import com.telog1204.kashikari.widget.KashikariWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class KashikariApplication : Application() {
    /** 画面を閉じても途中で止めたくない処理（記録・取り消しなど）に使う */
    val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: AppDatabase by lazy { AppDatabase.create(this) }
    val recordRepository: RecordRepository by lazy { RecordRepository(database.recordDao()) }
    val presetRepository: PresetRepository by lazy { PresetRepository(database, database.presetDao()) }
    val presetRecorder: PresetRecorder by lazy { PresetRecorder(recordRepository) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val notificationScheduler: NotificationScheduler by lazy {
        NotificationScheduler(this, settingsRepository, recordRepository)
    }

    private val currentFontScale by lazy { MutableStateFlow(resources.configuration.fontScale) }

    /** スマホの文字サイズの設定（標準が 1）。ウィジェットの文字の大きさは、これに合わせて決める */
    val fontScale: StateFlow<Float> get() = currentFontScale

    override fun onCreate() {
        super.onCreate()
        BalanceNotification.createChannel(this)
        // 記録・ボタン・文字サイズの設定が変わったら、すぐにウィジェットの表示を更新する。
        // 動いていない間に文字サイズの設定が変わっていることもあるので、起動したときにも1回更新する
        appScope.launch {
            combine(recordRepository.balance, presetRepository.presets, fontScale) { balance, presets, scale ->
                Triple(balance, presets, scale)
            }
                .distinctUntilChanged()
                .collect { KashikariWidget().updateAll(this@KashikariApplication) }
        }
        // ボタンや選択が変わったら、アイコン長押しのショートカットを作り直す
        appScope.launch {
            combine(presetRepository.presets, settingsRepository.shortcutPresetIds) { presets, ids -> presets to ids }
                .distinctUntilChanged()
                .collect { (presets, ids) -> ShortcutPublisher.publish(this@KashikariApplication, presets, ids) }
        }
        // 定期通知のオン・オフやタイミングが変わったら、予定を入れ直す。
        // 強制停止などで予定が消えていても戻るよう、起動したときにも必ず1回入れ直す
        appScope.launch {
            settingsRepository.notificationSettings
                .map { it.enabled to it.timing }
                .distinctUntilChanged()
                .collect { notificationScheduler.sync() }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        currentFontScale.value = newConfig.fontScale
    }
}
