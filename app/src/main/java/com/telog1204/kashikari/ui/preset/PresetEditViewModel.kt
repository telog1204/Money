package com.telog1204.kashikari.ui.preset

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.data.PresetRepository
import com.telog1204.kashikari.domain.AmountExpression
import com.telog1204.kashikari.domain.AmountKeypad
import com.telog1204.kashikari.domain.EvalResult
import com.telog1204.kashikari.domain.KeypadKey
import com.telog1204.kashikari.domain.PresetColor
import com.telog1204.kashikari.domain.PresetIcon
import com.telog1204.kashikari.domain.PresetValidation
import com.telog1204.kashikari.domain.RecordType
import kotlinx.coroutines.launch

/** ボタンの追加・編集画面の状態（設計書 4.5）。画面の回転などで消えないよう SavedStateHandle にも残す。 */
class PresetEditViewModel(
    private val state: SavedStateHandle,
    private val repository: PresetRepository,
) : ViewModel() {

    /** 編集するボタンの id。新しく作るときは null */
    val presetId: Long? = state.get<Long>(KEY_PRESET_ID)?.takeIf { it > 0 }
    val isEdit: Boolean get() = presetId != null

    var name by mutableStateOf(state.get<String>(KEY_NAME) ?: "")
        private set
    var type by mutableStateOf(enumOrDefault(state.get<String>(KEY_TYPE), RecordType.LEND))
        private set
    var amount by mutableStateOf(state.get<String>(KEY_AMOUNT) ?: "")
        private set
    var askAmountEachTime by mutableStateOf(state.get<Boolean>(KEY_ASK) ?: false)
        private set
    var color by mutableStateOf(enumOrDefault(state.get<String>(KEY_COLOR), PresetColor.BLUE))
        private set
    var icon by mutableStateOf(enumOrDefault(state.get<String>(KEY_ICON), PresetIcon.STAR))
        private set
    var timerEnabled by mutableStateOf(state.get<Boolean>(KEY_TIMER_ENABLED) ?: false)
        private set
    var timerMinutes by mutableStateOf(state.get<String>(KEY_TIMER_MINUTES) ?: "")
        private set

    /** 並び順（編集のときは元の値を保つ） */
    private var sortOrder: Int = state.get<Int>(KEY_SORT_ORDER) ?: 0

    var loaded by mutableStateOf(!isEdit || state.get<Boolean>(KEY_LOADED) == true)
        private set
    var missing by mutableStateOf(false)
        private set

    private var busy = false

    val canSave: Boolean
        get() = loaded && PresetValidation.canSave(name, askAmountEachTime, amount, timerEnabled, timerMinutes)

    init {
        val id = presetId
        if (id != null && !loaded) {
            viewModelScope.launch {
                val preset = repository.find(id)
                if (preset == null) {
                    missing = true
                } else {
                    updateName(preset.name)
                    selectType(preset.type)
                    applyAmount(preset.amount?.toString() ?: "")
                    applyAsk(preset.askAmountEachTime)
                    selectColor(preset.color)
                    selectIcon(preset.icon)
                    applyTimerEnabled(preset.timerMinutes != null)
                    applyTimerMinutes(preset.timerMinutes?.toString() ?: "")
                    sortOrder = preset.sortOrder
                    state[KEY_SORT_ORDER] = preset.sortOrder
                    loaded = true
                    state[KEY_LOADED] = true
                }
            }
        }
    }

    fun updateName(value: String) {
        name = value
        state[KEY_NAME] = value
    }

    fun selectType(value: RecordType) {
        type = value
        state[KEY_TYPE] = value.name
    }

    fun press(key: KeypadKey) {
        if (!askAmountEachTime) applyAmount(AmountKeypad.press(amount, key))
    }

    private fun applyAmount(value: String) {
        amount = value
        state[KEY_AMOUNT] = value
    }

    /** チェックを入れると金額欄は空にする */
    fun changeAskAmountEachTime(value: Boolean) {
        applyAsk(value)
        if (value) applyAmount("")
    }

    private fun applyAsk(value: Boolean) {
        askAmountEachTime = value
        state[KEY_ASK] = value
    }

    fun selectColor(value: PresetColor) {
        color = value
        state[KEY_COLOR] = value.name
    }

    fun selectIcon(value: PresetIcon) {
        icon = value
        state[KEY_ICON] = value.name
    }

    fun changeTimerEnabled(value: Boolean) = applyTimerEnabled(value)

    private fun applyTimerEnabled(value: Boolean) {
        timerEnabled = value
        state[KEY_TIMER_ENABLED] = value
    }

    fun changeTimerMinutes(value: String) = applyTimerMinutes(PresetValidation.sanitizeTimerInput(value))

    private fun applyTimerMinutes(value: String) {
        timerMinutes = value
        state[KEY_TIMER_MINUTES] = value
    }

    fun save(onDone: () -> Unit) {
        if (!canSave || busy) return
        val fixedAmount = if (askAmountEachTime) {
            null
        } else {
            (AmountExpression.evaluate(amount) as? EvalResult.Valid)?.amount ?: return
        }
        busy = true
        val preset = Preset(
            id = presetId ?: 0,
            name = name.trim(),
            type = type,
            amount = fixedAmount,
            askAmountEachTime = askAmountEachTime,
            color = color,
            icon = icon,
            timerMinutes = if (timerEnabled) PresetValidation.parseTimerMinutes(timerMinutes) else null,
            sortOrder = sortOrder,
        )
        viewModelScope.launch {
            if (isEdit) repository.update(preset) else repository.add(preset)
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        val id = presetId ?: return
        if (busy) return
        busy = true
        viewModelScope.launch {
            repository.delete(id)
            onDone()
        }
    }

    companion object {
        const val KEY_PRESET_ID = "presetId"
        private const val KEY_NAME = "name"
        private const val KEY_TYPE = "type"
        private const val KEY_AMOUNT = "amount"
        private const val KEY_ASK = "ask"
        private const val KEY_COLOR = "color"
        private const val KEY_ICON = "icon"
        private const val KEY_TIMER_ENABLED = "timerEnabled"
        private const val KEY_TIMER_MINUTES = "timerMinutes"
        private const val KEY_SORT_ORDER = "sortOrder"
        private const val KEY_LOADED = "loaded"
    }
}

private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == name } ?: default
