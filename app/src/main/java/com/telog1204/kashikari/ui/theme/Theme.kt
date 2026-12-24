package com.telog1204.kashikari.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/** 設計書 7.2 の固定の色。文字と背景のコントラスト比は、どちらのモードでも 4.5:1 以上にする。 */
@Immutable
data class FixedColors(
    /** ダークモードか。決まった金額のボタンの色（PresetColor）を選ぶのに使う */
    val isDark: Boolean,
    val plusContent: Color,
    val plusBackground: Color,
    val minusContent: Color,
    val minusBackground: Color,
    val screenBackground: Color,
    val card: Color,
    /** 計算用キーボード：数字キー、記号キー（薄い青）、キーボードの背景 */
    val keyDigit: Color,
    val keySymbol: Color,
    val keypadBackground: Color,
)

private val LightFixedColors = FixedColors(
    isDark = false,
    plusContent = Color(0xFF1E6B3A),
    plusBackground = Color(0xFFDDEFE2),
    minusContent = Color(0xFFB3261E),
    minusBackground = Color(0xFFF9DEDC),
    screenBackground = Color(0xFFF7F8F5),
    card = Color(0xFFFFFFFF),
    keyDigit = Color(0xFFFFFFFF),
    keySymbol = Color(0xFFD6E4F5),
    keypadBackground = Color(0xFFE9ECE7),
)

private val DarkFixedColors = FixedColors(
    isDark = true,
    plusContent = Color(0xFF8FD5A6),
    plusBackground = Color(0xFF1B3A26),
    minusContent = Color(0xFFFFB4AB),
    minusBackground = Color(0xFF4A1A16),
    screenBackground = Color(0xFF121411),
    card = Color(0xFF1E201D),
    keyDigit = Color(0xFF2C2F2B),
    keySymbol = Color(0xFF2B3F55),
    keypadBackground = Color(0xFF181A17),
)

private val LocalFixedColors = staticCompositionLocalOf { LightFixedColors }

object AppColors {
    val current: FixedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFixedColors.current
}

/** Dynamic Color に対応していないスマホで使う色（メインの色 #33618E） */
private val FallbackLightScheme = lightColorScheme(
    primary = Color(0xFF33618E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD1E4FF),
    onPrimaryContainer = Color(0xFF001D36),
)

private val FallbackDarkScheme = darkColorScheme(
    primary = Color(0xFF9FCAFC),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF16497A),
    onPrimaryContainer = Color(0xFFD1E4FF),
)

@Composable
fun KashikariTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> FallbackDarkScheme
        else -> FallbackLightScheme
    }
    CompositionLocalProvider(LocalFixedColors provides if (darkTheme) DarkFixedColors else LightFixedColors) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
