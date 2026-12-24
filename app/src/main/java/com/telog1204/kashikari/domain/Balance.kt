package com.telog1204.kashikari.domain

import java.math.BigInteger

/**
 * 残り ＝「貸した」の合計 −「借りた」の合計。
 * 金額に上限を設けていないため、合計は BigInteger で計算してあふれを防ぐ。
 */
object Balance {
    fun calculate(entries: Iterable<Pair<RecordType, Long>>): BigInteger =
        entries.fold(BigInteger.ZERO) { total, (type, amount) ->
            val value = BigInteger.valueOf(amount)
            if (type.sign > 0) total + value else total - value
        }
}
