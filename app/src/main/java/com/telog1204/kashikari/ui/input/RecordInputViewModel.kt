package com.telog1204.kashikari.ui.input

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.telog1204.kashikari.data.Record
import com.telog1204.kashikari.data.RecordRepository
import com.telog1204.kashikari.domain.AmountExpression
import com.telog1204.kashikari.domain.AmountKeypad
import com.telog1204.kashikari.domain.EvalResult
import com.telog1204.kashikari.domain.KeypadKey
import com.telog1204.kashikari.domain.MemoStat
import com.telog1204.kashikari.domain.RecordType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 入力画面の状態。画面の回転やアプリの裏回りで消えないよう、SavedStateHandle にも残す。
 * 種類の初期値は、画面を開くときの Intent の extra（KEY_TYPE）で渡せる。
 */
class RecordInputViewModel(
    private val state: SavedStateHandle,
    private val repository: RecordRepository,
) : ViewModel() {

    var type by mutableStateOf(
        state.get<String>(KEY_TYPE)?.let { name -> RecordType.entries.firstOrNull { it.name == name } }
            ?: RecordType.LEND,
    )
        private set

    /** 金額欄の式（保存用の ASCII） */
    var amount by mutableStateOf(state.get<String>(KEY_AMOUNT) ?: "")
        private set

    var memo by mutableStateOf(state.get<String>(KEY_MEMO) ?: "")
        private set

    private var saving = false

    val memoStats: StateFlow<List<MemoStat>> = repository.memoStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectType(value: RecordType) {
        type = value
        state[KEY_TYPE] = value.name
    }

    fun press(key: KeypadKey) {
        amount = AmountKeypad.press(amount, key)
        state[KEY_AMOUNT] = amount
    }

    fun updateMemo(value: String) {
        memo = value
        state[KEY_MEMO] = value
    }

    /** 保存できるときだけ記録し、終わったら onSaved を呼ぶ。 */
    fun save(onSaved: () -> Unit) {
        val result = AmountExpression.evaluate(amount) as? EvalResult.Valid ?: return
        if (saving) return
        saving = true
        viewModelScope.launch {
            repository.add(
                Record(
                    type = type,
                    amount = result.amount,
                    memo = memo.trim(),
                    formula = result.formula,
                    occurredAt = System.currentTimeMillis(),
                ),
            )
            onSaved()
        }
    }

    companion object {
        const val KEY_TYPE = "type"
        private const val KEY_AMOUNT = "amount"
        private const val KEY_MEMO = "memo"
    }
}
