package com.telog1204.kashikari.domain

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** 履歴の表示用の書式。 */
object HistoryFormat {
    /** 日付の見出し。例：12月9日（水）。今年以外は年も付ける：2025年12月9日（火） */
    fun dateHeader(date: LocalDate, today: LocalDate): String {
        val weekday = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.JAPANESE)
        val monthDay = "${date.monthValue}月${date.dayOfMonth}日（$weekday）"
        return if (date.year == today.year) monthDay else "${date.year}年$monthDay"
    }

    /** 履歴の2行目。例：貸した ・ 2380−450 */
    fun detail(type: RecordType, formula: String?): String =
        if (formula.isNullOrEmpty()) type.label else "${type.label} ・ ${AmountExpression.toDisplay(formula)}"

    /** 履歴の1行目。メモが空なら種類名。 */
    fun title(type: RecordType, memo: String): String = memo.ifBlank { type.label }

    /** 種類の向きを付けた金額。例：+400円 / −1,500円 */
    fun signedAmount(type: RecordType, amount: Long): String =
        if (type.sign > 0) MoneyFormat.signed(amount) else MoneyFormat.signed(-amount)
}
