package com.example.ui.screens.grades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.CourseEntity
import com.example.data.local.entity.SemesterEntity
import com.example.data.local.entity.SettingsEntity
import com.example.data.repository.StudentNotebookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SemesterEditorState(
    val editingSemester: SemesterEntity? = null,
    val name: String = "",
    val nameError: Boolean = false,
) {
    val isEditing: Boolean get() = editingSemester != null
}

data class CourseEditorState(
    val editingId: Long? = null,
    val semesterId: Long,
    val name: String = "",
    val code: String = "",
    val creditsInput: String = "3",
    val inputMode: String = CourseInputMode.FINAL_ONLY,
    val finalScoreInput: String = "",
    val processScoreInput: String = "",
    val examScoreInput: String = "",
    val nameError: Boolean = false,
    val creditsError: Boolean = false,
    val finalScoreError: Boolean = false,
    val processScoreError: Boolean = false,
    val examScoreError: Boolean = false,
) {
    val isEditing: Boolean get() = editingId != null

    val previewConversion: GradeConversion?
        get() = when (inputMode) {
            CourseInputMode.PROCESS_EXAM -> {
                val p = GradeCalculator.parseScore(processScoreInput)
                val e = GradeCalculator.parseScore(examScoreInput)
                if (p != null && e != null) {
                    val computed = GradeCalculator.calculateProcessExamScore(p, e)
                    GradeCalculator.convertScore10(computed)
                } else {
                    null
                }
            }

            else -> {
                val f = GradeCalculator.parseScore(finalScoreInput)
                f?.let { GradeCalculator.convertScore10(it) }
            }
        }
}

data class DeleteSemesterTarget(
    val semester: SemesterEntity,
    val courseCount: Int,
)

data class GradesUiState(
    val summary: CumulativeSummary = CumulativeSummary(
        hasAnyCourses = false,
        gpa = null,
        accumulatedCredits = 0,
        rank = null,
        warning = null,
        semesterSummaries = emptyList(),
    ),
    val creditsPerYear: Int = SettingsEntity.DEFAULT_CREDITS_PER_YEAR,
    val collapsedSemesterIds: Set<Long> = emptySet(),
    val semesterEditor: SemesterEditorState? = null,
    val deleteSemesterTarget: DeleteSemesterTarget? = null,
    val courseEditor: CourseEditorState? = null,
    val deleteCourseTarget: CourseEntity? = null,
)

private data class GradesDialogState(
    val collapsedSemesterIds: Set<Long> = emptySet(),
    val semesterEditor: SemesterEditorState? = null,
    val deleteSemesterTarget: DeleteSemesterTarget? = null,
    val courseEditor: CourseEditorState? = null,
    val deleteCourseTarget: CourseEntity? = null,
)

class GradesViewModel(
    private val repository: StudentNotebookRepository,
) : ViewModel() {

    private val dialogState = MutableStateFlow(GradesDialogState())
    private var latestSemesters: List<SemesterEntity> = emptyList()
    private var latestCourses: List<CourseEntity> = emptyList()

    val uiState: StateFlow<GradesUiState> = combine(
        repository.allSemesters,
        repository.allCourses,
        repository.settings,
        dialogState,
    ) { semesters, courses, settings, dialogs ->
        latestSemesters = semesters
        latestCourses = courses
        val summary = GradeCalculator.calculateCumulativeSummary(
            semesters = semesters,
            allCourses = courses,
            creditsPerYear = settings.creditsPerYear,
        )
        GradesUiState(
            summary = summary,
            creditsPerYear = settings.creditsPerYear,
            collapsedSemesterIds = dialogs.collapsedSemesterIds,
            semesterEditor = dialogs.semesterEditor,
            deleteSemesterTarget = dialogs.deleteSemesterTarget,
            courseEditor = dialogs.courseEditor,
            deleteCourseTarget = dialogs.deleteCourseTarget,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GradesUiState(),
    )

    fun toggleSemesterExpanded(semesterId: Long) {
        dialogState.update { state ->
            val updated = state.collapsedSemesterIds.toMutableSet()
            if (!updated.add(semesterId)) {
                updated.remove(semesterId)
            }
            state.copy(collapsedSemesterIds = updated)
        }
    }

    // --- Semester actions ---

    fun openAddSemester() {
        dialogState.update {
            it.copy(semesterEditor = SemesterEditorState())
        }
    }

    fun openRenameSemester(semester: SemesterEntity) {
        dialogState.update {
            it.copy(
                semesterEditor = SemesterEditorState(
                    editingSemester = semester,
                    name = semester.name,
                ),
            )
        }
    }

    fun updateSemesterName(value: String) {
        dialogState.update { state ->
            state.copy(
                semesterEditor = state.semesterEditor?.copy(
                    name = value,
                    nameError = if (value.isNotBlank()) false else state.semesterEditor.nameError,
                ),
            )
        }
    }

    fun dismissSemesterEditor() {
        dialogState.update { it.copy(semesterEditor = null) }
    }

    fun saveSemester() {
        val editor = dialogState.value.semesterEditor ?: return
        val trimmed = editor.name.trim()
        if (trimmed.isEmpty()) {
            dialogState.update { it.copy(semesterEditor = editor.copy(nameError = true)) }
            return
        }

        dialogState.update { it.copy(semesterEditor = null) }
        viewModelScope.launch {
            val existing = editor.editingSemester
            if (existing != null) {
                repository.updateSemester(existing.copy(name = trimmed))
            } else {
                val nextIndex = (latestSemesters.maxOfOrNull { it.orderIndex } ?: -1) + 1
                repository.insertSemester(
                    SemesterEntity(
                        name = trimmed,
                        orderIndex = nextIndex,
                    ),
                )
            }
        }
    }

    fun requestDeleteSemester(semester: SemesterEntity) {
        val count = latestCourses.count { it.semesterId == semester.id }
        dialogState.update {
            it.copy(deleteSemesterTarget = DeleteSemesterTarget(semester, count))
        }
    }

    fun dismissDeleteSemester() {
        dialogState.update { it.copy(deleteSemesterTarget = null) }
    }

    fun confirmDeleteSemester() {
        val target = dialogState.value.deleteSemesterTarget?.semester ?: return
        dialogState.update { it.copy(deleteSemesterTarget = null) }
        viewModelScope.launch {
            repository.deleteSemester(target)
        }
    }

    // --- Course actions ---

    fun openAddCourse(semesterId: Long) {
        dialogState.update {
            it.copy(courseEditor = CourseEditorState(semesterId = semesterId))
        }
    }

    fun openEditCourse(course: CourseEntity) {
        dialogState.update {
            it.copy(
                courseEditor = CourseEditorState(
                    editingId = course.id,
                    semesterId = course.semesterId,
                    name = course.name,
                    code = course.code.orEmpty(),
                    creditsInput = course.credits.toString(),
                    inputMode = course.inputMode,
                    finalScoreInput = if (course.inputMode == CourseInputMode.FINAL_ONLY) {
                        GradeCalculator.formatScore10(course.finalScore)
                    } else {
                        ""
                    },
                    processScoreInput = course.processScore?.let {
                        GradeCalculator.formatScore10(it)
                    }.orEmpty(),
                    examScoreInput = course.examScore?.let {
                        GradeCalculator.formatScore10(it)
                    }.orEmpty(),
                ),
            )
        }
    }

    fun dismissCourseEditor() {
        dialogState.update { it.copy(courseEditor = null) }
    }

    fun updateCourseName(value: String) {
        dialogState.update { state ->
            state.copy(
                courseEditor = state.courseEditor?.copy(
                    name = value,
                    nameError = if (value.isNotBlank()) false else state.courseEditor.nameError,
                ),
            )
        }
    }

    fun updateCourseCode(value: String) {
        dialogState.update { state ->
            state.copy(courseEditor = state.courseEditor?.copy(code = value))
        }
    }

    fun updateCourseCredits(value: String) {
        dialogState.update { state ->
            val current = state.courseEditor ?: return@update state
            val valid = value.trim().toIntOrNull()?.let { it > 0 } == true
            state.copy(
                courseEditor = current.copy(
                    creditsInput = value,
                    creditsError = if (valid) false else current.creditsError,
                ),
            )
        }
    }

    fun updateCourseInputMode(mode: String) {
        dialogState.update { state ->
            state.copy(
                courseEditor = state.courseEditor?.copy(
                    inputMode = mode,
                    finalScoreError = false,
                    processScoreError = false,
                    examScoreError = false,
                ),
            )
        }
    }

    fun updateFinalScoreInput(value: String) {
        dialogState.update { state ->
            val current = state.courseEditor ?: return@update state
            val valid = GradeCalculator.parseScore(value) != null
            state.copy(
                courseEditor = current.copy(
                    finalScoreInput = value,
                    finalScoreError = if (valid) false else current.finalScoreError,
                ),
            )
        }
    }

    fun updateProcessScoreInput(value: String) {
        dialogState.update { state ->
            val current = state.courseEditor ?: return@update state
            val valid = GradeCalculator.parseScore(value) != null
            state.copy(
                courseEditor = current.copy(
                    processScoreInput = value,
                    processScoreError = if (valid) false else current.processScoreError,
                ),
            )
        }
    }

    fun updateExamScoreInput(value: String) {
        dialogState.update { state ->
            val current = state.courseEditor ?: return@update state
            val valid = GradeCalculator.parseScore(value) != null
            state.copy(
                courseEditor = current.copy(
                    examScoreInput = value,
                    examScoreError = if (valid) false else current.examScoreError,
                ),
            )
        }
    }

    fun saveCourse() {
        val editor = dialogState.value.courseEditor ?: return
        val trimmedName = editor.name.trim()
        val credits = editor.creditsInput.trim().toIntOrNull()
        val hasNameError = trimmedName.isEmpty()
        val hasCreditsError = credits == null || credits <= 0

        if (editor.inputMode == CourseInputMode.PROCESS_EXAM) {
            val process = GradeCalculator.parseScore(editor.processScoreInput)
            val exam = GradeCalculator.parseScore(editor.examScoreInput)
            val hasProcessError = process == null
            val hasExamError = exam == null

            if (hasNameError || hasCreditsError || hasProcessError || hasExamError) {
                dialogState.update {
                    it.copy(
                        courseEditor = editor.copy(
                            nameError = hasNameError,
                            creditsError = hasCreditsError,
                            processScoreError = hasProcessError,
                            examScoreError = hasExamError,
                        ),
                    )
                }
                return
            }

            val finalScore = GradeCalculator.calculateProcessExamScore(process!!, exam!!)
            persistCourse(
                CourseEntity(
                    id = editor.editingId ?: 0L,
                    semesterId = editor.semesterId,
                    code = editor.code.trim().ifEmpty { null },
                    name = trimmedName,
                    credits = credits!!,
                    inputMode = CourseInputMode.PROCESS_EXAM,
                    processScore = process.toDouble(),
                    examScore = exam.toDouble(),
                    finalScore = finalScore.toDouble(),
                ),
            )
        } else {
            val finalParsed = GradeCalculator.parseScore(editor.finalScoreInput)
            val hasFinalError = finalParsed == null

            if (hasNameError || hasCreditsError || hasFinalError) {
                dialogState.update {
                    it.copy(
                        courseEditor = editor.copy(
                            nameError = hasNameError,
                            creditsError = hasCreditsError,
                            finalScoreError = hasFinalError,
                        ),
                    )
                }
                return
            }

            val roundedFinal = GradeCalculator.roundScore10(finalParsed!!)
            persistCourse(
                CourseEntity(
                    id = editor.editingId ?: 0L,
                    semesterId = editor.semesterId,
                    code = editor.code.trim().ifEmpty { null },
                    name = trimmedName,
                    credits = credits!!,
                    inputMode = CourseInputMode.FINAL_ONLY,
                    processScore = null,
                    examScore = null,
                    finalScore = roundedFinal.toDouble(),
                ),
            )
        }
    }

    private fun persistCourse(course: CourseEntity) {
        dialogState.update { it.copy(courseEditor = null) }
        viewModelScope.launch {
            if (course.id != 0L) {
                repository.updateCourse(course)
            } else {
                repository.insertCourse(course)
            }
        }
    }

    fun requestDeleteCourse(course: CourseEntity) {
        dialogState.update { it.copy(deleteCourseTarget = course) }
    }

    fun requestDeleteCourseFromEditor() {
        val editingId = dialogState.value.courseEditor?.editingId ?: return
        val existing = latestCourses.find { it.id == editingId } ?: return
        dialogState.update { it.copy(deleteCourseTarget = existing) }
    }

    fun dismissDeleteCourse() {
        dialogState.update { it.copy(deleteCourseTarget = null) }
    }

    fun confirmDeleteCourse() {
        val target = dialogState.value.deleteCourseTarget ?: return
        dialogState.update { state ->
            val closeEditor = state.courseEditor?.editingId == target.id
            state.copy(
                deleteCourseTarget = null,
                courseEditor = if (closeEditor) null else state.courseEditor,
            )
        }
        viewModelScope.launch {
            repository.deleteCourse(target)
        }
    }

    companion object {
        fun provideFactory(repository: StudentNotebookRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GradesViewModel(repository) as T
                }
            }
    }
}
