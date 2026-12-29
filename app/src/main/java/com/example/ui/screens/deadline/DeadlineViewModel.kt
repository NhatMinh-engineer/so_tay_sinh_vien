package com.example.ui.screens.deadline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.DeadlineEntity
import com.example.data.local.entity.DeadlineType
import com.example.data.repository.StudentNotebookRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeadlineEditorState(
    val editingId: Long? = null,
    val title: String = "",
    val type: DeadlineType = DeadlineType.BAI_TAP,
    val subjectName: String = "",
    val dueAtMillis: Long = defaultDueAtMillis(),
    val note: String = "",
    val isDone: Boolean = false,
    val titleError: Boolean = false,
) {
    val isEditing: Boolean get() = editingId != null
}

data class DeadlineUiState(
    val selectedFilter: DeadlineFilter = DeadlineFilter.PENDING,
    val deadlines: List<DeadlineEntity> = emptyList(),
    val pendingCount: Int = 0,
    val doneCount: Int = 0,
    val allCount: Int = 0,
    val subjectSuggestions: List<String> = emptyList(),
    val nowMillis: Long = System.currentTimeMillis(),
    val editorState: DeadlineEditorState? = null,
    val deleteTarget: DeadlineEntity? = null,
)

private data class DeadlineDialogState(
    val editorState: DeadlineEditorState? = null,
    val deleteTarget: DeadlineEntity? = null,
)

class DeadlineViewModel(
    private val repository: StudentNotebookRepository,
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(DeadlineFilter.PENDING)
    private val nowMillis = MutableStateFlow(System.currentTimeMillis())
    private val dialogState = MutableStateFlow(DeadlineDialogState())
    private var latestDeadlines: List<DeadlineEntity> = emptyList()

    val uiState: StateFlow<DeadlineUiState> = combine(
        repository.allDeadlines,
        repository.allSessions,
        selectedFilter,
        nowMillis,
        dialogState,
    ) { allDeadlines, allSessions, filter, now, dialogs ->
        latestDeadlines = allDeadlines
        val sortedAll = allDeadlines.sortedBy { it.dueAt }
        val filtered = when (filter) {
            DeadlineFilter.PENDING -> sortedAll.filter { !it.isDone }
            DeadlineFilter.DONE -> sortedAll.filter { it.isDone }
            DeadlineFilter.ALL -> sortedAll
        }
        val pendingCount = allDeadlines.count { !it.isDone }
        val doneCount = allDeadlines.size - pendingCount
        val suggestions = buildSet {
            allSessions.forEach { if (it.subjectName.isNotBlank()) add(it.subjectName.trim()) }
            allDeadlines.forEach { if (it.subjectName.isNotBlank()) add(it.subjectName.trim()) }
        }.sorted()

        DeadlineUiState(
            selectedFilter = filter,
            deadlines = filtered,
            pendingCount = pendingCount,
            doneCount = doneCount,
            allCount = allDeadlines.size,
            subjectSuggestions = suggestions,
            nowMillis = now,
            editorState = dialogs.editorState,
            deleteTarget = dialogs.deleteTarget,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DeadlineUiState(),
    )

    init {
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                nowMillis.value = System.currentTimeMillis()
            }
        }
    }

    fun selectFilter(filter: DeadlineFilter) {
        selectedFilter.value = filter
    }

    fun toggleDone(deadline: DeadlineEntity) {
        viewModelScope.launch {
            repository.setDeadlineDone(deadline.id, !deadline.isDone)
        }
    }

    fun openAddEditor() {
        nowMillis.value = System.currentTimeMillis()
        dialogState.update {
            it.copy(
                editorState = DeadlineEditorState(
                    dueAtMillis = defaultDueAtMillis(nowMillis.value),
                ),
            )
        }
    }

    fun openEditEditor(deadline: DeadlineEntity) {
        nowMillis.value = System.currentTimeMillis()
        dialogState.update {
            it.copy(
                editorState = DeadlineEditorState(
                    editingId = deadline.id,
                    title = deadline.title,
                    type = deadline.type,
                    subjectName = deadline.subjectName,
                    dueAtMillis = deadline.dueAt,
                    note = deadline.note,
                    isDone = deadline.isDone,
                ),
            )
        }
    }

    fun dismissEditor() {
        dialogState.update { it.copy(editorState = null) }
    }

    fun updateTitle(value: String) {
        dialogState.update { state ->
            state.copy(
                editorState = state.editorState?.copy(
                    title = value,
                    titleError = if (value.isNotBlank()) false else state.editorState.titleError,
                ),
            )
        }
    }

    fun updateType(type: DeadlineType) {
        dialogState.update { state ->
            state.copy(editorState = state.editorState?.copy(type = type))
        }
    }

    fun updateSubjectName(value: String) {
        dialogState.update { state ->
            state.copy(editorState = state.editorState?.copy(subjectName = value))
        }
    }

    fun updateDueDate(selectedUtcDateMillis: Long) {
        dialogState.update { state ->
            val current = state.editorState ?: return@update state
            val cal = java.util.Calendar.getInstance().apply { timeInMillis = current.dueAtMillis }
            val updated = combineUtcDateAndLocalTime(
                selectedUtcDateMillis = selectedUtcDateMillis,
                hour = cal.get(java.util.Calendar.HOUR_OF_DAY),
                minute = cal.get(java.util.Calendar.MINUTE),
            )
            state.copy(editorState = current.copy(dueAtMillis = updated))
        }
    }

    fun updateDueTime(hour: Int, minute: Int) {
        dialogState.update { state ->
            val current = state.editorState ?: return@update state
            val updated = combineUtcDateAndLocalTime(
                selectedUtcDateMillis = toUtcDatePickerMillis(current.dueAtMillis),
                hour = hour,
                minute = minute,
            )
            state.copy(editorState = current.copy(dueAtMillis = updated))
        }
    }

    fun updateNote(value: String) {
        dialogState.update { state ->
            state.copy(editorState = state.editorState?.copy(note = value))
        }
    }

    fun updateDone(isDone: Boolean) {
        dialogState.update { state ->
            state.copy(editorState = state.editorState?.copy(isDone = isDone))
        }
    }

    fun attemptSave() {
        val editor = dialogState.value.editorState ?: return
        val trimmedTitle = editor.title.trim()
        if (trimmedTitle.isEmpty()) {
            dialogState.update { it.copy(editorState = editor.copy(titleError = true)) }
            return
        }

        val entity = DeadlineEntity(
            id = editor.editingId ?: 0L,
            title = trimmedTitle,
            type = editor.type,
            subjectName = editor.subjectName.trim(),
            dueAt = editor.dueAtMillis,
            note = editor.note.trim(),
            isDone = editor.isDone,
        )

        nowMillis.value = System.currentTimeMillis()
        dialogState.update { it.copy(editorState = null) }

        viewModelScope.launch {
            if (editor.isEditing) {
                repository.updateDeadline(entity)
            } else {
                repository.insertDeadline(entity)
            }
        }
    }

    fun requestDelete(deadline: DeadlineEntity) {
        dialogState.update { it.copy(deleteTarget = deadline) }
    }

    fun requestDeleteFromEditor() {
        val editingId = dialogState.value.editorState?.editingId ?: return
        val existing = latestDeadlines.find { it.id == editingId } ?: return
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
            )
        }
        viewModelScope.launch {
            repository.deleteDeadline(target)
        }
    }

    companion object {
        fun provideFactory(repository: StudentNotebookRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DeadlineViewModel(repository) as T
                }
            }
    }
}
