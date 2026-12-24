package com.telog1204.kashikari.domain

/** アイコン長押しのショートカットに出すボタンの決め方（設計書 10章） */
object ShortcutRules {
    const val MAX = 4

    /** 保存してある選択から、削除されたボタンを除く */
    fun effective(presetIds: List<Long>, selection: Set<Long>): Set<Long> =
        selection.filterTo(mutableSetOf()) { it in presetIds }

    /** ショートカットに出すボタン：設定画面の順番で、最大4つ */
    fun selected(presetIds: List<Long>, selection: Set<Long>): List<Long> =
        presetIds.filter { it in selection }.take(MAX)

    /** まだチェックを入れられるか（4つ選んだら、選んでいないものは押せない） */
    fun canCheck(presetIds: List<Long>, selection: Set<Long>, id: Long): Boolean {
        val current = effective(presetIds, selection)
        return id in current || current.size < MAX
    }

    /** チェックを入れた・外したあとの選択。4つを超えるときは変えない。 */
    fun toggle(presetIds: List<Long>, selection: Set<Long>, id: Long, checked: Boolean): Set<Long> {
        val current = effective(presetIds, selection)
        return when {
            !checked -> current - id
            id in current || current.size < MAX -> current + id
            else -> current
        }
    }

    /** 設定画面の表示。例：洗濯・乾燥・昼ごはん（3/4）、なし（0/4） */
    fun summary(names: List<String>): String =
        if (names.isEmpty()) "なし（0/$MAX）" else "${names.joinToString("・")}（${names.size}/$MAX）"
}
