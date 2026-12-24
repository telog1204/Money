package com.telog1204.kashikari.data

/**
 * 決まった金額のボタンを押したときの記録（設計書 6章）。
 * メイン画面・ウィジェット・ショートカットのどこから押しても、ここを通して同じ動きにする。
 */
class PresetRecorder(private val records: RecordRepository) {
    /** 金額が決まっているボタン。記録した記録の id を返す（取り消しに使う）。 */
    suspend fun recordFixed(preset: Preset): Long? {
        val amount = preset.amount?.takeIf { !preset.askAmountEachTime && it > 0 } ?: return null
        return records.add(
            Record(
                type = preset.type,
                amount = amount,
                memo = preset.name,
                occurredAt = System.currentTimeMillis(),
            ),
        )
    }

    /** 「金額を毎回入力する」ボタン。入力した金額（と式）で記録する。 */
    suspend fun recordWithAmount(preset: Preset, amount: Long, formula: String?): Long =
        records.add(
            Record(
                type = preset.type,
                amount = amount,
                memo = preset.name,
                formula = formula,
                occurredAt = System.currentTimeMillis(),
            ),
        )

    /** 取り消し */
    suspend fun undo(recordId: Long) = records.delete(recordId)
}
