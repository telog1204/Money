package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetLayoutTest {
    @Test
    fun smallOrLarge() {
        assertFalse(WidgetLayout.isLarge(249f))
        assertTrue(WidgetLayout.isLarge(250f))
    }

    @Test
    fun transparency() {
        assertEquals(1f, WidgetLayout.backgroundAlpha(0), 0.0001f)
        assertEquals(0.6f, WidgetLayout.backgroundAlpha(40), 0.0001f)
        assertEquals(0f, WidgetLayout.backgroundAlpha(100), 0.0001f)
        assertEquals(1f, WidgetLayout.backgroundAlpha(-5), 0.0001f)
        assertEquals(0f, WidgetLayout.backgroundAlpha(150), 0.0001f)
    }

    @Test
    fun rowsByHeight() {
        // 12 + 40 + 8 + 12 = 72 が上下の余白と上の行
        assertEquals(0, WidgetLayout.buttonRows(110f))
        assertEquals(0, WidgetLayout.buttonRows(119f))
        assertEquals(1, WidgetLayout.buttonRows(120f))
        assertEquals(1, WidgetLayout.buttonRows(173f))
        assertEquals(2, WidgetLayout.buttonRows(174f))
        assertEquals(3, WidgetLayout.buttonRows(228f))
    }

    @Test
    fun allSelectedBeforeConfiguring() {
        assertEquals(
            listOf(
                WidgetButton.Preset(3),
                WidgetButton.Preset(1),
                WidgetButton.Type(RecordType.LEND),
                WidgetButton.Type(RecordType.BORROW),
            ),
            WidgetLayout.selectedButtons(listOf(3, 1), null),
        )
    }

    @Test
    fun keepsSettingsOrderAndTypesLast() {
        val selection = setOf("t:BORROW", "p:1", "p:3")
        assertEquals(
            listOf(WidgetButton.Preset(3), WidgetButton.Preset(1), WidgetButton.Type(RecordType.BORROW)),
            WidgetLayout.selectedButtons(listOf(3, 2, 1), selection),
        )
    }

    @Test
    fun deletedPresetIsIgnored() {
        assertEquals(
            listOf(WidgetButton.Preset(2)),
            WidgetLayout.selectedButtons(listOf(2), setOf("p:2", "p:9")),
        )
    }

    @Test
    fun visibleLimitedByHeight() {
        val buttons = (1L..5L).map { WidgetButton.Preset(it) }
        assertEquals(buttons.take(2), WidgetLayout.visible(buttons, 150f))
        assertEquals(buttons.take(4), WidgetLayout.visible(buttons, 180f))
        assertEquals(emptyList<WidgetButton>(), WidgetLayout.visible(buttons, 100f))
    }

    @Test
    fun buttonWidthIsHalfOfTheRest() {
        // 250 から左右の余白 24 とボタンの間 6 を引いて、2列に分ける
        assertEquals(110f, WidgetLayout.buttonWidth(250f), 0.0001f)
    }

    @Test
    fun textKeepsItsSizeWhenItFits() {
        assertEquals(24f, fit(maxSp = 24f, maxWidthDp = 240f, letters = 10f), 0f)
        // 上の行（高さ40dp）は、標準の文字サイズなら 24sp のまま入る
        assertEquals(24f, fit(maxSp = 24f, maxHeightDp = WidgetLayout.HEADER_HEIGHT_DP), 0f)
    }

    @Test
    fun textShrinksToTheWidth() {
        assertEquals(20f, fit(maxSp = 24f, maxWidthDp = 200f, letters = 10f), 0f)
        // 文字サイズの設定が2倍なら、sp では半分になる
        assertEquals(10f, fit(maxSp = 24f, maxWidthDp = 200f, letters = 10f, scale = 2f), 0f)
    }

    @Test
    fun textShrinksToTheHeight() {
        // 13.5sp → 27dp → 1行 39.15dp。14sp だと 40.6dp で入らない
        assertEquals(13.5f, fit(maxSp = 24f, maxHeightDp = 40f, scale = 2f), 0f)
    }

    @Test
    fun textStopsShrinkingAtReadableSize() {
        assertEquals(10f, fit(maxSp = 13f, maxWidthDp = 20f, letters = 30f), 0f)
        assertEquals(5f, fit(maxSp = 13f, maxWidthDp = 20f, letters = 30f, scale = 2f), 0f)
    }

    @Test
    fun smallAmountLeavesRoomForLabels() {
        assertEquals(26f, smallAmount(innerHeightDp = 86f, scale = 1f), 0f)
        assertEquals(22.5f, smallAmount(innerHeightDp = 86f, scale = 1.3f), 0f)
    }

    /** 「残り」の文字より小さくなるときは、アプリ名の行の高さも金額に使う */
    @Test
    fun smallAmountUsesAppNameRowWhenTooLow() {
        assertEquals(17.5f, smallAmount(innerHeightDp = 86f, scale = 2f), 0f)
    }

    /** 1文字の幅が文字の大きさと同じフォントで、文字サイズの設定が [scale] 倍のとき */
    private fun fit(
        maxSp: Float,
        maxWidthDp: Float = 1_000f,
        maxHeightDp: Float = 1_000f,
        letters: Float = 1f,
        scale: Float = 1f,
    ): Float = WidgetLayout.fittingTextSp(
        maxSp = maxSp,
        maxWidthDp = maxWidthDp,
        maxHeightDp = maxHeightDp,
        toDp = { it * scale },
        widthDp = { it * scale * letters },
    )

    private fun smallAmount(innerHeightDp: Float, scale: Float): Float = WidgetLayout.smallAmountSp(
        innerHeightDp = innerHeightDp,
        titleSp = 12f,
        titleHeightDp = WidgetLayout.lineHeight(12f * scale),
        appNameHeightDp = WidgetLayout.lineHeight(11f * scale),
        fit = { maxHeight -> fit(maxSp = 26f, maxHeightDp = maxHeight, scale = scale) },
    )
}
