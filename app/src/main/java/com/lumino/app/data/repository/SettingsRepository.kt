package com.lumino.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val AFFIRMATION_TIMES = stringSetPreferencesKey("affirmation_times")
        val GRATITUDE_TIME = stringPreferencesKey("gratitude_time")
    }

    val affirmationTimesFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.AFFIRMATION_TIMES] ?: DEFAULT_AFFIRMATION_TIMES
    }

    val gratitudeTimeFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.GRATITUDE_TIME] ?: DEFAULT_GRATITUDE_TIME
    }

    suspend fun setAffirmationTimes(times: Set<String>) {
        context.dataStore.edit { prefs -> prefs[Keys.AFFIRMATION_TIMES] = times }
    }

    suspend fun setGratitudeTime(time: String) {
        context.dataStore.edit { prefs -> prefs[Keys.GRATITUDE_TIME] = time }
    }

    companion object {
        val DEFAULT_AFFIRMATION_TIMES = setOf("08:00", "12:30", "18:00")
        const val DEFAULT_GRATITUDE_TIME = "20:30"
    }
}
