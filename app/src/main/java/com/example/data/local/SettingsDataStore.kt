package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "pxio_settings")

class SettingsDataStore(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LANGUAGE = stringPreferencesKey("language")
    val CONFIRM_LINKS = booleanPreferencesKey("confirm_links")
    val AUTO_COPY = booleanPreferencesKey("auto_copy")
    val HAPTICS = booleanPreferencesKey("haptics")
    val SAVE_HISTORY = booleanPreferencesKey("save_history")
  }

  val settingsFlow: Flow<AppSettings> =
    context.settingsDataStore.data.map { prefs ->
      AppSettings(
        themeMode =
          prefs[Keys.THEME_MODE]?.let { name ->
            runCatching { ThemeMode.valueOf(name) }.getOrNull()
          } ?: ThemeMode.SYSTEM,
        language =
          prefs[Keys.LANGUAGE]?.let { name ->
            runCatching { AppLanguage.valueOf(name) }.getOrNull()
          } ?: AppLanguage.SYSTEM,
        confirmBeforeOpeningLinks = prefs[Keys.CONFIRM_LINKS] ?: true,
        autoCopyOnScan = prefs[Keys.AUTO_COPY] ?: false,
        hapticFeedback = prefs[Keys.HAPTICS] ?: true,
        saveHistory = prefs[Keys.SAVE_HISTORY] ?: true,
      )
    }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun setConfirmBeforeOpeningLinks(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.CONFIRM_LINKS] = enabled }
  }

  suspend fun setAutoCopyOnScan(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.AUTO_COPY] = enabled }
  }

  suspend fun setHapticFeedback(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.HAPTICS] = enabled }
  }

  suspend fun setSaveHistory(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.SAVE_HISTORY] = enabled }
  }
}
