package com.example.ui.screens.schedule

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.ui.components.EmptyStateView

@Composable
fun ScheduleScreen(modifier: Modifier = Modifier) {
    EmptyStateView(
        icon = Icons.Outlined.CalendarMonth,
        title = stringResource(R.string.empty_schedule_title),
        subtitle = stringResource(R.string.empty_schedule_subtitle),
        modifier = modifier,
        testTag = "schedule_empty_state",
    )
}
