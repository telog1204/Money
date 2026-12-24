package com.telog1204.kashikari.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.data.PresetRepository
import com.telog1204.kashikari.data.SettingsRepository
import com.telog1204.kashikari.domain.NotificationSettings
import com.telog1204.kashikari.domain.ShortcutRules
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val presetRepository: PresetRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    /** 読み込み中は null */
    val presets: StateFlow<List<Preset>?> = presetRepository.presets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** ショートカットに出すボタンの表示。例：洗濯・乾燥（2/4） */
    val shortcutSummary: StateFlow<String> =
        combine(presetRepository.presets, settingsRepository.shortcutPresetIds) { presets, ids ->
            val byId = presets.associateBy { it.id }
            ShortcutRules.summary(ShortcutRules.selected(presets.map { it.id }, ids).mapNotNull { byId[it]?.name })
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    /** 定期通知の設定。読み込み中は null */
    val notification: StateFlow<NotificationSettings?> = settingsRepository.notificationSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun reorder(ids: List<Long>) {
        viewModelScope.launch { presetRepository.reorder(ids) }
    }

    fun setNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateNotification { it.copy(enabled = enabled) } }
    }

    fun setNotificationSkipZero(skipZero: Boolean) {
        viewModelScope.launch { settingsRepository.updateNotification { it.copy(skipZero = skipZero) } }
    }
}
