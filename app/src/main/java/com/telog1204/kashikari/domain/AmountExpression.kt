package com.telog1204.kashikari.domain

import java.math.BigInteger

/** 金額欄の入力を計算した結果。 */
sealed interface EvalResult {
    /** 何も入力されていない */
    data object Empty : EvalResult

    /**
     * 保存できる金額。
     * @property formula 演算子を含む式で入力したときだけ、保存用の式（例：2380-450）。それ以外は null。
     */
    data class Valid(val amount: Long, val formula: String?) : EvalResult

    /** 保存できない。reason は計算結果の欄に出す短い理由。 */
    data class Invalid(val reason: String) : EvalResult
}

/**
 * 金額欄の式（+ − × ÷）を計算する。
 *
 * - ×と÷を先に計算する、通常の計算順。
 * - 途中は端数のまま（分数で）正確に計算し、最後の結果だけ1円未満を四捨五入する。
 * - 保存用の式は ASCII の記号（+ - * /）で表す。表示用の記号（− × ÷）も入力として受け付ける。
 */
object AmountExpression {
    const val PLUS = '+'
    const val MINUS = '-'
    const val TIMES = '*'
    const val DIVIDE = '/'

    const val REASON_INCOMPLETE = "式が途中です"
    const val REASON_INVALID = "式が正しくありません"
    const val REASON_DIVIDE_BY_ZERO = "0で割っています"
    const val REASON_NOT_POSITIVE = "0円以下です"
    const val REASON_TOO_LARGE = "金額が大きすぎます"

    private val LONG_MAX: BigInteger = BigInteger.valueOf(Long.MAX_VALUE)
    private val TWO: BigInteger = BigInteger.valueOf(2)

    fun isOperator(c: Char): Boolean = c == PLUS || c == MINUS || c == TIMES || c == DIVIDE

    /** 表示用の記号（− × ÷）や全角の数字を、保存用の ASCII に直す。空白とカンマは取り除く。 */
    fun normalize(input: String): String = buildString {
        for (c in input) {
            when (c) {
                ' ', '　', ',' -> Unit
                '−', '－', '–' -> append(MINUS)
                '×', '＊' -> append(TIMES)
                '÷', '／' -> append(DIVIDE)
                '＋' -> append(PLUS)
                in '０'..'９' -> append('0' + (c - '０'))
                else -> append(c)
            }
        }
    }

    /** 保存用の式を、表示用の記号（− × ÷）に直す。例：2380-450 → 2380−450 */
    fun toDisplay(formula: String): String = buildString {
        for (c in formula) {
            when (c) {
                MINUS -> append('−')
                TIMES -> append('×')
                DIVIDE -> append('÷')
                else -> append(c)
            }
        }
    }

    fun evaluate(input: String): EvalResult {
        val expr = normalize(input)
        if (expr.isEmpty()) return EvalResult.Empty

        // 字句に分ける：数と演算子が交互に並ぶ
        val numbers = mutableListOf<BigInteger>()
        val operators = mutableListOf<Char>()
        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            when {
                c.isAsciiDigit() -> {
                    val start = i
                    while (i < expr.length && expr[i].isAsciiDigit()) i++
                    if (numbers.size != operators.size) return EvalResult.Invalid(REASON_INVALID)
                    numbers += BigInteger(expr.substring(start, i))
                }

                isOperator(c) -> {
                    if (numbers.size != operators.size + 1) return EvalResult.Invalid(REASON_INVALID)
                    operators += c
                    i++
                }

                else -> return EvalResult.Invalid(REASON_INVALID)
            }
        }
        if (numbers.size == operators.size) return EvalResult.Invalid(REASON_INCOMPLETE)

        // ×÷を先に計算して項をまとめ、最後に＋−で足し合わせる
        var sum = Fraction.ZERO
        var term = Fraction.of(numbers[0])
        var termSign = 1
        for (k in operators.indices) {
            val next = Fraction.of(numbers[k + 1])
            when (operators[k]) {
                TIMES -> term = term * next
                DIVIDE -> {
                    if (next.isZero()) return EvalResult.Invalid(REASON_DIVIDE_BY_ZERO)
                    term = term / next
                }

                PLUS, MINUS -> {
                    sum = if (termSign > 0) sum + term else sum - term
                    term = next
                    termSign = if (operators[k] == PLUS) 1 else -1
                }
            }
        }
        sum = if (termSign > 0) sum + term else sum - term

        if (sum.numerator.signum() <= 0) return EvalResult.Invalid(REASON_NOT_POSITIVE)
        // 正の数の四捨五入：floor((2n + d) / 2d)
        val rounded = (sum.numerator * TWO + sum.denominator) / (sum.denominator * TWO)
        if (rounded.signum() <= 0) return EvalResult.Invalid(REASON_NOT_POSITIVE)
        if (rounded > LONG_MAX) return EvalResult.Invalid(REASON_TOO_LARGE)

        val formula = if (operators.isEmpty()) null else expr
        return EvalResult.Valid(rounded.toLong(), formula)
    }

    private fun Char.isAsciiDigit(): Boolean = this in '0'..'9'

    /** 既約とは限らない分数。分母は常に正。 */
    private class Fraction(val numerator: BigInteger, val denominator: BigInteger) {
        fun isZero(): Boolean = numerator.signum() == 0

        operator fun plus(o: Fraction) =
            of(numerator * o.denominator + o.numerator * denominator, denominator * o.denominator)

        operator fun minus(o: Fraction) =
            of(numerator * o.denominator - o.numerator * denominator, denominator * o.denominator)

        operator fun times(o: Fraction) = of(numerator * o.numerator, denominator * o.denominator)

        operator fun div(o: Fraction) = of(numerator * o.denominator, denominator * o.numerator)

        companion object {
            val ZERO = Fraction(BigInteger.ZERO, BigInteger.ONE)

            fun of(n: BigInteger) = Fraction(n, BigInteger.ONE)

            fun of(n: BigInteger, d: BigInteger): Fraction {
                val sign = d.signum()
                val g = n.gcd(d).takeIf { it.signum() != 0 } ?: BigInteger.ONE
                val nn = n / g
                val dd = d / g
                return if (sign < 0) Fraction(nn.negate(), dd.negate()) else Fraction(nn, dd)
            }
        }
    }
}
