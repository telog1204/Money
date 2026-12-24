package com.telog1204.kashikari.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.telog1204.kashikari.domain.PresetColor
import com.telog1204.kashikari.domain.PresetIcon
import com.telog1204.kashikari.domain.RecordType

/** 決まった金額のボタン（設計書 3章）。 */
@Entity(tableName = "presets")
data class Preset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** ボタンに表示し、記録のメモにもなる */
    val name: String,
    val type: RecordType,
    /** 金額。「金額を毎回入力する」なら null */
    val amount: Long?,
    val askAmountEachTime: Boolean,
    val color: PresetColor,
    val icon: PresetIcon,
    /** タイマーの分数。タイマーを使わないなら null */
    val timerMinutes: Int?,
    val sortOrder: Int,
)
