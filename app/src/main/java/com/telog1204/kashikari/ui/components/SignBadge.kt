package com.telog1204.kashikari.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.telog1204.kashikari.domain.MoneyFormat
import com.telog1204.kashikari.domain.RecordType
import com.telog1204.kashikari.ui.theme.AppColors

/** 種類の記号（+ / −） */
fun RecordType.symbol(): String = if (sign > 0) "+" else MoneyFormat.MINUS_SIGN

/** 種類の文字色 */
@Composable
@ReadOnlyComposable
fun RecordType.contentColor(): Color =
    if (sign > 0) AppColors.current.plusContent else AppColors.current.minusContent

/** 種類の背景色 */
@Composable
@ReadOnlyComposable
fun RecordType.backgroundColor(): Color =
    if (sign > 0) AppColors.current.plusBackground else AppColors.current.minusBackground

/** 履歴の左に出す、種類のマーク（色の丸に + / −） */
@Composable
fun SignBadge(type: RecordType, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(36.dp)
            .background(type.backgroundColor(), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = type.symbol(),
            color = type.contentColor(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}
