package com.yuzubaby.app.ui.screen.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yuzubaby.app.data.repository.RecordRepository
import com.yuzubaby.app.data.repository.SettingsRepository
import com.yuzubaby.app.util.DateUtils
import com.yuzubaby.app.util.ExportUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val babyName: String = "宝宝",
    val birthDate: Long? = null,
    val darkMode: String = "system", // "system", "on", "off"
    val showClearDialog: Boolean = false,
    val clearDone: Boolean = false,
    val exportDone: Boolean = false,
    val showClearDoneSnackbar: Boolean = false,
    val saveError: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val settingsRepository: SettingsRepository,
    private val recordRepository: RecordRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state

    init {
        viewModelScope.launch {
            val name = settingsRepository.babyName.first()
            val birthDate = settingsRepository.birthDate.first()
            val darkMode = settingsRepository.darkMode.first()
            _state.value = SettingsUiState(
                babyName = name,
                birthDate = birthDate,
                darkMode = darkMode
            )
        }
    }

    fun updateBabyName(name: String) {
        _state.value = _state.value.copy(babyName = name)
    }

    fun updateBirthDate(millis: Long?) {
        _state.value = _state.value.copy(birthDate = millis)
    }

    fun saveBabyInfo() {
        viewModelScope.launch {
            try {
                settingsRepository.saveBabyInfo(
                    name = _state.value.babyName,
                    birthDate = _state.value.birthDate
                )
                _state.value = _state.value.copy(saveError = null)
            } catch (e: Exception) {
                _state.value = _state.value.copy(saveError = e.message ?: "保存失败")
            }
        }
    }

    fun clearSaveError() {
        _state.value = _state.value.copy(saveError = null)
    }

    fun setDarkMode(mode: String) {
        _state.value = _state.value.copy(darkMode = mode)
        viewModelScope.launch {
            settingsRepository.setDarkMode(mode)
        }
    }

    fun exportData() {
        viewModelScope.launch {
            val babyInfo = com.yuzubaby.app.data.model.BabyInfo(
                name = settingsRepository.babyName.first(),
                birthDate = settingsRepository.birthDate.first()
            )
            val records = recordRepository.getAllRecords()
            val json = ExportUtils.buildExportJson(babyInfo, records)
            ExportUtils.copyToClipboard(appContext, json)
            _state.value = _state.value.copy(exportDone = true)
        }
    }

    fun showClearConfirmation() {
        _state.value = _state.value.copy(showClearDialog = true)
    }

    fun dismissClearDialog() {
        _state.value = _state.value.copy(showClearDialog = false)
    }

    fun clearAllData() {
        viewModelScope.launch {
            recordRepository.deleteAll()
            settingsRepository.saveBabyInfo("宝宝", null)
            settingsRepository.setDarkMode("system")
            _state.value = _state.value.copy(
                showClearDialog = false,
                clearDone = true,
                showClearDoneSnackbar = true,
                babyName = "宝宝",
                birthDate = null,
                darkMode = "system"
            )
        }
    }

    fun dismissSnackbar() {
        _state.value = _state.value.copy(showClearDoneSnackbar = false)
    }

    fun clearExportDone() {
        _state.value = _state.value.copy(exportDone = false)
    }
}
