package com.telog1204.kashikari.domain

import java.math.BigInteger
import java.util.Locale

/** 金額の表示用の書式。 */
object MoneyFormat {
    /** 表示用のマイナス記号（U+2212） */
    const val MINUS_SIGN = "−"

    /** 3桁ごとにカンマを入れる（符号なし）。例：1,930円 */
    fun plain(amount: Long): String = plain(BigInteger.valueOf(amount))

    fun plain(amount: BigInteger): String = "${group(amount.abs())}円"

    /** 符号付きの金額。例：+3,200円 / −1,500円 / 0円 */
    fun signed(amount: Long): String = signed(BigInteger.valueOf(amount))

    fun signed(amount: BigInteger): String = when (amount.signum()) {
        1 -> "+${group(amount)}円"
        -1 -> "$MINUS_SIGN${group(amount.negate())}円"
        else -> "0円"
    }

    private fun group(value: BigInteger): String = String.format(Locale.US, "%,d", value)
}
