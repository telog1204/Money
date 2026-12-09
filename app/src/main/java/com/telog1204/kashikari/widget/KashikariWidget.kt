package com.telog1204.kashikari.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.telog1204.kashikari.KashikariApplication
import com.telog1204.kashikari.MainActivity
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.domain.MoneyFormat
import com.telog1204.kashikari.domain.PresetColor
import com.telog1204.kashikari.domain.RecordType
import com.telog1204.kashikari.domain.WidgetButton
import com.telog1204.kashikari.domain.WidgetLayout
import com.telog1204.kashikari.ui.components.drawableRes
import com.telog1204.kashikari.ui.input.RecordInputActivity
import com.telog1204.kashikari.ui.quick.QuickRecordActivity
import kotlinx.coroutines.flow.first
import java.math.BigInteger

/** 残りと決まった金額のボタンを出すウィジェット（設計書 9章） */
class KashikariWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as KashikariApplication
        val initialBalance = app.recordRepository.balance.first()
        val initialPresets = app.presetRepository.presets.first()
        provideContent {
            val balance by app.recordRepository.balance.collectAsState(initialBalance)
            val presets by app.presetRepository.presets.collectAsState(initialPresets)
            val selection = WidgetSelection.read(currentState<Preferences>())
            WidgetContent(context, balance, presets, selection)
        }
    }
}

/** 固定の色（ダークモード用の色は手順8で加える） */
private object WidgetColors {
    val background = color(0xFFFFFFFF)
    val text = color(0xFF1A1C19)
    val subText = color(0xFF44483F)
    val plus = color(0xFF1E6B3A)
    val plusBackground = color(0xFFDDEFE2)
    val minus = color(0xFFB3261E)
    val minusBackground = color(0xFFF9DEDC)

    fun color(argb: Long) = ColorProvider(day = Color(argb), night = Color(argb))
}

@Composable
private fun WidgetContent(context: Context, balance: BigInteger, presets: List<Preset>, selection: Set<String>?) {
    val size = LocalSize.current
    val openApp = actionStartActivity(
        Intent(context, MainActivity::class.java)
            .setData(Uri.parse("kashikari://main"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
    )
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetColors.background)
            .cornerRadius(16.dp)
            .padding(WidgetLayout.PADDING_DP.dp),
    ) {
        if (WidgetLayout.isLarge(size.width.value)) {
            val buttons = WidgetLayout.visible(
                WidgetLayout.selectedButtons(presets.map { it.id }, selection),
                size.height.value,
            )
            LargeContent(context, balance, presets, buttons, openApp)
        } else {
            SmallContent(balance, openApp)
        }
    }
}

private fun balanceColor(balance: BigInteger): ColorProvider = when (balance.signum()) {
    1 -> WidgetColors.plus
    -1 -> WidgetColors.minus
    else -> WidgetColors.text
}

@Composable
private fun SmallContent(balance: BigInteger, openApp: Action) {
    Column(
        modifier = GlanceModifier.fillMaxSize().clickable(openApp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("残り", style = TextStyle(color = WidgetColors.subText, fontSize = 12.sp))
        Text(
            text = MoneyFormat.signed(balance),
            style = TextStyle(color = balanceColor(balance), fontSize = 26.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
        )
        Text("貸し借り", style = TextStyle(color = WidgetColors.subText, fontSize = 11.sp))
    }
}

@Composable
private fun LargeContent(
    context: Context,
    balance: BigInteger,
    presets: List<Preset>,
    buttons: List<WidgetButton>,
    openApp: Action,
) {
    val presetById = presets.associateBy { it.id }
    Column(modifier = GlanceModifier.fillMaxSize()) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(WidgetLayout.HEADER_HEIGHT_DP.dp)
                .clickable(openApp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("残り", style = TextStyle(color = WidgetColors.subText, fontSize = 14.sp))
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = MoneyFormat.signed(balance),
                style = TextStyle(color = balanceColor(balance), fontSize = 24.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
            )
        }
        buttons.chunked(WidgetLayout.COLUMNS).forEach { row ->
            Spacer(GlanceModifier.height(WidgetLayout.BUTTON_GAP_DP.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                row.forEachIndexed { index, button ->
                    if (index > 0) Spacer(GlanceModifier.width(WidgetLayout.BUTTON_GAP_DP.dp))
                    when (button) {
                        is WidgetButton.Preset -> presetById[button.presetId]?.let { PresetCell(context, it) }
                        is WidgetButton.Type -> TypeCell(context, button.type)
                    }
                }
                if (row.size < WidgetLayout.COLUMNS) {
                    Spacer(GlanceModifier.width(WidgetLayout.BUTTON_GAP_DP.dp))
                    Spacer(GlanceModifier.defaultWeight())
                }
            }
        }
    }
}

private fun presetColors(color: PresetColor) =
    WidgetColors.color(color.background) to WidgetColors.color(color.content)

@Composable
private fun RowScope.PresetCell(context: Context, preset: Preset) {
    val (background, content) = presetColors(preset.color)
    val label = if (preset.askAmountEachTime || preset.amount == null) {
        preset.name
    } else {
        "${preset.name} ${MoneyFormat.plain(preset.amount)}"
    }
    Row(
        modifier = GlanceModifier
            .defaultWeight()
            .height(WidgetLayout.BUTTON_HEIGHT_DP.dp)
            .background(background)
            .cornerRadius(12.dp)
            .clickable(actionStartActivity(QuickRecordActivity.intent(context, preset.id)))
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            provider = ImageProvider(preset.icon.drawableRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(content),
            modifier = GlanceModifier.size(20.dp),
        )
        Spacer(GlanceModifier.width(6.dp))
        Text(
            text = label,
            style = TextStyle(color = content, fontSize = 13.sp, fontWeight = FontWeight.Medium),
            maxLines = 1,
        )
    }
}

@Composable
private fun RowScope.TypeCell(context: Context, type: RecordType) {
    val plus = type.sign > 0
    val content = if (plus) WidgetColors.plus else WidgetColors.minus
    val background = if (plus) WidgetColors.plusBackground else WidgetColors.minusBackground
    val intent = RecordInputActivity.intent(context, type)
        .setData(Uri.parse("kashikari://input/${type.name}"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    Box(
        modifier = GlanceModifier
            .defaultWeight()
            .height(WidgetLayout.BUTTON_HEIGHT_DP.dp)
            .background(background)
            .cornerRadius(12.dp)
            .clickable(actionStartActivity(intent)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "${if (plus) "+" else MoneyFormat.MINUS_SIGN} ${type.label}",
            style = TextStyle(color = content, fontSize = 14.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
        )
    }
}
