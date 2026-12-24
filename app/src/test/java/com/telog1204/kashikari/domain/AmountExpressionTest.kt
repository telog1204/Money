package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AmountExpressionTest {
    private fun valid(amount: Long, formula: String?) = EvalResult.Valid(amount, formula)
    private fun invalid(reason: String) = EvalResult.Invalid(reason)
    private fun eval(s: String) = AmountExpression.evaluate(s)

    @Test
    fun empty() {
        assertEquals(EvalResult.Empty, eval(""))
        assertEquals(EvalResult.Empty, eval("  "))
    }

    @Test
    fun plainNumberIsNotSavedAsFormula() {
        assertEquals(valid(1930, null), eval("1930"))
        assertEquals(valid(1930, null), eval("1,930"))
    }

    @Test
    fun simpleOperations() {
        assertEquals(valid(1930, "2380-450"), eval("2380-450"))
        assertEquals(valid(500, "200+300"), eval("200+300"))
        assertEquals(valid(1200, "400*3"), eval("400*3"))
        assertEquals(valid(250, "1000/4"), eval("1000/4"))
    }

    @Test
    fun displaySymbolsAreAccepted() {
        assertEquals(valid(1930, "2380-450"), eval("2380−450"))
        assertEquals(valid(1200, "400*3"), eval("400×3"))
        assertEquals(valid(250, "1000/4"), eval("1000÷4"))
    }

    @Test
    fun multiplicationAndDivisionFirst() {
        assertEquals(valid(1400, "200+400*3"), eval("200+400*3"))
        assertEquals(valid(950, "1000-100/2"), eval("1000-100/2"))
        assertEquals(valid(70, "100-10*6/2"), eval("100-10*6/2"))
    }

    @Test
    fun roundingOnlyAtTheEnd() {
        assertEquals(valid(1000, "1000/3*3"), eval("1000/3*3"))
        assertEquals(valid(333, "1000/3"), eval("1000/3"))
        assertEquals(valid(667, "2000/3"), eval("2000/3"))
        // 0.5 は切り上げ
        assertEquals(valid(2, "3/2"), eval("3/2"))
        assertEquals(valid(1, "1/2"), eval("1/2"))
        // 0.333... + 0.333... + 0.333... = 1（途中で丸めると 0 になる）
        assertEquals(valid(1, "1/3+1/3+1/3"), eval("1/3+1/3+1/3"))
    }

    @Test
    fun incompleteExpression() {
        assertEquals(invalid(AmountExpression.REASON_INCOMPLETE), eval("100+"))
        assertEquals(invalid(AmountExpression.REASON_INCOMPLETE), eval("100*"))
    }

    @Test
    fun malformedExpression() {
        assertEquals(invalid(AmountExpression.REASON_INVALID), eval("+100"))
        assertEquals(invalid(AmountExpression.REASON_INVALID), eval("100+*3"))
        assertEquals(invalid(AmountExpression.REASON_INVALID), eval("10a"))
    }

    @Test
    fun divisionByZero() {
        assertEquals(invalid(AmountExpression.REASON_DIVIDE_BY_ZERO), eval("100/0"))
        assertEquals(invalid(AmountExpression.REASON_DIVIDE_BY_ZERO), eval("100/00"))
    }

    @Test
    fun notPositive() {
        assertEquals(invalid(AmountExpression.REASON_NOT_POSITIVE), eval("0"))
        assertEquals(invalid(AmountExpression.REASON_NOT_POSITIVE), eval("100-100"))
        assertEquals(invalid(AmountExpression.REASON_NOT_POSITIVE), eval("100-200"))
        // 0.4 は四捨五入で 0 円
        assertEquals(invalid(AmountExpression.REASON_NOT_POSITIVE), eval("2/5"))
    }

    @Test
    fun tooLarge() {
        assertEquals(valid(Long.MAX_VALUE, null), eval(Long.MAX_VALUE.toString()))
        assertEquals(invalid(AmountExpression.REASON_TOO_LARGE), eval("9223372036854775808"))
        assertEquals(invalid(AmountExpression.REASON_TOO_LARGE), eval("9223372036854775807+1"))
        // 途中の値が大きくても、結果が範囲内なら保存できる
        assertEquals(
            valid(10, "99999999999999999999*10/99999999999999999999"),
            eval("99999999999999999999*10/99999999999999999999"),
        )
    }

    @Test
    fun toDisplay() {
        assertEquals("2380−450", AmountExpression.toDisplay("2380-450"))
        assertEquals("10×3÷2+1", AmountExpression.toDisplay("10*3/2+1"))
    }
}
