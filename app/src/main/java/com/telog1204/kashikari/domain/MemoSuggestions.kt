package com.telog1204.kashikari.domain

/** メモごとの使われ方。 */
data class MemoStat(
    val memo: String,
    /** 使った回数 */
    val uses: Int,
    /** 最後に使った日時（エポックミリ秒） */
    val lastUsed: Long,
)

/** メモの候補（設計書 5.3）。 */
object MemoSuggestions {
    const val LIMIT = 5

    /**
     * 入力した文字で始まる過去のメモを、使った回数が多い順（同じなら最近使った順）に最大5件返す。
     * 入力が空なら候補はなし。入力とまったく同じメモは候補にしない。
     */
    fun suggest(input: String, stats: List<MemoStat>, limit: Int = LIMIT): List<String> {
        if (input.isBlank()) return emptyList()
        return stats
            .asSequence()
            .filter { it.memo.isNotEmpty() && it.memo != input && it.memo.startsWith(input) }
            .sortedWith(compareByDescending<MemoStat> { it.uses }.thenByDescending { it.lastUsed })
            .map { it.memo }
            .take(limit)
            .toList()
    }
}
