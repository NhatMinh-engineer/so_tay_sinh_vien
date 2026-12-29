package com.example.ui.screens.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.ClassSessionEntity
import com.example.data.repository.StudentNotebookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionEditorState(
    val editingId: Long? = null,
    val subjectName: String = "",
    val dayOfWeek: Int = ScheduleDay.today().value,
    val startMinute: Int = DEFAULT_START_MINUTE,
    val endMinute: Int = DEFAULT_END_MINUTE,
    val room: String = "",
    val lecturer: String = "",
    val color: Long = ScheduleColors.defaultColor,
    val subjectError: Boolean = false,
    val timeError: Boolean = false,
) {
    val isEditing: Boolean get() = editingId != null

    companion object {
        const val DEFAULT_START_MINUTE = 7 * 60 + 30
        const val DEFAULT_END_MINUTE = 9 * 60
    }
}

data class OverlapWarningState(
    val dayOfWeek: Int,
    val conflictingSessions: List<ClassSessionEntity>,
)

data class ScheduleUiState(
    val selectedDay: Int = ScheduleDay.today().value,
    val sessionsForSelectedDay: List<ClassSessionEntity> = emptyList(),
    val daysWithSessions: Set<Int> = emptySet(),
    val editorState: SessionEditorState? = null,
    val overlapWarning: OverlapWarningState? = null,
    val deleteTarget: ClassSessionEntity? = null,
)

private data class ScheduleDialogState(
    val editorState: SessionEditorState? = null,
    val overlapWarning: OverlapWarningState? = null,
    val deleteTarget: ClassSessionEntity? = null,
)

class ScheduleViewModel(
    private val repository: StudentNotebookRepository,
) : ViewModel() {

    private val selectedDay = MutableStateFlow(ScheduleDay.today().value)
    private val dialogState = MutableStateFlow(ScheduleDialogState())
    private var latestAllSessions: List<ClassSessionEntity> = emptyList()

    val uiState: StateFlow<ScheduleUiState> = combine(
        selectedDay,
        repository.allSessions,
        dialogState,
    ) { day, allSessions, dialogs ->
        latestAllSessions = allSessions
        val sortedForDay = allSessions
            .filter { it.dayOfWeek == day }
            .sortedWith(compareBy<ClassSessionEntity> { it.startMinute }.thenBy { it.endMinute })

        ScheduleUiState(
            selectedDay = day,
            sessionsForSelectedDay = sortedForDay,
            daysWithSessions = allSessions.mapTo(mutableSetOf()) { it.dayOfWeek },
            editorState = dialogs.editorState,
            overlapWarning = dialogs.overlapWarning,
            deleteTarget = dialogs.deleteTarget,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScheduleUiState(),
    )

    fun selectDay(dayOfWeek: Int) {
        selectedDay.value = dayOfWeek
    }

    fun openAddEditor() {
        dialogState.update {
            it.copy(
                editorState = SessionEditorState(dayOfWeek = selectedDay.value),
                overlapWarning = null,
            )
        }
    }

    fun openEditEditor(session: ClassSessionEntity) {
        dialogState.update {
            it.copy(
                editorState = SessionEditorState(
                    editingId = session.id,
                    subjectName = session.subjectName,
                    dayOfWeek = session.dayOfWeek,
                    startMinute = session.startMinute,
                    endMinute = session.endMinute,
                    room = session.room,
                    lecturer = session.lecturer.orEmpty(),
                    color = session.color,
                ),
                overlapWarning = null,
            )
        }
    }

    fun dismissEditor() {
        dialogState.update { it.copy(editorState = null, overlapWarning = null) }
    }

    fun updateSubjectName(value: String) {
        dialogState.update { state ->
            state.copy(
                editorState = state.editorState?.copy(
                    subjectName = value,
                    subjectError = if (value.isNotBlank()) false else state.editorState.subjectError,
                ),
            )
        }
    }

    fun updateDayOfWeek(dayOfWeek: Int) {
        dialogState.update { state ->
            state.copy(editorState = state.editorState?.copy(dayOfWeek = dayOfWeek))
        }
    }

    fun updateStartMinute(minuteOfDay: Int) {
        dialogState.update { state ->
            val current = state.editorState ?: return@update state
            state.copy(
                editorState = current.copy(
                    startMinute = minuteOfDay,
                    timeError = current.timeError && current.endMinute <= minuteOfDay,
                ),
            )
        }
    }

    fun updateEndMinute(minuteOfDay: Int) {
        dialogState.update { state ->
            val current = state.editorState ?: return@update state
            state.copy(
                editorState = current.copy(
                    endMinute = minuteOfDay,
                    timeError = current.timeError && minuteOfDay <= current.startMinute,
                ),
            )
        }
    }

    fun updateRoom(value: String) {
        dialogState.update { state ->
            state.copy(editorState = state.editorState?.copy(room = value))
        }
    }

    fun updateLecturer(value: String) {
        dialogState.update { state ->
            state.copy(editorState = state.editorState?.copy(lecturer = value))
        }
    }

    fun updateColor(color: Long) {
        dialogState.update { state ->
            state.copy(editorState = state.editorState?.copy(color = color))
        }
    }

    fun attemptSave() {
        val editor = dialogState.value.editorState ?: return
        val trimmedSubject = editor.subjectName.trim()
        val hasSubjectError = trimmedSubject.isEmpty()
        val hasTimeError = editor.endMinute <= editor.startMinute

        if (hasSubjectError || hasTimeError) {
            dialogState.update { state ->
                state.copy(
                    editorState = editor.copy(
                        subjectError = hasSubjectError,
                        timeError = hasTimeError,
                    ),
                )
            }
            return
        }

        val overlapping = latestAllSessions
            .filter { other ->
                other.dayOfWeek == editor.dayOfWeek &&
                    other.id != editor.editingId &&
                    editor.startMinute < other.endMinute &&
                    other.startMinute < editor.endMinute
            }
            .sortedBy { it.startMinute }

        if (overlapping.isNotEmpty()) {
            dialogState.update {
                it.copy(
                    overlapWarning = OverlapWarningState(
                        dayOfWeek = editor.dayOfWeek,
                        conflictingSessions = overlapping,
                    ),
                )
            }
            return
        }

        persistEditor(editor)
    }

    fun dismissOverlapWarning() {
        dialogState.update { it.copy(overlapWarning = null) }
    }

    fun confirmSaveWithOverlap() {
        val editor = dialogState.value.editorState ?: return
        persistEditor(editor)
    }

    private fun persistEditor(editor: SessionEditorState) {
        val entity = ClassSessionEntity(
            id = editor.editingId ?: 0L,
            subjectName = editor.subjectName.trim(),
            dayOfWeek = editor.dayOfWeek,
            startMinute = editor.startMinute,
            endMinute = editor.endMinute,
            room = editor.room.trim(),
            lecturer = editor.lecturer.trim().ifEmpty { null },
            color = editor.color,
        )

        selectedDay.value = editor.dayOfWeek
        dialogState.update { it.copy(editorState = null, overlapWarning = null) }

        viewModelScope.launch {
            if (editor.isEditing) {
                repository.updateSession(entity)
            } else {
                repository.insertSession(entity)
            }
        }
    }

    fun requestDelete(session: ClassSessionEntity) {
        dialogState.update { it.copy(deleteTarget = session) }
    }

    fun requestDeleteFromEditor() {
        val editingId = dialogState.value.editorState?.editingId ?: return
        val existing = latestAllSessions.find { it.id == editingId } ?: return
        dialogState.update { it.copy(deleteTarget = existing) }
    }

    fun dismissDelete() {
        dialogState.update { it.copy(deleteTarget = null) }
    }

    fun confirmDelete() {
        val target = dialogState.value.deleteTarget ?: return
        dialogState.update { state ->
            val closeEditor = state.editorState?.editingId == target.id
            state.copy(
                deleteTarget = null,
                editorState = if (closeEditor) null else state.editorState,
                overlapWarning = if (closeEditor) null else state.overlapWarning,
            )
        }
        viewModelScope.launch {
            repository.deleteSession(target)
        }
    }

    companion object {
        fun provideFactory(repository: StudentNotebookRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ScheduleViewModel(repository) as T
                }
            }
    }
}
