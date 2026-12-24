package com.telog1204.kashikari.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.telog1204.kashikari.R
import com.telog1204.kashikari.domain.AmountExpression
import com.telog1204.kashikari.domain.KeypadKey
import com.telog1204.kashikari.ui.theme.AppColors

private data class KeySpec(
    val key: KeypadKey,
    val label: String,
    val description: String,
    val isSymbol: Boolean = false,
)

private fun digit(c: Char) = KeySpec(KeypadKey.Digit(c), c.toString(), c.toString())

private fun op(symbol: Char, label: String, description: String) =
    KeySpec(KeypadKey.Operator(symbol), label, description, isSymbol = true)

/** 設計書 5.1 のキーの並び（4列×4行） */
private val KeyRows: List<List<KeySpec>> = listOf(
    listOf(digit('7'), digit('8'), digit('9'), op(AmountExpression.DIVIDE, "÷", "わる")),
    listOf(digit('4'), digit('5'), digit('6'), op(AmountExpression.TIMES, "×", "かける")),
    listOf(digit('1'), digit('2'), digit('3'), op(AmountExpression.MINUS, "−", "ひく")),
    listOf(
        KeySpec(KeypadKey.DoubleZero, "00", "ゼロゼロ"),
        digit('0'),
        KeySpec(KeypadKey.Backspace, "", "1文字消す。長押しで全部消す", isSymbol = true),
        op(AmountExpression.PLUS, "+", "たす"),
    ),
)

/** アプリ独自の計算用キーボード。⌫は1文字消し、長押しで全部消す。 */
@Composable
fun CalculatorKeypad(onKey: (KeypadKey) -> Unit, modifier: Modifier = Modifier) {
    val colors = AppColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.keypadBackground)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KeyRows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { spec ->
                    KeypadButton(spec = spec, onKey = onKey, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KeypadButton(spec: KeySpec, onKey: (KeypadKey) -> Unit, modifier: Modifier = Modifier) {
    val colors = AppColors.current
    val haptic = LocalHapticFeedback.current
    val isBackspace = spec.key == KeypadKey.Backspace
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (spec.isSymbol) colors.keySymbol else colors.keyDigit)
            .combinedClickable(
                role = Role.Button,
                onLongClick = if (isBackspace) {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onKey(KeypadKey.Clear)
                    }
                } else {
                    null
                },
                onClick = { onKey(spec.key) },
            )
            .semantics { contentDescription = spec.description },
        contentAlignment = Alignment.Center,
    ) {
        if (isBackspace) {
            Icon(painterResource(R.drawable.ic_backspace), contentDescription = null)
        } else {
            Text(
                text = spec.label,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = if (spec.isSymbol) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}
