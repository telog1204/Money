package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class HistoryFormatTest {
    private val today = LocalDate.of(2026, 12, 9)

    @Test
    fun dateHeaderThisYear() {
        assertEquals("12月9日（水）", HistoryFormat.dateHeader(LocalDate.of(2026, 12, 9), today))
        assertEquals("1月4日（日）", HistoryFormat.dateHeader(LocalDate.of(2026, 1, 4), today))
    }

    @Test
    fun dateHeaderOtherYear() {
        assertEquals("2025年12月9日（火）", HistoryFormat.dateHeader(LocalDate.of(2025, 12, 9), today))
    }

    @Test
    fun titleAndDetail() {
        assertEquals("洗濯", HistoryFormat.title(RecordType.LEND, "洗濯"))
        assertEquals("借りた", HistoryFormat.title(RecordType.BORROW, ""))
        assertEquals("貸した", HistoryFormat.detail(RecordType.LEND, null))
        assertEquals("貸した ・ 2380−450", HistoryFormat.detail(RecordType.LEND, "2380-450"))
    }

    @Test
    fun signedAmount() {
        assertEquals("+400円", HistoryFormat.signedAmount(RecordType.LEND, 400))
        assertEquals("−1,500円", HistoryFormat.signedAmount(RecordType.BORROW, 1500))
    }
}
