package com.telog1204.kashikari.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.telog1204.kashikari.data.Record
import com.telog1204.kashikari.data.RecordRepository
import com.telog1204.kashikari.domain.HistoryFormat
import com.telog1204.kashikari.domain.RecordType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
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

class MainViewModel(repository: RecordRepository) : ViewModel() {
    val balance: StateFlow<BigInteger> = repository.balance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BigInteger.ZERO)

    /** 読み込み中は null */
    val history: StateFlow<List<HistoryDay>?> = repository.records
        .map { toHistory(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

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
