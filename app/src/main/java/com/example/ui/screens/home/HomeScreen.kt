package com.example.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Room
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.entity.ClassSessionEntity
import com.example.data.local.entity.DeadlineEntity
import com.example.ui.screens.deadline.DeadlineUrgency
import com.example.ui.screens.deadline.RemainingTimeText
import com.example.ui.screens.deadline.computeDeadlineUrgency
import com.example.ui.screens.deadline.computeRemainingTime
import com.example.ui.screens.deadline.formatDueDateTime
import com.example.ui.screens.deadline.labelRes
import com.example.ui.screens.grades.CumulativeSummary
import com.example.ui.screens.grades.GradeCalculator
import com.example.ui.screens.schedule.formatMinuteOfDay
import com.example.ui.theme.UrgentRedContainerDark
import com.example.ui.theme.UrgentRedContainerLight
import com.example.ui.theme.UrgentRedDark
import com.example.ui.theme.UrgentRedLight
import com.example.ui.theme.WarningOrangeContainerDark
import com.example.ui.theme.WarningOrangeContainerLight
import com.example.ui.theme.WarningOrangeDark
import com.example.ui.theme.WarningOrangeLight

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenSchedule: () -> Unit,
    onOpenDeadlines: () -> Unit,
    onOpenGrades: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val greetingRes = when (uiState.hourOfDay) {
        in 0..10 -> R.string.home_greeting_morning
        in 11..13 -> R.string.home_greeting_noon
        in 14..17 -> R.string.home_greeting_afternoon
        else -> R.string.home_greeting_evening
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .testTag("home_dashboard"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "greeting") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(greetingRes),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(
                            R.string.home_today_date,
                            stringResource(uiState.todayDay.fullLabelRes),
                            uiState.dateFormatted,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "gpa_card") {
                HomeGpaCard(
                    summary = uiState.cumulativeSummary,
                    onClick = onOpenGrades,
                )
            }

            item(key = "schedule_card") {
                HomeScheduleCard(
                    sessions = uiState.todaySessions,
                    ongoingSessionId = uiState.ongoingSessionId,
                    upcomingSessionId = uiState.upcomingSessionId,
                    onClick = onOpenSchedule,
                )
            }

            item(key = "deadlines_card") {
                HomeDeadlinesCard(
                    deadlines = uiState.topDeadlines,
                    nowMillis = uiState.nowMillis,
                    onClick = onOpenDeadlines,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeGpaCard(
    summary: CumulativeSummary,
    onClick: () -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("home_gpa_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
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
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                            ),
                        ),
                    )
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.home_section_gpa),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                        )
                    }

                    if (!summary.hasAnyCourses || summary.gpa == null) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.grades_no_score),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Text(
                                text = stringResource(R.string.home_empty_gpa_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f),
                            )
                        }
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = GradeCalculator.formatGpa(summary.gpa),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                                Text(
                                    text = stringResource(
                                        R.string.grades_accumulated_credits,
                                    ) + ": " + stringResource(
                                        R.string.grades_credits_short,
                                        summary.accumulatedCredits,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                )
                            }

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
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        summary.warning?.let { warning ->
            val bgColor = if (darkTheme) UrgentRedContainerDark else UrgentRedContainerLight
            val fgColor = if (darkTheme) UrgentRedDark else UrgentRedLight
            val yearLabel = if (warning.isYearFourOrMore) {
                stringResource(R.string.grades_warning_year_4_plus)
            } else {
                stringResource(R.string.grades_warning_year_n, warning.yearLevel)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = bgColor,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = stringResource(R.string.grades_warning_title),
                            style = MaterialTheme.typography.labelLarge.copy(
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
    }
}

@Composable
private fun HomeScheduleCard(
    sessions: List<ClassSessionEntity>,
    ongoingSessionId: Long?,
    upcomingSessionId: Long?,
    onClick: () -> Unit,
) {
    HomeSectionCard(
        icon = Icons.Outlined.CalendarMonth,
        title = stringResource(R.string.home_section_schedule),
        onClick = onClick,
        testTag = "home_schedule_card",
    ) {
        if (sessions.isEmpty()) {
            HomeEmptySection(
                title = stringResource(R.string.home_empty_schedule_title),
                subtitle = stringResource(R.string.home_empty_schedule_subtitle),
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sessions.forEach { session ->
                    val statusLabelRes = when (session.id) {
                        ongoingSessionId -> R.string.home_session_ongoing
                        upcomingSessionId -> R.string.home_session_upcoming
                        else -> null
                    }
                    val isHighlighted = statusLabelRes != null
                    val accentColor = Color(session.color)

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isHighlighted) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accentColor),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(
                                modifier = Modifier.width(52.dp),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = formatMinuteOfDay(session.startMinute),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                                Text(
                                    text = formatMinuteOfDay(session.endMinute),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = session.subjectName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (session.room.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            modifier = Modifier.weight(1f, fill = false),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Room,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = stringResource(R.string.schedule_room_prefix, session.room),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    if (statusLabelRes != null) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (session.id == ongoingSessionId) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer
                                            },
                                        ) {
                                            Text(
                                                text = stringResource(statusLabelRes),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = if (session.id == ongoingSessionId) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                },
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeDeadlinesCard(
    deadlines: List<DeadlineEntity>,
    nowMillis: Long,
    onClick: () -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()

    HomeSectionCard(
        icon = Icons.Outlined.Checklist,
        title = stringResource(R.string.home_section_deadlines),
        onClick = onClick,
        testTag = "home_deadlines_card",
    ) {
        if (deadlines.isEmpty()) {
            HomeEmptySection(
                title = stringResource(R.string.home_empty_deadline_title),
                subtitle = stringResource(R.string.home_empty_deadline_subtitle),
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                deadlines.forEachIndexed { index, deadline ->
                    val urgency = computeDeadlineUrgency(deadline.dueAt, false, nowMillis)
                    val remaining = computeRemainingTime(deadline.dueAt, false, nowMillis)
                    val (badgeBg, badgeFg) = when (urgency) {
                        DeadlineUrgency.OVERDUE_OR_URGENT -> (
                            if (darkTheme) UrgentRedContainerDark else UrgentRedContainerLight
                            ) to (if (darkTheme) UrgentRedDark else UrgentRedLight)

                        DeadlineUrgency.SOON -> (
                            if (darkTheme) WarningOrangeContainerDark else WarningOrangeContainerLight
                            ) to (if (darkTheme) WarningOrangeDark else WarningOrangeLight)

                        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) to
                            MaterialTheme.colorScheme.onPrimaryContainer
                    }
                    val remainingText = when (remaining) {
                        RemainingTimeText.Overdue -> stringResource(R.string.deadline_overdue)
                        RemainingTimeText.Done -> stringResource(R.string.deadline_status_done)
                        RemainingTimeText.LessThanMinute -> stringResource(R.string.deadline_remaining_less_minute)
                        is RemainingTimeText.Days -> stringResource(R.string.deadline_remaining_days, remaining.count)
                        is RemainingTimeText.Hours -> stringResource(R.string.deadline_remaining_hours, remaining.count)
                        is RemainingTimeText.Minutes -> stringResource(R.string.deadline_remaining_minutes, remaining.count)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = deadline.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = badgeBg,
                            ) {
                                Text(
                                    text = remainingText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = badgeFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    maxLines = 1,
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(deadline.type.labelRes()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "•  ${formatDueDateTime(deadline.dueAt)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (index < deadlines.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeSectionCard(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.home_see_all),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            content()
        }
    }
}

@Composable
private fun HomeEmptySection(
    title: String,
    subtitle: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
        )
    }
}
