package com.telog1204.kashikari.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.data.PresetRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val presetRepository: PresetRepository) : ViewModel() {
    /** 読み込み中は null */
    val presets: StateFlow<List<Preset>?> = presetRepository.presets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun reorder(ids: List<Long>) {
        viewModelScope.launch { presetRepository.reorder(ids) }
    }
}
