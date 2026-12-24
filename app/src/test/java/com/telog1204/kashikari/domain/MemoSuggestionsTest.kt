package com.telog1204.kashikari.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class MemoSuggestionsTest {
    private val stats = listOf(
        MemoStat("洗濯", uses = 10, lastUsed = 100),
        MemoStat("洗濯乾燥", uses = 3, lastUsed = 300),
        MemoStat("洗剤", uses = 3, lastUsed = 500),
        MemoStat("昼ごはん", uses = 20, lastUsed = 200),
        MemoStat("", uses = 50, lastUsed = 900),
    )

    @Test
    fun emptyInputGivesNothing() {
        assertEquals(emptyList<String>(), MemoSuggestions.suggest("", stats))
        assertEquals(emptyList<String>(), MemoSuggestions.suggest("  ", stats))
    }

    @Test
    fun prefixMatchByUsesThenRecency() {
        assertEquals(listOf("洗濯", "洗剤", "洗濯乾燥"), MemoSuggestions.suggest("洗", stats))
    }

    @Test
    fun exactMatchIsExcluded() {
        assertEquals(listOf("洗濯乾燥"), MemoSuggestions.suggest("洗濯", stats))
    }

    @Test
    fun notContainsButStartsWith() {
        assertEquals(emptyList<String>(), MemoSuggestions.suggest("ごはん", stats))
    }

    @Test
    fun atMostFive() {
        val many = (1..8).map { MemoStat("買い物$it", uses = it, lastUsed = 0) }
        assertEquals(
            listOf("買い物8", "買い物7", "買い物6", "買い物5", "買い物4"),
            MemoSuggestions.suggest("買", many),
        )
    }
}
