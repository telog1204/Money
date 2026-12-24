package com.telog1204.kashikari.domain

/**
 * 決まった金額のボタンの色（設計書 7.3）。値は ARGB。
 * background と content はライトモード、darkBackground と darkContent はダークモードの、背景と文字・アイコンの色。
 */
enum class PresetColor(
    val label: String,
    val background: Long,
    val content: Long,
    val darkBackground: Long,
    val darkContent: Long,
) {
    BLUE("青", 0xFFD3E2F4, 0xFF1D3C5E, 0xFF2A4A6E, 0xFFD3E2F4),
    CYAN("水色", 0xFFCDEBF2, 0xFF0B4F5E, 0xFF0F5261, 0xFFCDEBF2),
    GREEN("緑", 0xFFD4ECD9, 0xFF1E5130, 0xFF25573A, 0xFFD4ECD9),
    YELLOW("黄", 0xFFF6E7B0, 0xFF5A4300, 0xFF5E4B0C, 0xFFF6E7B0),
    ORANGE("橙", 0xFFFBDCC4, 0xFF6B3410, 0xFF6F3D1B, 0xFFFBDCC4),
    RED("赤", 0xFFF9DEDC, 0xFF8C1D18, 0xFF7A2A25, 0xFFF9DEDC),
    PURPLE("紫", 0xFFE6DCF5, 0xFF4A2C7A, 0xFF4F3A7D, 0xFFE6DCF5),
    GRAY("灰", 0xFFE2E3E6, 0xFF3A3D42, 0xFF484B51, 0xFFE2E3E6),
}

/** 決まった金額のボタンのアイコン（設計書 7.4）。symbol は Material Symbols の名前。 */
enum class PresetIcon(val label: String, val symbol: String) {
    LAUNDRY("洗濯機", "local_laundry_service"),
    AIR("風（乾燥）", "air"),
    RICE_BOWL("ご飯", "rice_bowl"),
    SHOPPING_BAG("買い物袋", "shopping_bag"),
    TRAIN("電車", "train"),
    HOME("家", "home"),
    MEDICATION("薬", "medication"),
    STAR("星", "star"),
}
