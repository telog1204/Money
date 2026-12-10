package com.telog1204.kashikari.domain

import kotlin.math.floor

/** ウィジェットの大きいときに出すボタン */
sealed interface WidgetButton {
    data class Preset(val presetId: Long) : WidgetButton
    data class Type(val type: RecordType) : WidgetButton
}

/** ウィジェットの表示の決め方（設計書 9章） */
object WidgetLayout {
    /** この横幅（dp）未満なら小さい表示 */
    const val LARGE_MIN_WIDTH_DP = 250f

    const val PADDING_DP = 12f
    const val HEADER_HEIGHT_DP = 40f
    const val HEADER_GAP_DP = 8f
    const val BUTTON_HEIGHT_DP = 48f
    const val BUTTON_GAP_DP = 6f
    const val COLUMNS = 2

    fun isLarge(widthDp: Float): Boolean = widthDp >= LARGE_MIN_WIDTH_DP

    const val TRANSPARENCY_MIN = 0
    const val TRANSPARENCY_MAX = 100

    /** 背景の透明度（%）を 0〜100 に収める */
    fun clampTransparency(percent: Int): Int = percent.coerceIn(TRANSPARENCY_MIN, TRANSPARENCY_MAX)

    /** 背景の透明度（%）を、背景の濃さ（1 = 透けない、0 = 完全に透明）に直す */
    fun backgroundAlpha(transparencyPercent: Int): Float =
        1f - clampTransparency(transparencyPercent) / 100f

    /** 高さ（dp）に入るボタンの行数 */
    fun buttonRows(heightDp: Float): Int {
        val available = heightDp - PADDING_DP * 2 - HEADER_HEIGHT_DP - HEADER_GAP_DP
        if (available < BUTTON_HEIGHT_DP) return 0
        // n 行の高さ = n × ボタン + (n − 1) × 間
        return floor((available + BUTTON_GAP_DP) / (BUTTON_HEIGHT_DP + BUTTON_GAP_DP)).toInt()
    }

    /** 出すボタン。高さが足りない分は出さない。 */
    fun visible(buttons: List<WidgetButton>, heightDp: Float): List<WidgetButton> =
        buttons.take(buttonRows(heightDp) * COLUMNS)

    fun presetKey(presetId: Long): String = "p:$presetId"
    fun typeKey(type: RecordType): String = "t:${type.name}"

    /**
     * 選んだボタンを、決まった金額のボタン（設定画面の順番）、「貸した」「借りた」の順に並べる。
     * @param presetIds 決まった金額のボタンの id（設定画面の順番）
     * @param selection 選んだボタンのキー。まだ選んでいない（設定していない）なら null で、すべてを出す。
     */
    fun selectedButtons(presetIds: List<Long>, selection: Set<String>?): List<WidgetButton> {
        val all = presetIds.map { WidgetButton.Preset(it) } + RecordType.entries.map { WidgetButton.Type(it) }
        if (selection == null) return all
        return all.filter { key(it) in selection }
    }

    fun key(button: WidgetButton): String = when (button) {
        is WidgetButton.Preset -> presetKey(button.presetId)
        is WidgetButton.Type -> typeKey(button.type)
    }
}
