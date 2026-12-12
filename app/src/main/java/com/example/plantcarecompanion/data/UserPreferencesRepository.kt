package com.example.plantcarecompanion.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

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

    private companion object {
        val SHAKE_TO_WATER = booleanPreferencesKey("shake_to_water")
    }
}
