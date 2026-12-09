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
import com.telog1204.kashikari.domain.RecordDateTime
import com.telog1204.kashikari.domain.RecordType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

/**
 * 入力画面・記録の編集画面の状態。画面の回転やアプリの裏回りで消えないよう、SavedStateHandle にも残す。
 *
 * Intent の extra で次を渡せる。
 * - KEY_TYPE：新しく記録するときの種類の初期値
 * - KEY_RECORD_ID：編集する記録の id（渡したときは記録の編集画面になる）
 */
class RecordInputViewModel(
    private val state: SavedStateHandle,
    private val repository: RecordRepository,
) : ViewModel() {

    /** 編集する記録の id。新しく記録するときは null */
    val recordId: Long? = state.get<Long>(KEY_RECORD_ID)?.takeIf { it > 0 }
    val isEdit: Boolean get() = recordId != null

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

    /** 日時（編集のときだけ使う） */
    var occurredAt by mutableStateOf(state.get<Long>(KEY_OCCURRED_AT) ?: System.currentTimeMillis())
        private set

    /** 編集する記録を読み込み終えたか。新しく記録するときは最初から true */
    var loaded by mutableStateOf(!isEdit || state.get<Boolean>(KEY_LOADED) == true)
        private set

    /** 編集する記録が見つからなかった（ほかで削除された） */
    var missing by mutableStateOf(false)
        private set

    private var busy = false

    val memoStats: StateFlow<List<MemoStat>> = repository.memoStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        val id = recordId
        if (id != null && !loaded) {
            viewModelScope.launch {
                val record = repository.find(id)
                if (record == null) {
                    missing = true
                } else {
                    selectType(record.type)
                    applyAmount(record.formula ?: record.amount.toString())
                    updateMemo(record.memo)
                    applyOccurredAt(record.occurredAt)
                    loaded = true
                    state[KEY_LOADED] = true
                }
            }
        }
    }

    fun selectType(value: RecordType) {
        type = value
        state[KEY_TYPE] = value.name
    }

    fun press(key: KeypadKey) = applyAmount(AmountKeypad.press(amount, key))

    private fun applyAmount(value: String) {
        amount = value
        state[KEY_AMOUNT] = value
    }

    fun updateMemo(value: String) {
        memo = value
        state[KEY_MEMO] = value
    }

    private fun applyOccurredAt(value: Long) {
        occurredAt = value
        state[KEY_OCCURRED_AT] = value
    }

    fun changeDate(date: LocalDate) =
        applyOccurredAt(RecordDateTime.withDate(occurredAt, date, ZoneId.systemDefault()))

    fun changeTime(hour: Int, minute: Int) =
        applyOccurredAt(RecordDateTime.withTime(occurredAt, hour, minute, ZoneId.systemDefault()))

    /** 保存できるときだけ記録（編集なら上書き）し、終わったら onDone を呼ぶ。 */
    fun save(onDone: () -> Unit) {
        val result = AmountExpression.evaluate(amount) as? EvalResult.Valid ?: return
        if (!loaded || busy) return
        busy = true
        viewModelScope.launch {
            val record = Record(
                id = recordId ?: 0,
                type = type,
                amount = result.amount,
                memo = memo.trim(),
                formula = result.formula,
                // 新しく記録するときは、保存した日時を自動で入れる
                occurredAt = if (isEdit) occurredAt else System.currentTimeMillis(),
            )
            if (isEdit) repository.update(record) else repository.add(record)
            onDone()
        }
    }

    /** 編集中の記録を削除し、終わったら onDone を呼ぶ。 */
    fun delete(onDone: () -> Unit) {
        val id = recordId ?: return
        if (busy) return
        busy = true
        viewModelScope.launch {
            repository.delete(id)
            onDone()
        }
    }

    companion object {
        const val KEY_TYPE = "type"
        const val KEY_RECORD_ID = "recordId"
        private const val KEY_AMOUNT = "amount"
        private const val KEY_MEMO = "memo"
        private const val KEY_OCCURRED_AT = "occurredAt"
        private const val KEY_LOADED = "loaded"
    }
}
