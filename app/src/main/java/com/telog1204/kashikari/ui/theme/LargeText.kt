package com.telog1204.kashikari.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity

/** スマホの文字サイズの設定が標準のこの倍率以上なら、大きい文字用の並べ方にする */
private const val LARGE_TEXT_SCALE = 1.3f

/** 大きい文字用の並べ方（横に並べたものを縦に並べる、省略せずに折り返す、など）にするか */
@Composable
@ReadOnlyComposable
fun isLargeText(): Boolean = LocalDensity.current.fontScale >= LARGE_TEXT_SCALE
