package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by
  preferencesDataStore(name = "logit_notes_prefs")

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val THEME_MODE = intPreferencesKey("theme_mode")
    val SORT_NEWEST = booleanPreferencesKey("sort_newest_first")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      UserPreferences(
        themeMode = ThemeMode.fromCode(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.code),
        sortNewestFirst = prefs[Keys.SORT_NEWEST] ?: true,
      )
    }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.code }
  }

  suspend fun setSortNewestFirst(newestFirst: Boolean) {
    context.dataStore.edit { it[Keys.SORT_NEWEST] = newestFirst }
  }
}
