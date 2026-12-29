package com.example.ui.screens.schedule

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.entity.ClassSessionEntity
import com.example.ui.components.EmptyStateView

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentDay = ScheduleDay.fromValue(uiState.selectedDay)

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp),
            ) {
                DaySelectorBar(
                    selectedDay = uiState.selectedDay,
                    daysWithSessions = uiState.daysWithSessions,
                    onSelectDay = viewModel::selectDay,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(currentDay.fullLabelRes),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    if (uiState.sessionsForSelectedDay.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.schedule_session_count,
                                    uiState.sessionsForSelectedDay.size,
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedContent(
                targetState = uiState.selectedDay to uiState.sessionsForSelectedDay,
                transitionSpec = {
                    fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                },
                label = "schedule_day_content",
                modifier = Modifier.weight(1f),
            ) { (dayValue, sessions) ->
                val day = ScheduleDay.fromValue(dayValue)
                if (sessions.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Outlined.CalendarMonth,
                        title = stringResource(
                            R.string.schedule_empty_day_title,
                            stringResource(day.fullLabelRes),
                        ),
                        subtitle = stringResource(R.string.schedule_empty_day_subtitle),
                        testTag = "schedule_empty_state",
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                                .testTag("schedule_session_list"),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 96.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(
                                items = sessions,
                                key = { it.id },
                            ) { session ->
                                ClassSessionCard(
                                    session = session,
                                    onClick = { viewModel.openEditEditor(session) },
                                    onDeleteClick = { viewModel.requestDelete(session) },
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = viewModel::openAddEditor,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_session_fab"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_session),
            )
        }
    }

    uiState.editorState?.let { editorState ->
        SessionEditorSheet(
            state = editorState,
            onSubjectChange = viewModel::updateSubjectName,
            onDayChange = viewModel::updateDayOfWeek,
            onStartMinuteChange = viewModel::updateStartMinute,
            onEndMinuteChange = viewModel::updateEndMinute,
            onRoomChange = viewModel::updateRoom,
            onLecturerChange = viewModel::updateLecturer,
            onColorChange = viewModel::updateColor,
            onSave = viewModel::attemptSave,
            onDelete = viewModel::requestDeleteFromEditor,
            onDismiss = viewModel::dismissEditor,
        )
    }

    uiState.overlapWarning?.let { warning ->
        OverlapWarningDialog(
            warning = warning,
            onConfirmSave = viewModel::confirmSaveWithOverlap,
            onDismiss = viewModel::dismissOverlapWarning,
        )
    }

    uiState.deleteTarget?.let { target ->
        DeleteSessionDialog(
            session = target,
            onConfirmDelete = viewModel::confirmDelete,
            onDismiss = viewModel::dismissDelete,
        )
    }
}

@Composable
private fun DaySelectorBar(
    selectedDay: Int,
    daysWithSessions: Set<Int>,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            ScheduleDay.entries.forEach { day ->
                val isSelected = selectedDay == day.value
                val hasSessions = day.value in daysWithSessions
                val containerColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Transparent
                }
                val contentColor = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                val dotColor = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.primary
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(containerColor)
                        .clickable(role = Role.Tab) { onSelectDay(day.value) }
                        .semantics { selected = isSelected }
                        .testTag("day_tab_${day.value}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(day.shortLabelRes),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = contentColor,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (hasSessions) dotColor else Color.Transparent),
                    )
                }
            }
        }
    }
}

@Composable
private fun OverlapWarningDialog(
    warning: OverlapWarningState,
    onConfirmSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dayName = stringResource(ScheduleDay.fromValue(warning.dayOfWeek).fullLabelRes)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
        },
        title = {
            Text(text = stringResource(R.string.schedule_overlap_title))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.schedule_overlap_message, dayName),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    warning.conflictingSessions.forEach { conflict ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "• ${conflict.subjectName} (${formatMinuteOfDay(conflict.startMinute)} – ${formatMinuteOfDay(conflict.endMinute)})",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmSave,
                modifier = Modifier.testTag("overlap_confirm_save_button"),
            ) {
                Text(stringResource(R.string.schedule_overlap_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("overlap_review_button"),
            ) {
                Text(stringResource(R.string.schedule_overlap_review))
            }
        },
    )
}

@Composable
private fun DeleteSessionDialog(
    session: ClassSessionEntity,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dayName = stringResource(ScheduleDay.fromValue(session.dayOfWeek).fullLabelRes)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.schedule_delete_title))
        },
        text = {
            Text(
                text = stringResource(
                    R.string.schedule_delete_message,
                    session.subjectName,
                    formatMinuteOfDay(session.startMinute),
                    formatMinuteOfDay(session.endMinute),
                    dayName,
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
                modifier = Modifier.testTag("delete_confirm_button"),
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("delete_cancel_button"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
