package com.telog1204.kashikari.domain

/** 記録の種類。残りへの影響の向き（sign）を持つ。 */
enum class RecordType(val label: String, val sign: Int) {
    /** 自分のお金を、生活費のために出した */
    LEND("貸した", +1),

    /** 生活費のお金を、自分のために使った・自分に移した */
    BORROW("借りた", -1),
}
