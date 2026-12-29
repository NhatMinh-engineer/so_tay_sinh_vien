package com.example.ui.screens.deadline

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.ui.components.EmptyStateView

@Composable
fun DeadlineScreen(modifier: Modifier = Modifier) {
    EmptyStateView(
        icon = Icons.Outlined.Checklist,
        title = stringResource(R.string.empty_deadline_title),
        subtitle = stringResource(R.string.empty_deadline_subtitle),
        modifier = modifier,
        testTag = "deadline_empty_state",
    )
}
