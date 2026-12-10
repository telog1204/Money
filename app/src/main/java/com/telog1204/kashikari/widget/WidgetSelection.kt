package com.telog1204.kashikari.widget

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey

/** ウィジェットごとに保存する設定：大きいときに出すボタンの選択と、背景の透明度 */
object WidgetSelection {
    private val CONFIGURED = booleanPreferencesKey("configured")
    private val SELECTED = stringSetPreferencesKey("selected")
    private val TRANSPARENCY = intPreferencesKey("transparency")

    /** 選んだボタンのキー。まだ選んでいないなら null（すべてを出す） */
    fun read(prefs: Preferences): Set<String>? =
        if (prefs[CONFIGURED] == true) prefs[SELECTED] ?: emptySet() else null

    /** 背景の透明度（%）。まだ選んでいないなら 0（透けない） */
    fun readTransparency(prefs: Preferences): Int = prefs[TRANSPARENCY] ?: 0

    fun write(prefs: MutablePreferences, selection: Set<String>, transparency: Int) {
        prefs[CONFIGURED] = true
        prefs[SELECTED] = selection
        prefs[TRANSPARENCY] = transparency
    }
}
