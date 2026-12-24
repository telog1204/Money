package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigInteger

class BalanceTest {
    @Test
    fun noRecordsIsZero() {
        assertEquals(BigInteger.ZERO, Balance.calculate(emptyList()))
    }

    @Test
    fun lendMinusBorrow() {
        val entries = listOf(
            RecordType.LEND to 3000L,
            RecordType.BORROW to 1500L,
            RecordType.LEND to 400L,
        )
        assertEquals(BigInteger.valueOf(1900), Balance.calculate(entries))
    }

    @Test
    fun canBeNegative() {
        val entries = listOf(RecordType.LEND to 500L, RecordType.BORROW to 2000L)
        assertEquals(BigInteger.valueOf(-1500), Balance.calculate(entries))
    }

    @Test
    fun doesNotOverflow() {
        val entries = listOf(RecordType.LEND to Long.MAX_VALUE, RecordType.LEND to Long.MAX_VALUE)
        assertEquals(BigInteger.valueOf(Long.MAX_VALUE).shiftLeft(1), Balance.calculate(entries))
    }
}
