package com.telog1204.kashikari.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.domain.AmountExpression
import com.telog1204.kashikari.domain.AmountKeypad
import com.telog1204.kashikari.domain.EvalResult
import com.telog1204.kashikari.ui.theme.AppColors
import kotlinx.coroutines.launch

/**
 * 「金額を毎回入力する」ボタンを押したときに開く、金額だけを入力するボトムシート（設計書 6章）。
 * 見出しにボタンの名前と種類を出し、計算用キーボードを使う。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmountSheet(
    preset: Preset,
    onDismiss: () -> Unit,
    onSave: (EvalResult.Valid) -> Unit,
) {
    var amount by rememberSaveable(preset.id) { mutableStateOf("") }
    val evaluation = remember(amount) { AmountExpression.evaluate(amount) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppColors.current.screenBackground,
        // 固定の背景色はテーマの配色に含まれず文字色が決まらないため、明示する
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PresetIconBadge(color = preset.color, icon = preset.icon)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = preset.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${preset.type.symbol()} ${preset.type.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = preset.type.contentColor(),
                    )
                }
                Button(
                    onClick = {
                        val valid = evaluation as? EvalResult.Valid ?: return@Button
                        onSave(valid)
                        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                    },
                    enabled = evaluation is EvalResult.Valid,
                ) {
                    Text("保存")
                }
            }
            Column(
                // 式が長くて欄が伸びても計算用キーボードが画面の外に出ないよう、残りの高さの中でスクロールさせる
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AmountField(
                    display = AmountExpression.toDisplay(amount),
                    active = true,
                    onClick = {},
                )
                ResultLine(evaluation)
            }
            CalculatorKeypad(onKey = { amount = AmountKeypad.press(amount, it) })
        }
    }
}
