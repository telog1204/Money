package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AmountKeypadTest {
    private fun type(vararg keys: KeypadKey): String =
        keys.fold("") { acc, key -> AmountKeypad.press(acc, key) }

    private fun d(c: Char) = KeypadKey.Digit(c)
    private val plus = KeypadKey.Operator(AmountExpression.PLUS)
    private val minus = KeypadKey.Operator(AmountExpression.MINUS)
    private val times = KeypadKey.Operator(AmountExpression.TIMES)

    @Test
    fun digits() {
        assertEquals("1930", type(d('1'), d('9'), d('3'), d('0')))
    }

    @Test
    fun operatorCannotComeFirst() {
        assertEquals("", type(plus))
        assertEquals("5", type(minus, d('5')))
    }

    @Test
    fun consecutiveOperatorsAreReplaced() {
        assertEquals("10*", type(d('1'), d('0'), plus, times))
        assertEquals("10-3", type(d('1'), d('0'), plus, minus, d('3')))
    }

    @Test
    fun leadingZeroIsReplaced() {
        assertEquals("5", type(d('0'), d('5')))
        assertEquals("10+5", type(d('1'), d('0'), plus, d('0'), d('5')))
        assertEquals("0", type(d('0'), d('0')))
    }

    @Test
    fun doubleZero() {
        assertEquals("400", type(d('4'), KeypadKey.DoubleZero))
        assertEquals("0", type(KeypadKey.DoubleZero))
        assertEquals("0", type(KeypadKey.DoubleZero, KeypadKey.DoubleZero))
        assertEquals("3+0", type(d('3'), plus, KeypadKey.DoubleZero))
        assertEquals("7", type(KeypadKey.DoubleZero, d('7')))
        assertEquals("1000", type(d('1'), KeypadKey.DoubleZero, d('0')))
    }

    @Test
    fun backspaceAndClear() {
        assertEquals("12", type(d('1'), d('2'), d('3'), KeypadKey.Backspace))
        assertEquals("", type(KeypadKey.Backspace))
        assertEquals("", type(d('1'), plus, d('2'), KeypadKey.Clear))
    }
}
