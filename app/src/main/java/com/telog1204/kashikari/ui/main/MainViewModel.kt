package com.telog1204.kashikari.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.data.PresetRecorder
import com.telog1204.kashikari.data.PresetRepository
import com.telog1204.kashikari.data.Record
import com.telog1204.kashikari.data.RecordRepository
import com.telog1204.kashikari.domain.EvalResult
import com.telog1204.kashikari.domain.HistoryFormat
import com.telog1204.kashikari.domain.PresetFormat
import com.telog1204.kashikari.domain.RecordType
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigInteger
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** 履歴の1件 */
data class HistoryItem(
    val id: Long,
    val type: RecordType,
    val title: String,
    val detail: String,
    val amountText: String,
)

/** 履歴の1日分 */
data class HistoryDay(
    val date: LocalDate,
    val header: String,
    val items: List<HistoryItem>,
)

/** 決まった金額のボタンで記録したあとに、画面で行うこと（タイマーと表示） */
sealed interface PresetEvent {
    val timerName: String
    val timerMinutes: Int?

    /** 金額が決まっているボタン：取り消しの表示を出す */
    data class RecordedFixed(
        val recordId: Long,
        val message: String,
        override val timerName: String,
        override val timerMinutes: Int?,
    ) : PresetEvent

    /** 「金額を毎回入力する」ボタン：自分で保存しているので取り消しの表示は出さない */
    data class RecordedWithAmount(
        override val timerName: String,
        override val timerMinutes: Int?,
    ) : PresetEvent
}

class MainViewModel(
    recordRepository: RecordRepository,
    presetRepository: PresetRepository,
    private val recorder: PresetRecorder,
) : ViewModel() {
    /** 読み込み中は null */
    val balance: StateFlow<BigInteger?> = recordRepository.balance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** 読み込み中は null */
    val history: StateFlow<List<HistoryDay>?> = recordRepository.records
        .map { toHistory(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val presets: StateFlow<List<Preset>> = presetRepository.presets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val eventChannel = Channel<PresetEvent>(Channel.BUFFERED)
    val events: Flow<PresetEvent> = eventChannel.receiveAsFlow()

    /** 金額が決まっているボタンを押した */
    fun recordFixed(preset: Preset) {
        viewModelScope.launch {
            val id = recorder.recordFixed(preset) ?: return@launch
            val amount = preset.amount ?: return@launch
            eventChannel.send(
                PresetEvent.RecordedFixed(
                    recordId = id,
                    message = PresetFormat.recordedMessage(preset.name, amount),
                    timerName = preset.name,
                    timerMinutes = preset.timerMinutes,
                ),
            )
        }
    }

    /** 「金額を毎回入力する」ボタンで、金額を入力して保存した */
    fun recordWithAmount(preset: Preset, result: EvalResult.Valid) {
        viewModelScope.launch {
            recorder.recordWithAmount(preset, result.amount, result.formula)
            eventChannel.send(PresetEvent.RecordedWithAmount(preset.name, preset.timerMinutes))
        }
    }

    fun undo(recordId: Long) {
        viewModelScope.launch { recorder.undo(recordId) }
    }

    private fun toHistory(records: List<Record>): List<HistoryDay> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        // records は新しい順に並んでいるので、groupBy の順（最初に現れた順）もそのまま新しい順になる
        return records
            .groupBy { Instant.ofEpochMilli(it.occurredAt).atZone(zone).toLocalDate() }
            .map { (date, list) ->
                HistoryDay(
                    date = date,
                    header = HistoryFormat.dateHeader(date, today),
                    items = list.map { r ->
                        HistoryItem(
                            id = r.id,
                            type = r.type,
                            title = HistoryFormat.title(r.type, r.memo),
                            detail = HistoryFormat.detail(r.type, r.formula),
                            amountText = HistoryFormat.signedAmount(r.type, r.amount),
                        )
                    },
                )
            }
    }
}
