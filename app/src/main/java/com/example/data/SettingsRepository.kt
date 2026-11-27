package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_shield_settings")

class SettingsRepository(private val context: Context) {
    companion object {
        // Matches requested local storage key name: openai_api_key
        val OPENAI_API_KEY = stringPreferencesKey("openai_api_key")
    }

    val openAiApiKeyFlow: Flow<String> = context.settingsDataStore.data.map { prefs ->
        prefs[OPENAI_API_KEY].orEmpty()
    }

    suspend fun saveOpenAiApiKey(apiKey: String) {
        val sanitized = apiKey.trim()
        context.settingsDataStore.edit { prefs ->
            if (sanitized.isEmpty()) {
                prefs.remove(OPENAI_API_KEY)
            } else {
                prefs[OPENAI_API_KEY] = sanitized
            }
        }
    }

    suspend fun clearOpenAiApiKey() {
        context.settingsDataStore.edit { prefs ->
            prefs.remove(OPENAI_API_KEY)
        }
    }
}
