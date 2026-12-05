package com.example.data.repository

import com.example.data.local.SettingsDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val dataStore: SettingsDataStore) {
  val settings: Flow<AppSettings> = dataStore.settingsFlow

  suspend fun updateThemeMode(mode: ThemeMode) = dataStore.setThemeMode(mode)

  suspend fun updateLanguage(language: AppLanguage) = dataStore.setLanguage(language)

  suspend fun updateConfirmBeforeOpeningLinks(enabled: Boolean) =
    dataStore.setConfirmBeforeOpeningLinks(enabled)

  suspend fun updateAutoCopyOnScan(enabled: Boolean) = dataStore.setAutoCopyOnScan(enabled)

  suspend fun updateHapticFeedback(enabled: Boolean) = dataStore.setHapticFeedback(enabled)

  suspend fun updateSaveHistory(enabled: Boolean) = dataStore.setSaveHistory(enabled)
}
