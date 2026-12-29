package com.example.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.ClassSessionEntity
import com.example.data.local.entity.DeadlineEntity
import com.example.data.repository.StudentNotebookRepository
import com.example.ui.screens.grades.CumulativeSummary
import com.example.ui.screens.grades.GradeCalculator
import com.example.ui.screens.schedule.ScheduleDay
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HomeUiState(
    val nowMillis: Long = System.currentTimeMillis(),
    val hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
    val todayDay: ScheduleDay = ScheduleDay.today(),
    val dateFormatted: String = formatTodayDate(System.currentTimeMillis()),
    val todaySessions: List<ClassSessionEntity> = emptyList(),
    val ongoingSessionId: Long? = null,
    val upcomingSessionId: Long? = null,
    val topDeadlines: List<DeadlineEntity> = emptyList(),
    val cumulativeSummary: CumulativeSummary = CumulativeSummary(
        hasAnyCourses = false,
        gpa = null,
        accumulatedCredits = 0,
        rank = null,
        warning = null,
        semesterSummaries = emptyList(),
    ),
)

private fun formatTodayDate(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(millis))

class HomeViewModel(
    repository: StudentNotebookRepository,
) : ViewModel() {

    private val nowMillis = MutableStateFlow(System.currentTimeMillis())

    private val gradeSummaryFlow = combine(
        repository.allSemesters,
        repository.allCourses,
        repository.settings,
    ) { semesters, courses, settings ->
        GradeCalculator.calculateCumulativeSummary(
            semesters = semesters,
            allCourses = courses,
            creditsPerYear = settings.creditsPerYear,
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(
        repository.allSessions,
        repository.upcomingDeadlines,
        gradeSummaryFlow,
        nowMillis,
    ) { allSessions, upcomingDeadlines, gradeSummary, now ->
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val nowMinuteOfDay = hour * 60 + minute
        val today = ScheduleDay.fromValue(
            when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                else -> 7
            },
        )

        val todaySessions = allSessions
            .filter { it.dayOfWeek == today.value }
            .sortedWith(compareBy<ClassSessionEntity> { it.startMinute }.thenBy { it.endMinute })

        val ongoingSession = todaySessions.firstOrNull {
            nowMinuteOfDay >= it.startMinute && nowMinuteOfDay < it.endMinute
        }
        val upcomingSession = todaySessions.firstOrNull { it.startMinute > nowMinuteOfDay }

        val topDeadlines = upcomingDeadlines
            .sortedBy { it.dueAt }
            .take(3)

        HomeUiState(
            nowMillis = now,
            hourOfDay = hour,
            todayDay = today,
            dateFormatted = formatTodayDate(now),
            todaySessions = todaySessions,
            ongoingSessionId = ongoingSession?.id,
            upcomingSessionId = upcomingSession?.id,
            topDeadlines = topDeadlines,
            cumulativeSummary = gradeSummary,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    init {
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                nowMillis.value = System.currentTimeMillis()
            }
        }
    }

    fun refreshNow() {
        nowMillis.value = System.currentTimeMillis()
    }

    companion object {
        fun provideFactory(repository: StudentNotebookRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(repository) as T
                }
            }
    }
}
