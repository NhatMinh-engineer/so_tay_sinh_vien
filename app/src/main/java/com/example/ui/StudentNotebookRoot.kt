package com.example.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.repository.StudentNotebookRepository
import com.example.ui.navigation.AppRoutes
import com.example.ui.navigation.BottomNavTab
import com.example.ui.screens.about.AboutScreen
import com.example.ui.screens.deadline.DeadlineScreen
import com.example.ui.screens.deadline.DeadlineViewModel
import com.example.ui.screens.grades.GradesScreen
import com.example.ui.screens.grades.GradesViewModel
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.home.HomeViewModel
import com.example.ui.screens.schedule.ScheduleScreen
import com.example.ui.screens.schedule.ScheduleViewModel
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.settings.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentNotebookRoot(
    viewModel: AppViewModel,
    repository: StudentNotebookRepository,
    modifier: Modifier = Modifier,
) {
    // Observe Room-backed overview state so DB initialization & default settings row run on launch.
    val overviewState by viewModel.overviewState.collectAsStateWithLifecycle()
    @Suppress("UNUSED_EXPRESSION")
    overviewState

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route

    val currentTab = BottomNavTab.entries.find { it.route == currentRoute }
    val showBottomBar = currentTab != null

    val topBarTitle = when (currentRoute) {
        AppRoutes.SETTINGS -> stringResource(R.string.title_settings)
        AppRoutes.ABOUT -> stringResource(R.string.title_about)
        else -> stringResource(currentTab?.titleRes ?: R.string.title_home)
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = topBarTitle,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    if (!showBottomBar) {
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.testTag("top_bar_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_navigate_back),
                            )
                        }
                    }
                },
                actions = {
                    if (showBottomBar) {
                        IconButton(
                            onClick = {
                                navController.navigate(AppRoutes.SETTINGS) {
                                    launchSingleTop = true
                                }
                            },
                            modifier = Modifier.testTag("top_bar_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.cd_open_settings),
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    BottomNavTab.entries.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == tab.route
                        } == true
                        val label = stringResource(tab.labelRes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = label,
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            modifier = Modifier.testTag(tab.testTag),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(180)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
        ) {
            composable(AppRoutes.HOME) {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.provideFactory(repository),
                )
                HomeScreen(
                    viewModel = homeViewModel,
                    onOpenSchedule = { navigateToTab(AppRoutes.SCHEDULE) },
                    onOpenDeadlines = { navigateToTab(AppRoutes.DEADLINE) },
                    onOpenGrades = { navigateToTab(AppRoutes.GRADES) },
                )
            }
            composable(AppRoutes.SCHEDULE) {
                val scheduleViewModel: ScheduleViewModel = viewModel(
                    factory = ScheduleViewModel.provideFactory(repository),
                )
                ScheduleScreen(viewModel = scheduleViewModel)
            }
            composable(AppRoutes.DEADLINE) {
                val deadlineViewModel: DeadlineViewModel = viewModel(
                    factory = DeadlineViewModel.provideFactory(repository),
                )
                DeadlineScreen(viewModel = deadlineViewModel)
            }
            composable(AppRoutes.GRADES) {
                val gradesViewModel: GradesViewModel = viewModel(
                    factory = GradesViewModel.provideFactory(repository),
                )
                GradesScreen(viewModel = gradesViewModel)
            }
            composable(AppRoutes.SETTINGS) {
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.provideFactory(repository),
                )
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onOpenAbout = {
                        navController.navigate(AppRoutes.ABOUT) {
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(AppRoutes.ABOUT) {
                AboutScreen()
            }
        }
    }
}
