package com.telog1204.kashikari.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.telog1204.kashikari.R
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.domain.PresetColor
import com.telog1204.kashikari.domain.PresetFormat
import com.telog1204.kashikari.domain.PresetIcon
import com.telog1204.kashikari.ui.theme.AppColors

/** ボタンの背景色 */
val PresetColor.backgroundColor: Color
    @Composable
    @ReadOnlyComposable
    get() = Color(if (AppColors.current.isDark) darkBackground else background)

/** ボタンの文字・アイコンの色 */
val PresetColor.contentColor: Color
    @Composable
    @ReadOnlyComposable
    get() = Color(if (AppColors.current.isDark) darkContent else content)

/** Material Symbols（線のスタイル）の画像 */
@get:DrawableRes
val PresetIcon.drawableRes: Int
    get() = when (this) {
        PresetIcon.LAUNDRY -> R.drawable.ms_local_laundry_service
        PresetIcon.AIR -> R.drawable.ms_air
        PresetIcon.RICE_BOWL -> R.drawable.ms_rice_bowl
        PresetIcon.SHOPPING_BAG -> R.drawable.ms_shopping_bag
        PresetIcon.TRAIN -> R.drawable.ms_train
        PresetIcon.HOME -> R.drawable.ms_home
        PresetIcon.MEDICATION -> R.drawable.ms_medication
        PresetIcon.STAR -> R.drawable.ms_star
    }

/** 色の丸に入ったアイコン（設定画面の一覧で使う） */
@Composable
fun PresetIconBadge(color: PresetColor, icon: PresetIcon, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    Box(
        modifier = modifier
            .size(size)
            .background(color.backgroundColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon.drawableRes),
            contentDescription = null,
            tint = color.contentColor,
            modifier = Modifier.size(size * 0.55f),
        )
    }
}

/**
 * メイン画面の決まった金額のボタン（設計書 4.1）。
 * ボタンの色を背景にし、左にアイコン、右に名前（太字）と補足。
 */
@Composable
fun PresetButton(preset: Preset, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val content = preset.color.contentColor
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(preset.color.backgroundColor)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(start = 12.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(preset.icon.drawableRes),
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(28.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = preset.name,
                color = content,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                val detail = PresetFormat.mainDetail(preset.type, preset.amount, preset.askAmountEachTime)
                val minutes = preset.timerMinutes
                Text(
                    text = if (minutes != null) detail + PresetFormat.SEPARATOR else detail,
                    color = content,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                )
                if (minutes != null) {
                    Icon(
                        painter = painterResource(R.drawable.ms_schedule),
                        contentDescription = "タイマー",
                        tint = content,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = PresetFormat.timerLabel(minutes),
                        color = content,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
