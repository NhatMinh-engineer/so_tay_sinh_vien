package com.example.ui.screens.grades

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.School
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.ui.components.EmptyStateView

@Composable
fun GradesScreen(modifier: Modifier = Modifier) {
    EmptyStateView(
        icon = Icons.Outlined.School,
        title = stringResource(R.string.empty_grades_title),
        subtitle = stringResource(R.string.empty_grades_subtitle),
        modifier = modifier,
        testTag = "grades_empty_state",
    )
}
