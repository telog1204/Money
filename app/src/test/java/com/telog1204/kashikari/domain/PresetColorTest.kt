package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/** 決まった金額のボタンの色が、文字と背景のコントラスト比 4.5:1 以上を保つこと（設計書 7.1） */
class PresetColorTest {
    @Test
    fun contrastFormula() {
        // 値のわかっている組み合わせで、計算のしかたを確かめる
        assertEquals(21.0, contrast(0xFF000000, 0xFFFFFFFF), 0.001)
        assertEquals(1.0, contrast(0xFF33618E, 0xFF33618E), 0.001)
        assertEquals(4.48, contrast(0xFF777777, 0xFFFFFFFF), 0.005)
    }

    @Test
    fun lightColors() {
        PresetColor.entries.forEach { assertReadable("${it.label}（ライト）", it.content, it.background) }
    }

    @Test
    fun darkColors() {
        PresetColor.entries.forEach { assertReadable("${it.label}（ダーク）", it.darkContent, it.darkBackground) }
    }

    /** ダークモードでは、暗い背景に明るい文字を使う */
    @Test
    fun darkBackgroundIsDarkerThanContent() {
        PresetColor.entries.forEach {
            assertTrue(it.label, luminance(it.darkBackground) < luminance(it.darkContent))
            assertTrue(it.label, luminance(it.darkBackground) < luminance(it.background))
        }
    }

    private fun assertReadable(name: String, content: Long, background: Long) {
        val ratio = contrast(content, background)
        assertTrue("$name のコントラスト比が $ratio", ratio >= 4.5)
    }

    /** WCAG のコントラスト比 */
    private fun contrast(a: Long, b: Long): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val value = ((argb shr shift) and 0xFF) / 255.0
            return if (value <= 0.03928) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }
}
