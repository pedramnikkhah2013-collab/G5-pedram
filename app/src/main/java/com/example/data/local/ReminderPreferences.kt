package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.G5GameConfig
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.reminderDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "g5_reminder_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

data class ReminderSettings(
    val enabled: Boolean = G5GameConfig.DEFAULT_REMINDER_ENABLED,
    val hour: Int = G5GameConfig.DEFAULT_REMINDER_HOUR,
    val minute: Int = G5GameConfig.DEFAULT_REMINDER_MINUTE,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val bgMusicEnabled: Boolean = false,
    val teasingEnabled: Boolean = true,
    val dataVersion: Int = ReminderPreferences.CURRENT_DATA_VERSION
)

class ReminderPreferences(private val context: Context) {
    companion object {
        const val CURRENT_DATA_VERSION = 1
    }

    private object Keys {
        val DATA_VERSION = intPreferencesKey("reminder_data_version")
        val ENABLED = booleanPreferencesKey("reminder_enabled")
        val HOUR = intPreferencesKey("reminder_hour")
        val MINUTE = intPreferencesKey("reminder_minute")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val BG_MUSIC_ENABLED = booleanPreferencesKey("bg_music_enabled")
        val TEASING_ENABLED = booleanPreferencesKey("teasing_enabled")
    }

    val settingsFlow: Flow<ReminderSettings> = context.reminderDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            ReminderSettings(
                enabled = prefs[Keys.ENABLED] ?: G5GameConfig.DEFAULT_REMINDER_ENABLED,
                hour = (prefs[Keys.HOUR] ?: G5GameConfig.DEFAULT_REMINDER_HOUR).coerceIn(0, 23),
                minute = (prefs[Keys.MINUTE] ?: G5GameConfig.DEFAULT_REMINDER_MINUTE).coerceIn(0, 59),
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
                bgMusicEnabled = prefs[Keys.BG_MUSIC_ENABLED] ?: false,
                teasingEnabled = prefs[Keys.TEASING_ENABLED] ?: true,
                dataVersion = prefs[Keys.DATA_VERSION] ?: 0
            )
        }

    suspend fun getSettings(): ReminderSettings = settingsFlow.first()

    suspend fun ensureMigrated(): Int {
        var version = CURRENT_DATA_VERSION
        context.reminderDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            version = prefs[Keys.DATA_VERSION] ?: CURRENT_DATA_VERSION
        }
        return version
    }

    internal suspend fun resetAllForTesting() {
        context.reminderDataStore.edit { it.clear() }
    }

    private fun sanitizeAndMigrate(prefs: MutablePreferences) {
        prefs[Keys.HOUR]?.let { h ->
            val clamped = h.coerceIn(0, 23)
            if (clamped != h) prefs[Keys.HOUR] = clamped
        }
        prefs[Keys.MINUTE]?.let { m ->
            val clamped = m.coerceIn(0, 59)
            if (clamped != m) prefs[Keys.MINUTE] = clamped
        }
        if ((prefs[Keys.DATA_VERSION] ?: 0) < CURRENT_DATA_VERSION) {
            prefs[Keys.DATA_VERSION] = CURRENT_DATA_VERSION
        }
    }

    suspend fun saveSettings(enabled: Boolean, hour: Int, minute: Int) {
        context.reminderDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            prefs[Keys.ENABLED] = enabled
            prefs[Keys.HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.reminderDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.reminderDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            prefs[Keys.VIBRATION_ENABLED] = enabled
        }
    }

    suspend fun setBgMusicEnabled(enabled: Boolean) {
        context.reminderDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            prefs[Keys.BG_MUSIC_ENABLED] = enabled
        }
    }

    suspend fun setTeasingEnabled(enabled: Boolean) {
        context.reminderDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            prefs[Keys.TEASING_ENABLED] = enabled
        }
    }
}
