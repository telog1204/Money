package com.telog1204.kashikari.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.telog1204.kashikari.domain.RecordType

/** 記録（設計書 3章）。 */
@Entity(tableName = "records", indices = [Index("occurredAt")])
data class Record(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: RecordType,
    /** 金額（1以上の整数、円） */
    val amount: Long,
    /** メモ（空でもよい） */
    val memo: String = "",
    /** 計算式。演算子を含む式で入力したときだけ保存する（例：2380-450） */
    val formula: String? = null,
    /** 日時（エポックミリ秒） */
    val occurredAt: Long,
)
