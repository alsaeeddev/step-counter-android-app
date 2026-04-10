package com.alsaeeddev.stepcount.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "step_count_prefs")

class StepDataStore(private val context: Context) {

    companion object {
        val STEPS_KEY = intPreferencesKey("steps")
        val LAST_RESET_TIME_KEY = longPreferencesKey("last_reset_time")
    }

    val stepsFlow: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[STEPS_KEY] ?: 0
        }

    suspend fun saveSteps(steps: Int) {
        context.dataStore.edit { preferences ->
            preferences[STEPS_KEY] = steps
        }
    }

    suspend fun resetSteps() {
        context.dataStore.edit { preferences ->
            preferences[STEPS_KEY] = 0
            preferences[LAST_RESET_TIME_KEY] = System.currentTimeMillis()
        }
    }

    suspend fun checkDailyReset() {
        context.dataStore.edit { preferences ->
            val lastReset = preferences[LAST_RESET_TIME_KEY] ?: 0L
            if (isNewDay(lastReset)) {
                preferences[STEPS_KEY] = 0
                preferences[LAST_RESET_TIME_KEY] = System.currentTimeMillis()
            }
        }
    }

    private fun isNewDay(lastReset: Long): Boolean {
        if (lastReset == 0L) return false
        val lastResetCalendar = Calendar.getInstance().apply { timeInMillis = lastReset }
        val nowCalendar = Calendar.getInstance()
        return lastResetCalendar.get(Calendar.DAY_OF_YEAR) != nowCalendar.get(Calendar.DAY_OF_YEAR) ||
                lastResetCalendar.get(Calendar.YEAR) != nowCalendar.get(Calendar.YEAR)
    }
}
