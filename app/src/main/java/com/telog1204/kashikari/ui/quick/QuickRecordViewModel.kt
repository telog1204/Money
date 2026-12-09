package com.telog1204.kashikari.ui.quick

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.telog1204.kashikari.TimerLauncher
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.data.PresetRecorder
import com.telog1204.kashikari.data.PresetRepository
import com.telog1204.kashikari.domain.EvalResult
import com.telog1204.kashikari.domain.PresetFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

sealed interface QuickState {
    data object Loading : QuickState

    /** ボタンが見つからない、またはもう処理を終えた */
    data object Gone : QuickState

    /** 「金額を毎回入力する」ボタン：金額を入力中 */
    data class AskAmount(val preset: Preset) : QuickState

    /** 金額を入力して保存中 */
    data object Saving : QuickState

    /** 金額が決まっているボタン：記録した（取り消しの表示を出す） */
    data class Recorded(val recordId: Long, val message: String) : QuickState

    /** 「金額を毎回入力する」ボタン：保存した（取り消しの表示は出さない） */
    data object SavedWithAmount : QuickState
}

/**
 * ウィジェットやショートカットから決まった金額のボタンを押したときの処理（設計書 6章）。
 * 記録と取り消しは、画面を閉じても止まらないようアプリ全体のスコープで行う。
 */
class QuickRecordViewModel(
    private val state: SavedStateHandle,
    private val presets: PresetRepository,
    private val recorder: PresetRecorder,
    private val appScope: CoroutineScope,
) : ViewModel() {

    var uiState by mutableStateOf<QuickState>(QuickState.Loading)
        private set

    private var preset: Preset? = null
    private var timerResult: Boolean? = null

    init {
        val id = state.get<Long>(KEY_PRESET_ID)
        // 画面が作り直されたときに、もう一度記録してしまわないようにする
        if (id == null || state.get<Boolean>(KEY_HANDLED) == true) {
            uiState = QuickState.Gone
        } else {
            state[KEY_HANDLED] = true
            viewModelScope.launch {
                val found = presets.find(id)
                preset = found
                uiState = when {
                    found == null -> QuickState.Gone
                    found.askAmountEachTime -> QuickState.AskAmount(found)
                    else -> {
                        val recordId = appScope.async { recorder.recordFixed(found) }.await()
                        val amount = found.amount
                        if (recordId == null || amount == null) {
                            QuickState.Gone
                        } else {
                            QuickState.Recorded(recordId, PresetFormat.recordedMessage(found.name, amount))
                        }
                    }
                }
            }
        }
    }

    fun saveWithAmount(target: Preset, result: EvalResult.Valid) {
        if (uiState !is QuickState.AskAmount) return
        uiState = QuickState.Saving
        viewModelScope.launch {
            appScope.async { recorder.recordWithAmount(target, result.amount, result.formula) }.await()
            uiState = QuickState.SavedWithAmount
        }
    }

    /** タイマーが設定されていれば1回だけ始める。始められなかったら false。 */
    fun startTimerOnce(context: Context): Boolean {
        timerResult?.let { return it }
        val p = preset
        val minutes = p?.timerMinutes
        val ok = if (p == null || minutes == null) true else TimerLauncher.start(context, p.name, minutes)
        timerResult = ok
        return ok
    }

    fun undo(recordId: Long) {
        appScope.launch { recorder.undo(recordId) }
    }

    companion object {
        const val KEY_PRESET_ID = "presetId"
        private const val KEY_HANDLED = "handled"
    }
}
