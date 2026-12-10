package com.example.my_uth_todo.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

object SettingsDataStore {
    private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
    private val THEME_STYLE_KEY = stringPreferencesKey("theme_style")

    fun getDarkModeFlow(context: Context): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[DARK_MODE_KEY] ?: false
        }
    }

    suspend fun saveDarkMode(context: Context, isDarkMode: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = isDarkMode
        }
    }

    fun getThemeStyleFlow(context: Context): Flow<String> {
        return context.dataStore.data.map { preferences ->
            preferences[THEME_STYLE_KEY] ?: "default"
        }
    }

    suspend fun saveThemeStyle(context: Context, style: String) {
        context.dataStore.edit { preferences ->
            preferences[THEME_STYLE_KEY] = style
        }
    }
}
