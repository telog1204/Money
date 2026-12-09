package com.telog1204.kashikari.domain

/** 計算用キーボードのキー（設計書 5.1）。 */
sealed interface KeypadKey {
    data class Digit(val value: Char) : KeypadKey
    data object DoubleZero : KeypadKey
    data class Operator(val symbol: Char) : KeypadKey
    data object Backspace : KeypadKey
    data object Clear : KeypadKey
}

/**
 * 計算用キーボードを押したときの、金額欄の文字列（保存用の ASCII の式）の変化。
 *
 * 意味のない式ができないよう、次のように扱う。
 * - 先頭では演算子を押せない。演算子を続けて押したら、あとから押したほうに置き換える。
 * - 数の先頭が「0」のときに数字を押したら、その「0」を置き換える（0 → 5、10+0 → 10+5）。
 * - 「00」は、数の途中でだけ「00」になる。数の先頭では「0」1つになる。
 */
object AmountKeypad {
    fun press(current: String, key: KeypadKey): String = when (key) {
        is KeypadKey.Digit -> appendDigits(current, key.value.toString())
        KeypadKey.DoubleZero -> appendDigits(current, "00")
        is KeypadKey.Operator -> when {
            current.isEmpty() -> current
            AmountExpression.isOperator(current.last()) -> current.dropLast(1) + key.symbol
            else -> current + key.symbol
        }

        KeypadKey.Backspace -> current.dropLast(1)
        KeypadKey.Clear -> ""
    }

    private fun appendDigits(current: String, digits: String): String {
        val lastNumber = current.takeLastWhile { it in '0'..'9' }
        val head = current.dropLast(lastNumber.length)
        return when {
            // 数の先頭：「00」は「0」1つにする
            lastNumber.isEmpty() -> head + if (digits == "00") "0" else digits
            // 「0」だけの数：0 は増やさず、それ以外の数字で置き換える
            lastNumber == "0" -> if (digits.all { it == '0' }) current else head + digits
            else -> current + digits
        }
    }
}
