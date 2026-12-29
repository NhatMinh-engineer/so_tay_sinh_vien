package com.example.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.SettingsEntity
import com.example.data.repository.StudentNotebookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val creditsPerYearInput: String = SettingsEntity.DEFAULT_CREDITS_PER_YEAR.toString(),
    val creditsError: Boolean = false,
    val savedSuccess: Boolean = false,
)

class SettingsViewModel(
    private val repository: StudentNotebookRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val current = repository.settings.first()
            _uiState.update {
                it.copy(creditsPerYearInput = current.creditsPerYear.toString())
            }
        }
    }

    fun updateCreditsInput(value: String) {
        _uiState.update {
            it.copy(
                creditsPerYearInput = value,
                creditsError = false,
                savedSuccess = false,
            )
        }
    }

    fun saveCreditsPerYear() {
        val parsed = _uiState.value.creditsPerYearInput.trim().toIntOrNull()
        if (parsed == null || parsed <= 0) {
            _uiState.update { it.copy(creditsError = true, savedSuccess = false) }
            return
        }
        _uiState.update {
            it.copy(
                creditsPerYearInput = parsed.toString(),
                creditsError = false,
                savedSuccess = true,
            )
        }
        viewModelScope.launch {
            repository.updateCreditsPerYear(parsed)
        }
    }

    companion object {
        fun provideFactory(repository: StudentNotebookRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(repository) as T
                }
            }
    }
}
