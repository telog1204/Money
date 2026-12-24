package com.telog1204.kashikari

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.domain.MoneyFormat
import com.telog1204.kashikari.domain.ShortcutRules
import com.telog1204.kashikari.ui.components.drawableRes
import com.telog1204.kashikari.ui.quick.QuickRecordActivity

/**
 * アイコンを長押ししたときのメニューに出すショートカット（設計書 10章）。
 * ボタンの名前・アイコン・色・選択・並び順が変わるたびに作り直す。
 */
object ShortcutPublisher {
    private const val DELETED_MESSAGE = "このボタンは削除されました"

    fun shortcutId(presetId: Long): String = "preset-$presetId"

    fun publish(context: Context, presets: List<Preset>, selection: Set<Long>) {
        try {
            val byId = presets.associateBy { it.id }
            val dynamic = ShortcutRules.selected(presets.map { it.id }, selection)
                .mapIndexed { rank, id -> build(context, byId.getValue(id), rank) }
            ShortcutManagerCompat.setDynamicShortcuts(context, dynamic)

            // ホーム画面にピン留めされたショートカットも、名前やアイコンの変更に合わせる
            val existing = presets.associateBy { shortcutId(it.id) }
            val dynamicIds = dynamic.map { it.id }.toSet()
            val pinned = ShortcutManagerCompat.getShortcuts(context, ShortcutManagerCompat.FLAG_MATCH_PINNED)
            val toUpdate = pinned.filter { it.id in existing && it.id !in dynamicIds }
                .map { build(context, existing.getValue(it.id), 0) }
            if (toUpdate.isNotEmpty()) ShortcutManagerCompat.updateShortcuts(context, toUpdate)

            // 削除したボタンのピン留めは、アプリからは消せないので押せない状態にする
            val deleted = pinned.map { it.id }.filter { it !in existing }
            if (deleted.isNotEmpty()) ShortcutManagerCompat.disableShortcuts(context, deleted, DELETED_MESSAGE)
        } catch (e: IllegalStateException) {
            // 回数の制限などで更新できなかった。次の変更のときに作り直される
        } catch (e: IllegalArgumentException) {
            // 同上
        }
    }

    private fun build(context: Context, preset: Preset, rank: Int): ShortcutInfoCompat {
        val longLabel = if (preset.askAmountEachTime || preset.amount == null) {
            preset.name
        } else {
            "${preset.name} ${MoneyFormat.plain(preset.amount)}"
        }
        val intent = QuickRecordActivity.intent(context, preset.id).setAction(Intent.ACTION_VIEW)
        return ShortcutInfoCompat.Builder(context, shortcutId(preset.id))
            .setShortLabel(preset.name)
            .setLongLabel(longLabel)
            .setIcon(icon(context, preset))
            .setIntent(intent)
            .setRank(rank)
            .build()
    }

    /**
     * ボタンの色の丸に、ボタンのアイコンを入れた画像（アダプティブアイコン）。
     * 画像として渡すのでスマホのモードの切り替えには合わせられず、いつもライトモードの色で描く。
     */
    private fun icon(context: Context, preset: Preset): IconCompat {
        val density = context.resources.displayMetrics.density
        // アダプティブアイコンは 108dp 四方で、中央の 72dp が見える部分
        val size = (108 * density).toInt()
        val iconSize = (44 * density).toInt()
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(preset.color.background.toInt())
        ContextCompat.getDrawable(context, preset.icon.drawableRes)?.mutate()?.let { drawable ->
            drawable.setTint(preset.color.content.toInt())
            val offset = (size - iconSize) / 2
            drawable.setBounds(offset, offset, offset + iconSize, offset + iconSize)
            drawable.draw(canvas)
        }
        return IconCompat.createWithAdaptiveBitmap(bitmap)
    }
}
