package com.example.ui.screens.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.ui.components.EmptyStateView

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    EmptyStateView(
        icon = Icons.Outlined.Home,
        title = stringResource(R.string.empty_home_title),
        subtitle = stringResource(R.string.empty_home_subtitle),
        modifier = modifier,
        testTag = "home_empty_state",
    )
}
