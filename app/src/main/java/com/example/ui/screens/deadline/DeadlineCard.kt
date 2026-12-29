package com.example.ui.screens.deadline

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.DeadlineEntity
import com.example.data.local.entity.DeadlineType
import com.example.ui.theme.UrgentRedContainerDark
import com.example.ui.theme.UrgentRedContainerLight
import com.example.ui.theme.UrgentRedDark
import com.example.ui.theme.UrgentRedLight
import com.example.ui.theme.WarningOrangeContainerDark
import com.example.ui.theme.WarningOrangeContainerLight
import com.example.ui.theme.WarningOrangeDark
import com.example.ui.theme.WarningOrangeLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeadlineCard(
    deadline: DeadlineEntity,
    nowMillis: Long,
    onClick: () -> Unit,
    onToggleDone: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val darkTheme = isSystemInDarkTheme()
    val urgency = computeDeadlineUrgency(deadline.dueAt, deadline.isDone, nowMillis)
    val remaining = computeRemainingTime(deadline.dueAt, deadline.isDone, nowMillis)

    val (accentColor, badgeBgColor, badgeTextColor) = when (urgency) {
        DeadlineUrgency.OVERDUE_OR_URGENT -> Triple(
            if (darkTheme) UrgentRedDark else UrgentRedLight,
            if (darkTheme) UrgentRedContainerDark else UrgentRedContainerLight,
            if (darkTheme) UrgentRedDark else UrgentRedLight,
        )

        DeadlineUrgency.SOON -> Triple(
            if (darkTheme) WarningOrangeDark else WarningOrangeLight,
            if (darkTheme) WarningOrangeContainerDark else WarningOrangeContainerLight,
            if (darkTheme) WarningOrangeDark else WarningOrangeLight,
        )

        DeadlineUrgency.NORMAL -> Triple(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            MaterialTheme.colorScheme.onPrimaryContainer,
        )

        DeadlineUrgency.DONE -> Triple(
            MaterialTheme.colorScheme.outlineVariant,
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    val remainingLabel = when (remaining) {
        RemainingTimeText.Overdue -> stringResource(R.string.deadline_overdue)
        RemainingTimeText.Done -> stringResource(R.string.deadline_status_done)
        RemainingTimeText.LessThanMinute -> stringResource(R.string.deadline_remaining_less_minute)
        is RemainingTimeText.Days -> stringResource(R.string.deadline_remaining_days, remaining.count)
        is RemainingTimeText.Hours -> stringResource(R.string.deadline_remaining_hours, remaining.count)
        is RemainingTimeText.Minutes -> stringResource(R.string.deadline_remaining_minutes, remaining.count)
    }

    val typeIcon = when (deadline.type) {
        DeadlineType.BAI_TAP -> Icons.Outlined.Assignment
        DeadlineType.THI -> Icons.Outlined.Quiz
        DeadlineType.KHAC -> Icons.Outlined.Label
    }

    val checkboxDesc = stringResource(R.string.cd_toggle_deadline_done)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .alpha(if (deadline.isDone) 0.72f else 1f)
            .testTag("deadline_card_${deadline.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accentColor),
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Checkbox(
                    checked = deadline.isDone,
                    onCheckedChange = { onToggleDone() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = accentColor,
                    ),
                    modifier = Modifier
                        .semantics { contentDescription = checkboxDesc }
                        .testTag("deadline_checkbox_${deadline.id}"),
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 6.dp, bottom = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = deadline.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (deadline.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        ),
                        color = if (deadline.isDone) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeBgColor,
                        ) {
                            Text(
                                text = remainingLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = badgeTextColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = typeIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = stringResource(deadline.type.labelRes()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = formatDueDateTime(deadline.dueAt),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }

                    if (deadline.subjectName.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = deadline.subjectName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (deadline.note.isNotBlank()) {
                        Text(
                            text = deadline.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.height(1.dp))
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("deadline_delete_${deadline.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_deadline),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
