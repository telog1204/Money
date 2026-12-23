package com.telog1204.kashikari

import android.app.Application
import androidx.glance.appwidget.updateAll
import com.telog1204.kashikari.data.AppDatabase
import com.telog1204.kashikari.data.PresetRecorder
import com.telog1204.kashikari.data.PresetRepository
import com.telog1204.kashikari.data.RecordRepository
import com.telog1204.kashikari.data.SettingsRepository
import com.telog1204.kashikari.widget.KashikariWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

class KashikariApplication : Application() {
    /** 画面を閉じても途中で止めたくない処理（記録・取り消しなど）に使う */
    val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: AppDatabase by lazy { AppDatabase.create(this) }
    val recordRepository: RecordRepository by lazy { RecordRepository(database.recordDao()) }
    val presetRepository: PresetRepository by lazy { PresetRepository(database, database.presetDao()) }
    val presetRecorder: PresetRecorder by lazy { PresetRecorder(recordRepository) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    override fun onCreate() {
        super.onCreate()
        // 記録やボタンが変わったら、すぐにウィジェットの表示を更新する
        appScope.launch {
            combine(recordRepository.balance, presetRepository.presets) { balance, presets -> balance to presets }
                .distinctUntilChanged()
                .drop(1)
                .collect { KashikariWidget().updateAll(this@KashikariApplication) }
        }
        // ボタンや選択が変わったら、アイコン長押しのショートカットを作り直す
        appScope.launch {
            combine(presetRepository.presets, settingsRepository.shortcutPresetIds) { presets, ids -> presets to ids }
                .distinctUntilChanged()
                .collect { (presets, ids) -> ShortcutPublisher.publish(this@KashikariApplication, presets, ids) }
        }
    }
}
