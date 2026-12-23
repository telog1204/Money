package com.telog1204.kashikari.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** アプリの設定（DataStore に保存する） */
class SettingsRepository(context: Context) {
    private val dataStore = context.applicationContext.settingsDataStore

    /** ショートカットに出すボタンの id */
    val shortcutPresetIds: Flow<Set<Long>> = dataStore.data.map { prefs ->
        prefs[SHORTCUT_PRESET_IDS].orEmpty().mapNotNullTo(mutableSetOf()) { it.toLongOrNull() }
    }

    suspend fun setShortcutPresetIds(ids: Set<Long>) {
        dataStore.edit { it[SHORTCUT_PRESET_IDS] = ids.mapTo(mutableSetOf()) { id -> id.toString() } }
    }

    private companion object {
        val SHORTCUT_PRESET_IDS = stringSetPreferencesKey("shortcut_preset_ids")
    }
}
