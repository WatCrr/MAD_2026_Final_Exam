package com.example.mad_2026_final_exam

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore("preferences")

class Preferences (private val context: Context) {
    companion object {
        val IMPERIAL_TEMPERATURE_KEY = booleanPreferencesKey("IMPERIAL_TEMPERATURE")
        val IMPERIAL_WIND_SPEED_KEY = booleanPreferencesKey("IMPERIAL_WIND_SPEED")
        val DAYS_TO_SHOW_KEY = intPreferencesKey("DAYS_TO_SHOW")
    }

    suspend fun storePreferences (impTemperature: Boolean,
                                  impSpeed: Boolean,
                                  daysToShow: Int) {
        context.dataStore.edit {
            it[IMPERIAL_TEMPERATURE_KEY] = impTemperature
            it[IMPERIAL_WIND_SPEED_KEY] = impSpeed
            it[DAYS_TO_SHOW_KEY] = daysToShow
        }
    }

    val impTemperatureFlow: Flow<Boolean> = context.dataStore.data.map {
        it[IMPERIAL_TEMPERATURE_KEY] ?: false
    }

    val impSpeedFlow: Flow<Boolean> = context.dataStore.data.map {
        it[IMPERIAL_WIND_SPEED_KEY] ?: false
    }

    val daysToShowFlow: Flow<Int> = context.dataStore.data.map {
        it[DAYS_TO_SHOW_KEY] ?: 6
    }
}