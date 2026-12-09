package com.telog1204.kashikari.widget

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey

/** ウィジェットごとに保存する、大きいときに出すボタンの選択 */
object WidgetSelection {
    private val CONFIGURED = booleanPreferencesKey("configured")
    private val SELECTED = stringSetPreferencesKey("selected")

    /** 選んだボタンのキー。まだ選んでいないなら null（すべてを出す） */
    fun read(prefs: Preferences): Set<String>? =
        if (prefs[CONFIGURED] == true) prefs[SELECTED] ?: emptySet() else null

    fun write(prefs: MutablePreferences, selection: Set<String>) {
        prefs[CONFIGURED] = true
        prefs[SELECTED] = selection
    }
}
