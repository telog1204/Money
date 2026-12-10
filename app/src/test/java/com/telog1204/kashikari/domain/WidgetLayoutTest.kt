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
}
