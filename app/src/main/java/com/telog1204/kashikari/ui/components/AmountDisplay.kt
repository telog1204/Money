package com.telog1204.kashikari.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.telog1204.kashikari.domain.EvalResult
import com.telog1204.kashikari.domain.MoneyFormat

/**
 * 金額欄。タップすると計算用キーボードを出す（Android 標準のキーボードは出さない）。
 * 長い式は折り返し、欄を下に伸ばして全部見せる。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AmountField(
    display: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String = "金額",
) {
    val shape = RoundedCornerShape(4.dp)
    val highlighted = active && enabled
    val borderColor = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

    // 式が長くて欄が画面に入りきらないときは、入力中の数字（式の終わり）が見える位置まで送る
    val requester = remember { BringIntoViewRequester() }
    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
    LaunchedEffect(highlighted, textLayout) {
        val layout = textLayout
        if (highlighted && layout != null) {
            requester.bringIntoView(layout.getCursorRect(layout.layoutInput.text.length))
        }
    }

    Column(
        modifier = modifier.alpha(if (enabled) 1f else 0.38f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clip(shape)
                .border(if (highlighted) 2.dp else 1.dp, borderColor, shape)
                .clickable(
                    enabled = enabled,
                    onClickLabel = "計算用キーボードを開く",
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                text = display,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.End,
                onTextLayout = { textLayout = it },
                modifier = Modifier.bringIntoViewRequester(requester),
            )
        }
    }
}

/** 計算結果。空なら何も出さず、保存できないときは理由を出す。 */
@Composable
fun ResultLine(evaluation: EvalResult, modifier: Modifier = Modifier) {
    val (text, color) = when (evaluation) {
        EvalResult.Empty -> "" to MaterialTheme.colorScheme.onSurfaceVariant
        is EvalResult.Valid -> "= ${MoneyFormat.plain(evaluation.amount)}" to MaterialTheme.colorScheme.onSurface
        is EvalResult.Invalid -> evaluation.reason to MaterialTheme.colorScheme.error
    }
    Text(
        text = text,
        color = color,
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.End,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 24.dp),
    )
}
