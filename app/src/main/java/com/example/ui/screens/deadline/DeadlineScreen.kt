package com.example.ui.screens.deadline

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.entity.DeadlineEntity
import com.example.ui.components.EmptyStateView

@Composable
fun DeadlineScreen(
    viewModel: DeadlineViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DeadlineFilter.entries.forEach { filter ->
                    val count = when (filter) {
                        DeadlineFilter.PENDING -> uiState.pendingCount
                        DeadlineFilter.DONE -> uiState.doneCount
                        DeadlineFilter.ALL -> uiState.allCount
                    }
                    val selected = uiState.selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectFilter(filter) },
                        label = {
                            Text(
                                text = "${stringResource(filter.labelRes)} ($count)",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("deadline_filter_${filter.name}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            AnimatedContent(
                targetState = uiState.selectedFilter to uiState.deadlines,
                transitionSpec = {
                    fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                },
                label = "deadline_filter_content",
                modifier = Modifier.weight(1f),
            ) { (filter, deadlines) ->
                if (deadlines.isEmpty()) {
                    val (icon, titleRes, subtitleRes) = when (filter) {
                        DeadlineFilter.PENDING -> Triple(
                            Icons.Outlined.TaskAlt,
                            R.string.deadline_empty_pending_title,
                            R.string.deadline_empty_pending_subtitle,
                        )

                        DeadlineFilter.DONE -> Triple(
                            Icons.Outlined.Checklist,
                            R.string.deadline_empty_done_title,
                            R.string.deadline_empty_done_subtitle,
                        )

                        DeadlineFilter.ALL -> Triple(
                            Icons.Outlined.Checklist,
                            R.string.empty_deadline_title,
                            R.string.empty_deadline_subtitle,
                        )
                    }
                    EmptyStateView(
                        icon = icon,
                        title = stringResource(titleRes),
                        subtitle = stringResource(subtitleRes),
                        testTag = "deadline_empty_state",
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
                                .testTag("deadline_list"),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 96.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(
                                items = deadlines,
                                key = { it.id },
                            ) { deadline ->
                                DeadlineCard(
                                    deadline = deadline,
                                    nowMillis = uiState.nowMillis,
                                    onClick = { viewModel.openEditEditor(deadline) },
                                    onToggleDone = { viewModel.toggleDone(deadline) },
                                    onDeleteClick = { viewModel.requestDelete(deadline) },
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
                .testTag("add_deadline_fab"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_deadline),
            )
        }
    }

    uiState.editorState?.let { editorState ->
        DeadlineEditorSheet(
            state = editorState,
            subjectSuggestions = uiState.subjectSuggestions,
            onTitleChange = viewModel::updateTitle,
            onTypeChange = viewModel::updateType,
            onSubjectChange = viewModel::updateSubjectName,
            onDueDateChange = viewModel::updateDueDate,
            onDueTimeChange = viewModel::updateDueTime,
            onNoteChange = viewModel::updateNote,
            onDoneChange = viewModel::updateDone,
            onSave = viewModel::attemptSave,
            onDelete = viewModel::requestDeleteFromEditor,
            onDismiss = viewModel::dismissEditor,
        )
    }

    uiState.deleteTarget?.let { target ->
        DeleteDeadlineDialog(
            deadline = target,
            onConfirmDelete = viewModel::confirmDelete,
            onDismiss = viewModel::dismissDelete,
        )
    }
}

@Composable
private fun DeleteDeadlineDialog(
    deadline: DeadlineEntity,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.deadline_delete_title))
        },
        text = {
            Text(
                text = stringResource(R.string.deadline_delete_message, deadline.title),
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
                modifier = Modifier.testTag("deadline_delete_confirm_button"),
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("deadline_delete_cancel_button"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
