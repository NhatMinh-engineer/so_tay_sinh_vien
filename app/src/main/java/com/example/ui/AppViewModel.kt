package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.SettingsEntity
import com.example.data.repository.StudentNotebookRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppOverviewState(
    val sessionCount: Int = 0,
    val deadlineCount: Int = 0,
    val semesterCount: Int = 0,
    val creditsPerYear: Int = SettingsEntity.DEFAULT_CREDITS_PER_YEAR,
)

class AppViewModel(
    private val repository: StudentNotebookRepository,
) : ViewModel() {

    val overviewState: StateFlow<AppOverviewState> = combine(
        repository.allSessions,
        repository.allDeadlines,
        repository.allSemesters,
        repository.settings,
    ) { sessions, deadlines, semesters, settings ->
        AppOverviewState(
            sessionCount = sessions.size,
            deadlineCount = deadlines.size,
            semesterCount = semesters.size,
            creditsPerYear = settings.creditsPerYear,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppOverviewState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultSettings()
        }
    }

    companion object {
        fun provideFactory(repository: StudentNotebookRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AppViewModel(repository) as T
                }
            }
    }
}
