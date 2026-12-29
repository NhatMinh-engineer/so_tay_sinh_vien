package com.example.ui.screens.grades

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.entity.CourseEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.UrgentRedContainerDark
import com.example.ui.theme.UrgentRedContainerLight
import com.example.ui.theme.UrgentRedDark
import com.example.ui.theme.UrgentRedLight

@Composable
fun GradesScreen(
    viewModel: GradesViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val summary = uiState.summary

    Box(modifier = modifier.fillMaxSize()) {
        if (summary.semesterSummaries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 64.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                EmptyStateView(
                    icon = Icons.Outlined.School,
                    title = stringResource(R.string.grades_empty_title),
                    subtitle = stringResource(R.string.grades_empty_subtitle),
                    modifier = Modifier.weight(1f),
                    testTag = "grades_empty_state",
                )
                DisclaimerNote(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .testTag("grades_list"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "cumulative_summary") {
                        CumulativeSummaryCard(summary = summary)
                    }

                    summary.warning?.let { warning ->
                        item(key = "academic_warning") {
                            AcademicWarningCard(warning = warning)
                        }
                    }

                    item(key = "disclaimer") {
                        DisclaimerNote(
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }

                    items(
                        items = summary.semesterSummaries,
                        key = { "semester_${it.semester.id}" },
                    ) { semesterSummary ->
                        val expanded = semesterSummary.semester.id !in uiState.collapsedSemesterIds
                        SemesterCard(
                            summary = semesterSummary,
                            expanded = expanded,
                            onToggleExpanded = {
                                viewModel.toggleSemesterExpanded(semesterSummary.semester.id)
                            },
                            onRenameSemester = {
                                viewModel.openRenameSemester(semesterSummary.semester)
                            },
                            onDeleteSemester = {
                                viewModel.requestDeleteSemester(semesterSummary.semester)
                            },
                            onAddCourse = {
                                viewModel.openAddCourse(semesterSummary.semester.id)
                            },
                            onEditCourse = viewModel::openEditCourse,
                            onDeleteCourse = viewModel::requestDeleteCourse,
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = viewModel::openAddSemester,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_semester_fab"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_semester),
            )
        }
    }

    uiState.semesterEditor?.let { editor ->
        SemesterEditorDialog(
            state = editor,
            onNameChange = viewModel::updateSemesterName,
            onSave = viewModel::saveSemester,
            onDismiss = viewModel::dismissSemesterEditor,
        )
    }

    uiState.deleteSemesterTarget?.let { target ->
        DeleteSemesterDialog(
            target = target,
            onConfirmDelete = viewModel::confirmDeleteSemester,
            onDismiss = viewModel::dismissDeleteSemester,
        )
    }

    uiState.courseEditor?.let { editor ->
        CourseEditorSheet(
            state = editor,
            onNameChange = viewModel::updateCourseName,
            onCodeChange = viewModel::updateCourseCode,
            onCreditsChange = viewModel::updateCourseCredits,
            onInputModeChange = viewModel::updateCourseInputMode,
            onFinalScoreChange = viewModel::updateFinalScoreInput,
            onProcessScoreChange = viewModel::updateProcessScoreInput,
            onExamScoreChange = viewModel::updateExamScoreInput,
            onSave = viewModel::saveCourse,
            onDelete = viewModel::requestDeleteCourseFromEditor,
            onDismiss = viewModel::dismissCourseEditor,
        )
    }

    uiState.deleteCourseTarget?.let { target ->
        DeleteCourseDialog(
            course = target,
            onConfirmDelete = viewModel::confirmDeleteCourse,
            onDismiss = viewModel::dismissDeleteCourse,
        )
    }
}

@Composable
private fun CumulativeSummaryCard(
    summary: CumulativeSummary,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cumulative_summary_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.84f),
                        ),
                    ),
                )
                .padding(20.dp),
        ) {
            if (!summary.hasAnyCourses || summary.gpa == null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.grades_cumulative_gpa),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    )
                    Text(
                        text = stringResource(R.string.grades_no_score),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.grades_cumulative_gpa),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                        )
                        Text(
                            text = GradeCalculator.formatGpa(summary.gpa),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("cumulative_gpa_value"),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        summary.rank?.let { rank ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                            ) {
                                Text(
                                    text = rank.labelVi,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                        .testTag("cumulative_rank_value"),
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(R.string.grades_accumulated_credits),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                            )
                            Text(
                                text = stringResource(
                                    R.string.grades_credits_short,
                                    summary.accumulatedCredits,
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("accumulated_credits_value"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademicWarningCard(
    warning: AcademicWarning,
    modifier: Modifier = Modifier,
) {
    val darkTheme = isSystemInDarkTheme()
    val bgColor = if (darkTheme) UrgentRedContainerDark else UrgentRedContainerLight
    val fgColor = if (darkTheme) UrgentRedDark else UrgentRedLight
    val yearLabel = if (warning.isYearFourOrMore) {
        stringResource(R.string.grades_warning_year_4_plus)
    } else {
        stringResource(R.string.grades_warning_year_n, warning.yearLevel)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("academic_warning_card"),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(24.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.grades_warning_title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = fgColor,
                )
                Text(
                    text = stringResource(
                        R.string.grades_warning_message,
                        yearLabel,
                        GradeCalculator.formatGpa(warning.currentGpa),
                        GradeCalculator.formatGpa(warning.thresholdGpa),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = fgColor,
                )
            }
        }
    }
}

@Composable
private fun DisclaimerNote(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.grades_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SemesterEditorDialog(
    state: SemesterEditorState,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (state.isEditing) R.string.grades_semester_rename_title else R.string.grades_semester_add_title,
                ),
            )
        },
        text = {
            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.grades_semester_name_label)) },
                placeholder = { Text(stringResource(R.string.grades_semester_name_hint)) },
                isError = state.nameError,
                supportingText = if (state.nameError) {
                    { Text(stringResource(R.string.grades_semester_name_error)) }
                } else {
                    null
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("semester_name_input"),
            )
        },
        confirmButton = {
            Button(
                onClick = onSave,
                modifier = Modifier.testTag("semester_save_button"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("semester_cancel_button"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun DeleteSemesterDialog(
    target: DeleteSemesterTarget,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.grades_semester_delete_title))
        },
        text = {
            Text(
                text = stringResource(
                    R.string.grades_semester_delete_message,
                    target.semester.name,
                    target.courseCount,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.testTag("semester_delete_confirm_button"),
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("semester_delete_cancel_button"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun DeleteCourseDialog(
    course: CourseEntity,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.grades_course_delete_title))
        },
        text = {
            Text(
                text = stringResource(R.string.grades_course_delete_message, course.name),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.testTag("course_delete_confirm_button"),
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("course_delete_cancel_button"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
