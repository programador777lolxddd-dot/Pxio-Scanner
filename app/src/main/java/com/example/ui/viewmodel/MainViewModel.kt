package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ScanRecordEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.CodeFormat
import com.example.data.model.ParsedScanResult
import com.example.data.model.ScanValueType
import com.example.data.model.ThemeMode
import com.example.data.repository.ScanRepository
import com.example.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HistoryFilter {
  ALL,
  QR,
  BARCODE,
  LINKS,
}

sealed interface HistoryUiState {
  data object Loading : HistoryUiState
  data class Success(
    val allCount: Int,
    val filteredItems: List<ScanRecordEntity>,
    val searchQuery: String,
    val selectedFilter: HistoryFilter,
  ) : HistoryUiState
}

class MainViewModel(
  private val scanRepository: ScanRepository,
  private val settingsRepository: SettingsRepository,
) : ViewModel() {

  val settings: StateFlow<AppSettings> =
    settingsRepository.settings.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = AppSettings(),
    )

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedFilter = MutableStateFlow(HistoryFilter.ALL)
  val selectedFilter: StateFlow<HistoryFilter> = _selectedFilter.asStateFlow()

  private val _lastCapturedPhotoUri = MutableStateFlow<Uri?>(null)
  val lastCapturedPhotoUri: StateFlow<Uri?> = _lastCapturedPhotoUri.asStateFlow()

  val historyUiState: StateFlow<HistoryUiState> =
    combine(
        scanRepository.scanHistory.map { it as List<ScanRecordEntity>? },
        _searchQuery,
        _selectedFilter,
      ) { records, query, filter ->
        if (records == null) {
          HistoryUiState.Loading
        } else {
          val filtered =
            records.filter { record ->
              val matchesFilter =
                when (filter) {
                  HistoryFilter.ALL -> true
                  HistoryFilter.QR -> record.format == CodeFormat.QR_CODE || record.format.isMatrix2D
                  HistoryFilter.BARCODE -> !record.format.isMatrix2D
                  HistoryFilter.LINKS -> record.valueType == ScanValueType.URL || !record.extractedUrl.isNullOrBlank()
                }
              val trimmedQuery = query.trim()
              val matchesQuery =
                trimmedQuery.isEmpty() ||
                  record.displayValue.contains(trimmedQuery, ignoreCase = true) ||
                  record.rawValue.contains(trimmedQuery, ignoreCase = true) ||
                  record.format.label.contains(trimmedQuery, ignoreCase = true)
              matchesFilter && matchesQuery
            }
          HistoryUiState.Success(
            allCount = records.size,
            filteredItems = filtered,
            searchQuery = query,
            selectedFilter = filter,
          )
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState.Loading,
      )

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setFilter(filter: HistoryFilter) {
    _selectedFilter.value = filter
  }

  fun setLastCapturedPhotoUri(uri: Uri?) {
    _lastCapturedPhotoUri.value = uri
  }

  fun saveScanIfEnabled(result: ParsedScanResult) {
    if (!settings.value.saveHistory) return
    viewModelScope.launch { scanRepository.saveScan(result) }
  }

  fun deleteScan(id: Long) {
    viewModelScope.launch { scanRepository.deleteScan(id) }
  }

  fun clearHistory() {
    viewModelScope.launch { scanRepository.clearAll() }
  }

  fun updateThemeMode(mode: ThemeMode) {
    viewModelScope.launch { settingsRepository.updateThemeMode(mode) }
  }

  fun updateLanguage(language: AppLanguage) {
    viewModelScope.launch { settingsRepository.updateLanguage(language) }
  }

  fun updateConfirmBeforeOpeningLinks(enabled: Boolean) {
    viewModelScope.launch { settingsRepository.updateConfirmBeforeOpeningLinks(enabled) }
  }

  fun updateAutoCopyOnScan(enabled: Boolean) {
    viewModelScope.launch { settingsRepository.updateAutoCopyOnScan(enabled) }
  }

  fun updateHapticFeedback(enabled: Boolean) {
    viewModelScope.launch { settingsRepository.updateHapticFeedback(enabled) }
  }

  fun updateSaveHistory(enabled: Boolean) {
    viewModelScope.launch { settingsRepository.updateSaveHistory(enabled) }
  }

  class Factory(
    private val scanRepository: ScanRepository,
    private val settingsRepository: SettingsRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return MainViewModel(scanRepository, settingsRepository) as T
    }
  }
}
