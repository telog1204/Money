package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresetRulesTest {
    @Test
    fun mainDetail() {
        assertEquals("400円", PresetFormat.mainDetail(RecordType.LEND, 400, false))
        assertEquals("金額は毎回", PresetFormat.mainDetail(RecordType.LEND, null, true))
        assertEquals("1,200円 ・ 借りた", PresetFormat.mainDetail(RecordType.BORROW, 1200, false))
        assertEquals("金額は毎回 ・ 借りた", PresetFormat.mainDetail(RecordType.BORROW, null, true))
        assertEquals("40分", PresetFormat.timerLabel(40))
    }

    @Test
    fun settingsDetail() {
        assertEquals("貸した ・ 400円 ・ タイマー40分", PresetFormat.settingsDetail(RecordType.LEND, 400, false, 40))
        assertEquals("貸した ・ 金額は毎回", PresetFormat.settingsDetail(RecordType.LEND, null, true, null))
        assertEquals("借りた ・ 500円", PresetFormat.settingsDetail(RecordType.BORROW, 500, false, null))
    }

    @Test
    fun recordedMessage() {
        assertEquals("洗濯 400円を記録しました", PresetFormat.recordedMessage("洗濯", 400))
    }

    @Test
    fun timerInput() {
        assertEquals("40", PresetValidation.sanitizeTimerInput("4a0"))
        assertEquals("123", PresetValidation.sanitizeTimerInput("12345"))
        assertEquals(40, PresetValidation.parseTimerMinutes("40"))
        assertEquals(999, PresetValidation.parseTimerMinutes("999"))
        assertNull(PresetValidation.parseTimerMinutes("0"))
        assertNull(PresetValidation.parseTimerMinutes(""))
    }

    @Test
    fun canSave() {
        assertTrue(PresetValidation.canSave("洗濯", false, "400", true, "40"))
        assertTrue(PresetValidation.canSave("昼ごはん", true, "", false, ""))
        assertFalse(PresetValidation.canSave(" ", false, "400", false, ""))
        assertFalse(PresetValidation.canSave("洗濯", false, "", false, ""))
        assertFalse(PresetValidation.canSave("洗濯", false, "100-100", false, ""))
        assertFalse(PresetValidation.canSave("洗濯", false, "400", true, ""))
        assertFalse(PresetValidation.canSave("洗濯", false, "400", true, "0"))
    }
}
