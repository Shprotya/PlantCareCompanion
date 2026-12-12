package com.example.plantcarecompanion.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalTime

/** The app's colour theme: follow the phone, or always light or dark. */
enum class ThemeChoice(val label: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }

/** One DataStore file for the whole app, created on first use. */
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * The user's settings, stored with DataStore Preferences (small key-value pairs,
 * read as a Flow so screens update as soon as a setting changes).
 */
class UserPreferencesRepository(private val context: Context) {

    /** Shake the phone on Plant detail to log watering. On by default. */
    val shakeToWater: Flow<Boolean> =
        context.settingsDataStore.data.map { it[SHAKE_TO_WATER] ?: true }

    suspend fun setShakeToWater(enabled: Boolean) {
        context.settingsDataStore.edit { it[SHAKE_TO_WATER] = enabled }
    }

    /** Light, dark, or the same as the phone (default). Stored as the enum's name. */
    val themeChoice: Flow<ThemeChoice> =
        context.settingsDataStore.data.map { prefs ->
            ThemeChoice.entries.firstOrNull { it.name == prefs[THEME] } ?: ThemeChoice.SYSTEM
        }

    suspend fun setThemeChoice(choice: ThemeChoice) {
        context.settingsDataStore.edit { it[THEME] = choice.name }
    }

    /** Time of the daily watering reminder. Stored as minutes after midnight; 09:00 by default. */
    val reminderTime: Flow<LocalTime> =
        context.settingsDataStore.data.map { prefs ->
            val minutes = prefs[REMINDER_MINUTES] ?: DEFAULT_REMINDER_MINUTES
            LocalTime.of(minutes / 60, minutes % 60)
        }

    suspend fun setReminderTime(time: LocalTime) {
        context.settingsDataStore.edit { it[REMINDER_MINUTES] = time.hour * 60 + time.minute }
    }

    private companion object {
        val SHAKE_TO_WATER = booleanPreferencesKey("shake_to_water")
        val THEME = stringPreferencesKey("theme")
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes")
        const val DEFAULT_REMINDER_MINUTES = 9 * 60
    }
}
