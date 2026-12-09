package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.gameQuestDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gamequest_prefs"
)

enum class ThemeMode(val label: String) {
    SYSTEM("跟随系统"),
    LIGHT("浅色"),
    DARK("深色")
}

data class ActiveSession(
    val gameId: Long,
    val startedAtMillis: Long
)

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val activeSession: ActiveSession? = null
)

class SessionPreferences(context: Context) {
    private val dataStore = context.applicationContext.gameQuestDataStore

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACTIVE_GAME_ID = longPreferencesKey("active_session_game_id")
        val SESSION_START_MILLIS = longPreferencesKey("active_session_start_millis")
    }

    val settingsFlow: Flow<AppSettings> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
            val mode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.SYSTEM
            val activeId = prefs[Keys.ACTIVE_GAME_ID] ?: -1L
            val startedAt = prefs[Keys.SESSION_START_MILLIS] ?: 0L
            AppSettings(
                themeMode = mode,
                activeSession = if (activeId > 0L) ActiveSession(activeId, startedAt) else null
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun startSession(gameId: Long) {
        dataStore.edit {
            it[Keys.ACTIVE_GAME_ID] = gameId
            it[Keys.SESSION_START_MILLIS] = System.currentTimeMillis()
        }
    }

    suspend fun clearSession() {
        dataStore.edit {
            it[Keys.ACTIVE_GAME_ID] = -1L
            it[Keys.SESSION_START_MILLIS] = 0L
        }
    }
}
