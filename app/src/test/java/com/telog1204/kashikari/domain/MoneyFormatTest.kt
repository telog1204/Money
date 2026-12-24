package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatTest {
    @Test
    fun signed() {
        assertEquals("+3,200円", MoneyFormat.signed(3200))
        assertEquals("−1,500円", MoneyFormat.signed(-1500))
        assertEquals("0円", MoneyFormat.signed(0))
        assertEquals("+1円", MoneyFormat.signed(1))
        assertEquals("+1,234,567円", MoneyFormat.signed(1234567))
    }

    @Test
    fun plain() {
        assertEquals("1,930円", MoneyFormat.plain(1930))
        assertEquals("400円", MoneyFormat.plain(400))
    }
}
