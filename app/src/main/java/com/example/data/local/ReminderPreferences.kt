package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.reminderDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "g5_reminder_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

data class ReminderSettings(
    val enabled: Boolean = true,
    val hour: Int = 19,
    val minute: Int = 0,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val bgMusicEnabled: Boolean = false,
    val teasingEnabled: Boolean = true
)

class ReminderPreferences(private val context: Context) {
    private object Keys {
        val ENABLED = booleanPreferencesKey("reminder_enabled")
        val HOUR = intPreferencesKey("reminder_hour")
        val MINUTE = intPreferencesKey("reminder_minute")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val BG_MUSIC_ENABLED = booleanPreferencesKey("bg_music_enabled")
        val TEASING_ENABLED = booleanPreferencesKey("teasing_enabled")
    }

    val settingsFlow: Flow<ReminderSettings> = context.reminderDataStore.data.map { prefs ->
        ReminderSettings(
            enabled = prefs[Keys.ENABLED] ?: true,
            hour = prefs[Keys.HOUR] ?: 19,
            minute = prefs[Keys.MINUTE] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            bgMusicEnabled = prefs[Keys.BG_MUSIC_ENABLED] ?: false,
            teasingEnabled = prefs[Keys.TEASING_ENABLED] ?: true
        )
    }

    suspend fun getSettings(): ReminderSettings = settingsFlow.first()

    suspend fun saveSettings(enabled: Boolean, hour: Int, minute: Int) {
        context.reminderDataStore.edit { prefs ->
            prefs[Keys.ENABLED] = enabled
            prefs[Keys.HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.reminderDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.reminderDataStore.edit { prefs ->
            prefs[Keys.VIBRATION_ENABLED] = enabled
        }
    }

    suspend fun setBgMusicEnabled(enabled: Boolean) {
        context.reminderDataStore.edit { prefs ->
            prefs[Keys.BG_MUSIC_ENABLED] = enabled
        }
    }

    suspend fun setTeasingEnabled(enabled: Boolean) {
        context.reminderDataStore.edit { prefs ->
            prefs[Keys.TEASING_ENABLED] = enabled
        }
    }
}
