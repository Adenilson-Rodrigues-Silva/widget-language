package com.englshwidget.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.map

class PreferencesManager(private val context: Context) {
    companion object {
        val FREQUENCY_KEY = stringPreferencesKey("update_frequency")
        val LANGUAGE_KEY = stringPreferencesKey("selected_language")
    }

    val frequencyFlow = context.dataStore.data.map { preferences ->
        preferences[FREQUENCY_KEY] ?: "1"
    }

    val languageFlow = context.dataStore.data.map { preferences ->
        preferences[LANGUAGE_KEY] ?: "en"
    }

    suspend fun saveFrequency(frequency: String) {
        context.dataStore.edit { preferences ->
            preferences[FREQUENCY_KEY] = frequency
        }
    }

    suspend fun saveLanguage(language: String) {
        context.dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = language
        }
    }
}
