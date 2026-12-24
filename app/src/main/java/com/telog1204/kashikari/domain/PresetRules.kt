package com.telog1204.kashikari.domain

/** 決まった金額のボタンの表示用の書式。 */
object PresetFormat {
    const val SEPARATOR = " ・ "
    const val ASK_EACH_TIME = "金額は毎回"

    /**
     * メイン画面のボタンの補足（タイマーの部分を除く）。
     * 例：400円 / 金額は毎回 / 400円 ・ 借りた
     * タイマーがあれば、この後ろに「 ・ 」、時計アイコン、[timerLabel] を続ける。
     */
    fun mainDetail(type: RecordType, amount: Long?, askAmountEachTime: Boolean): String = buildList {
        add(if (askAmountEachTime || amount == null) ASK_EACH_TIME else MoneyFormat.plain(amount))
        if (type == RecordType.BORROW) add(type.label)
    }.joinToString(SEPARATOR)

    /** 例：40分 */
    fun timerLabel(minutes: Int): String = "${minutes}分"

    /** 設定画面の一覧の補足。例：貸した ・ 400円 ・ タイマー40分 / 貸した ・ 金額は毎回 */
    fun settingsDetail(type: RecordType, amount: Long?, askAmountEachTime: Boolean, timerMinutes: Int?): String =
        buildList {
            add(type.label)
            add(if (askAmountEachTime || amount == null) ASK_EACH_TIME else MoneyFormat.plain(amount))
            if (timerMinutes != null) add("タイマー${timerLabel(timerMinutes)}")
        }.joinToString(SEPARATOR)

    /** 記録したときの表示。例：洗濯 400円を記録しました */
    fun recordedMessage(name: String, amount: Long): String = "$name ${MoneyFormat.plain(amount)}を記録しました"
}

/** ボタンの追加・編集画面の入力の判定（設計書 4.5）。 */
object PresetValidation {
    const val TIMER_MIN = 1
    const val TIMER_MAX = 999
    const val TIMER_MAX_DIGITS = 3

    /** タイマーの分の入力欄に入れられる文字だけを残す（数字のみ、3桁まで） */
    fun sanitizeTimerInput(input: String): String = input.filter { it in '0'..'9' }.take(TIMER_MAX_DIGITS)

    /** タイマーの分。1〜999 でなければ null */
    fun parseTimerMinutes(input: String): Int? = input.toIntOrNull()?.takeIf { it in TIMER_MIN..TIMER_MAX }

    /** 保存できるか：名前が空でない、金額が必要なら保存できる金額、タイマーがオンなら分が 1〜999 */
    fun canSave(
        name: String,
        askAmountEachTime: Boolean,
        amountInput: String,
        timerEnabled: Boolean,
        timerInput: String,
    ): Boolean {
        if (name.isBlank()) return false
        if (!askAmountEachTime && AmountExpression.evaluate(amountInput) !is EvalResult.Valid) return false
        if (timerEnabled && parseTimerMinutes(timerInput) == null) return false
        return true
    }
}
