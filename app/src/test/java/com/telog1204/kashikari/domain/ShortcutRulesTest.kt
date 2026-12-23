package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortcutRulesTest {
    // 設定画面の順番
    private val order = listOf(5L, 3L, 9L, 1L, 7L)

    @Test
    fun selectedKeepsSettingsOrderAndAtMostFour() {
        assertEquals(listOf(5L, 9L, 1L), ShortcutRules.selected(order, setOf(1, 9, 5)))
        assertEquals(listOf(5L, 3L, 9L, 1L), ShortcutRules.selected(order, setOf(1, 3, 5, 7, 9)))
    }

    @Test
    fun deletedButtonsAreIgnored() {
        assertEquals(listOf(3L), ShortcutRules.selected(order, setOf(3, 42)))
        assertEquals(setOf(3L), ShortcutRules.effective(order, setOf(3, 42)))
    }

    @Test
    fun cannotCheckMoreThanFour() {
        val four = setOf(5L, 3L, 9L, 1L)
        assertFalse(ShortcutRules.canCheck(order, four, 7))
        assertTrue(ShortcutRules.canCheck(order, four, 9))
        assertEquals(four, ShortcutRules.toggle(order, four, 7, true))
        assertEquals(setOf(5L, 3L, 1L), ShortcutRules.toggle(order, four, 9, false))
    }

    @Test
    fun deletedButtonDoesNotCountTowardLimit() {
        val withDeleted = setOf(5L, 3L, 9L, 42L)
        assertTrue(ShortcutRules.canCheck(order, withDeleted, 1))
        assertEquals(setOf(5L, 3L, 9L, 1L), ShortcutRules.toggle(order, withDeleted, 1, true))
    }

    @Test
    fun summary() {
        assertEquals("洗濯・乾燥・昼ごはん（3/4）", ShortcutRules.summary(listOf("洗濯", "乾燥", "昼ごはん")))
        assertEquals("なし（0/4）", ShortcutRules.summary(emptyList()))
    }
}
