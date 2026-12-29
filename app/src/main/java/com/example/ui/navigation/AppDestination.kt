package com.example.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

object AppRoutes {
    const val HOME = "home"
    const val SCHEDULE = "schedule"
    const val DEADLINE = "deadline"
    const val GRADES = "grades"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
}

enum class BottomNavTab(
    val route: String,
    @param:StringRes val labelRes: Int,
    @param:StringRes val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME(
        route = AppRoutes.HOME,
        labelRes = R.string.tab_home,
        titleRes = R.string.title_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home",
    ),
    SCHEDULE(
        route = AppRoutes.SCHEDULE,
        labelRes = R.string.tab_schedule,
        titleRes = R.string.title_schedule,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_tab_schedule",
    ),
    DEADLINE(
        route = AppRoutes.DEADLINE,
        labelRes = R.string.tab_deadline,
        titleRes = R.string.title_deadline,
        selectedIcon = Icons.Rounded.Checklist,
        unselectedIcon = Icons.Outlined.Checklist,
        testTag = "nav_tab_deadline",
    ),
    GRADES(
        route = AppRoutes.GRADES,
        labelRes = R.string.tab_grades,
        titleRes = R.string.title_grades,
        selectedIcon = Icons.Rounded.School,
        unselectedIcon = Icons.Outlined.School,
        testTag = "nav_tab_grades",
    ),
}
