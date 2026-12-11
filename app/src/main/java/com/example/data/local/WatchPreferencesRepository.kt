package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.watchPrefsDataStore by preferencesDataStore(name = "vitalpet_watch_prefs")

enum class WatchFaceStyle(val label: String) {
    NEBULA("Nebula"),
    MINIMAL("Minimal"),
    VITAL("Vital Ring")
}

data class WatchPreferences(
    val notificationsEnabled: Boolean = true,
    val reminderIntervalHours: Int = 2,
    val bridgedWatchActionsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val stepSensorEnabled: Boolean = false,
    val watchFaceStyle: WatchFaceStyle = WatchFaceStyle.NEBULA,
    val stepBaseline: Int = -1,
    val stepBaselineDate: String = ""
)

class WatchPreferencesRepository(private val context: Context) {

    private object Keys {
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REMINDER_INTERVAL_HOURS = intPreferencesKey("reminder_interval_hours")
        val BRIDGED_WATCH_ACTIONS = booleanPreferencesKey("bridged_watch_actions")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val STEP_SENSOR_ENABLED = booleanPreferencesKey("step_sensor_enabled")
        val WATCH_FACE_STYLE = stringPreferencesKey("watch_face_style")
        val STEP_BASELINE = intPreferencesKey("step_baseline")
        val STEP_BASELINE_DATE = stringPreferencesKey("step_baseline_date")
    }

    val preferences: Flow<WatchPreferences> = context.watchPrefsDataStore.data.map { prefs ->
        val styleName = prefs[Keys.WATCH_FACE_STYLE] ?: WatchFaceStyle.NEBULA.name
        WatchPreferences(
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            reminderIntervalHours = prefs[Keys.REMINDER_INTERVAL_HOURS] ?: 2,
            bridgedWatchActionsEnabled = prefs[Keys.BRIDGED_WATCH_ACTIONS] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            stepSensorEnabled = prefs[Keys.STEP_SENSOR_ENABLED] ?: false,
            watchFaceStyle = WatchFaceStyle.entries.firstOrNull { it.name == styleName }
                ?: WatchFaceStyle.NEBULA,
            stepBaseline = prefs[Keys.STEP_BASELINE] ?: -1,
            stepBaselineDate = prefs[Keys.STEP_BASELINE_DATE] ?: ""
        )
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.watchPrefsDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setReminderIntervalHours(hours: Int) {
        context.watchPrefsDataStore.edit { it[Keys.REMINDER_INTERVAL_HOURS] = hours.coerceIn(1, 6) }
    }

    suspend fun setBridgedWatchActions(enabled: Boolean) {
        context.watchPrefsDataStore.edit { it[Keys.BRIDGED_WATCH_ACTIONS] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.watchPrefsDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setStepSensorEnabled(enabled: Boolean) {
        context.watchPrefsDataStore.edit { it[Keys.STEP_SENSOR_ENABLED] = enabled }
    }

    suspend fun setWatchFaceStyle(style: WatchFaceStyle) {
        context.watchPrefsDataStore.edit { it[Keys.WATCH_FACE_STYLE] = style.name }
    }

    suspend fun updateStepBaseline(baseline: Int, dateKey: String) {
        context.watchPrefsDataStore.edit {
            it[Keys.STEP_BASELINE] = baseline
            it[Keys.STEP_BASELINE_DATE] = dateKey
        }
    }
}
