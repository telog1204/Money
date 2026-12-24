package com.telog1204.kashikari.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.telog1204.kashikari.domain.NotificationFrequency
import com.telog1204.kashikari.domain.NotificationSchedule
import com.telog1204.kashikari.domain.NotificationSettings
import com.telog1204.kashikari.domain.NotificationTiming
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.ZoneId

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

    /** 定期通知の設定 */
    val notificationSettings: Flow<NotificationSettings> =
        dataStore.data.map { readNotification(it) }.distinctUntilChanged()

    suspend fun updateNotification(transform: (NotificationSettings) -> NotificationSettings) {
        dataStore.edit { prefs ->
            val old = readNotification(prefs)
            val new = transform(old)
            prefs[NOTIFICATION_ENABLED] = new.enabled
            prefs[NOTIFICATION_FREQUENCY] = new.timing.frequency.name
            prefs[NOTIFICATION_DAY_OF_WEEK] = new.timing.dayOfWeek.name
            prefs[NOTIFICATION_DAY_OF_MONTH] = new.timing.dayOfMonth
            prefs[NOTIFICATION_HOUR] = new.timing.hour
            prefs[NOTIFICATION_MINUTE] = new.timing.minute
            prefs[NOTIFICATION_SKIP_ZERO] = new.skipZero
            // オン・オフやタイミングを変えたら、前の設定で決めた予定は使わない
            if (new.enabled != old.enabled || new.timing != old.timing) prefs.remove(NOTIFICATION_SCHEDULED_AT)
        }
    }

    /** 次に通知する日時を決めて保存し、それを返す。定期通知がオフなら null */
    suspend fun scheduleNotification(now: Long, zone: ZoneId): Long? = dataStore.edit { prefs ->
        val settings = readNotification(prefs)
        if (settings.enabled) {
            prefs[NOTIFICATION_SCHEDULED_AT] = NotificationSchedule.target(
                timing = settings.timing,
                now = now,
                zone = zone,
                scheduledAt = prefs[NOTIFICATION_SCHEDULED_AT],
                notifiedAt = prefs[NOTIFICATION_NOTIFIED_AT],
            )
        } else {
            prefs.remove(NOTIFICATION_SCHEDULED_AT)
        }
    }[NOTIFICATION_SCHEDULED_AT]

    /**
     * [scheduledAt] の予定を通知済みにする。これから通知するなら true。
     * 同じ予定のアラームが2つ届いても、true になるのは1回だけ。
     * 2つ目が届く途中で次の予定に入れ替わることもあるので、まだ時刻が来ていない予定は受け付けない。
     */
    suspend fun takeNotification(scheduledAt: Long, now: Long): Boolean {
        var taken = false
        dataStore.edit { prefs ->
            taken = scheduledAt <= now && prefs[NOTIFICATION_SCHEDULED_AT] == scheduledAt
            if (taken) {
                prefs.remove(NOTIFICATION_SCHEDULED_AT)
                prefs[NOTIFICATION_NOTIFIED_AT] = scheduledAt
            }
        }
        return taken
    }

    private fun readNotification(prefs: Preferences): NotificationSettings {
        val default = NotificationSettings()
        return NotificationSettings(
            enabled = prefs[NOTIFICATION_ENABLED] ?: default.enabled,
            timing = NotificationTiming(
                frequency = NotificationFrequency.entries.find { it.name == prefs[NOTIFICATION_FREQUENCY] }
                    ?: default.timing.frequency,
                dayOfWeek = NotificationTiming.WEEKDAYS.find { it.name == prefs[NOTIFICATION_DAY_OF_WEEK] }
                    ?: default.timing.dayOfWeek,
                dayOfMonth = prefs[NOTIFICATION_DAY_OF_MONTH] ?: default.timing.dayOfMonth,
                hour = prefs[NOTIFICATION_HOUR] ?: default.timing.hour,
                minute = prefs[NOTIFICATION_MINUTE] ?: default.timing.minute,
            ),
            skipZero = prefs[NOTIFICATION_SKIP_ZERO] ?: default.skipZero,
        )
    }

    private companion object {
        val SHORTCUT_PRESET_IDS = stringSetPreferencesKey("shortcut_preset_ids")

        val NOTIFICATION_ENABLED = booleanPreferencesKey("notification_enabled")
        val NOTIFICATION_FREQUENCY = stringPreferencesKey("notification_frequency")
        val NOTIFICATION_DAY_OF_WEEK = stringPreferencesKey("notification_day_of_week")
        val NOTIFICATION_DAY_OF_MONTH = intPreferencesKey("notification_day_of_month")
        val NOTIFICATION_HOUR = intPreferencesKey("notification_hour")
        val NOTIFICATION_MINUTE = intPreferencesKey("notification_minute")
        val NOTIFICATION_SKIP_ZERO = booleanPreferencesKey("notification_skip_zero")

        /** 登録してある予定のうち、まだ通知していないもの */
        val NOTIFICATION_SCHEDULED_AT = longPreferencesKey("notification_scheduled_at")

        /** 最後に通知した予定 */
        val NOTIFICATION_NOTIFIED_AT = longPreferencesKey("notification_notified_at")
    }
}
