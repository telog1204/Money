package com.telog1204.kashikari.widget

import android.content.Context
import android.graphics.Typeface
import android.text.TextPaint
import android.util.TypedValue
import androidx.glance.text.FontWeight
import com.telog1204.kashikari.domain.WidgetLayout

/**
 * ウィジェットの文字を1行に収める大きさを決める。
 * ウィジェット（Glance）の文字には自動で小さくする機能がないので、
 * スマホのフォントと文字サイズの設定で実際の幅を測って決める。
 */
internal class WidgetTextFitter(context: Context) {
    private val metrics = context.resources.displayMetrics
    private val paint = TextPaint()
    private val medium = Typeface.create("sans-serif-medium", Typeface.NORMAL)

    /** 幅と高さ（dp）に収まる文字の大きさ（sp）。[maxSp] で入るなら、そのまま返す */
    fun fit(text: String, maxSp: Float, weight: FontWeight, maxWidthDp: Float, maxHeightDp: Float): Float =
        WidgetLayout.fittingTextSp(
            maxSp = maxSp,
            maxWidthDp = maxWidthDp,
            maxHeightDp = maxHeightDp,
            toDp = { sp -> toDp(sp) },
            widthDp = { sp -> widthDp(text, sp, weight) },
        )

    fun widthDp(text: String, sp: Float, weight: FontWeight): Float {
        paint.typeface = when (weight) {
            FontWeight.Bold -> Typeface.DEFAULT_BOLD
            FontWeight.Medium -> medium
            else -> Typeface.DEFAULT
        }
        paint.textSize = toPx(sp)
        return paint.measureText(text) / metrics.density
    }

    /** 1行の高さ（dp） */
    fun lineHeightDp(sp: Float): Float = WidgetLayout.lineHeight(toDp(sp))

    private fun toPx(sp: Float): Float = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, metrics)

    private fun toDp(sp: Float): Float = toPx(sp) / metrics.density
}
