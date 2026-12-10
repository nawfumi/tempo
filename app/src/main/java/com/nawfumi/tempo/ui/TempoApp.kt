package com.nawfumi.tempo.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nawfumi.tempo.core.navigation.TaskEditorDestination
import com.nawfumi.tempo.core.navigation.TopLevelDestination
import com.nawfumi.tempo.feature.home.homeScreen
import com.nawfumi.tempo.feature.progress.progressScreen
import com.nawfumi.tempo.feature.schedule.scheduleScreen
import com.nawfumi.tempo.feature.settings.settingsScreen
import com.nawfumi.tempo.feature.task.taskEditorScreen
import com.nawfumi.tempo.feature.tracker.trackerScreen

/**
 * Application shell: top app bar, bottom navigation and the navigation host.
 *
 * The shell owns no business logic; each destination is registered by the
 * feature module that owns it. The chrome is hidden for full-screen
 * destinations such as the task editor, which renders its own header.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TempoApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val topLevelDestination = TopLevelDestination.fromRoute(backStackEntry?.destination?.route)
    // Treat the first frame (no back-stack entry yet) as Home so the chrome
    // does not flicker while the start destination is being created.
    val showChrome = backStackEntry == null || topLevelDestination != null

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (showChrome) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(
                                (topLevelDestination ?: TopLevelDestination.Home).labelRes,
                            ),
                        )
                    },
                )
            }
        },
        bottomBar = {
            if (showChrome) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { destination ->
                        val selected = backStackEntry?.destination
                            ?.hierarchy
                            ?.any { it.route == destination.route } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.navigateToTopLevel(destination) },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = null,
                                )
                            },
                            label = { Text(text = stringResource(destination.labelRes)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // Mark the shell insets as consumed so nested inset-aware
                // modifiers (for example the editor's imePadding) do not
                // count the bottom navigation bar twice when the keyboard is
                // open.
                .consumeWindowInsets(innerPadding),
        ) {
            homeScreen(
                onAddTask = {
                    navController.navigate(TaskEditorDestination.createRoute())
                },
                onEditTask = { taskId ->
                    navController.navigate(TaskEditorDestination.createRoute(taskId))
                },
            )
            taskEditorScreen(
                onNavigateBack = {
                    // Ignore taps while the editor is transitioning away, so a
                    // double tap cannot pop the previous destination too.
                    if (navController.currentBackStackEntry?.lifecycle?.currentState ==
                        Lifecycle.State.RESUMED
                    ) {
                        navController.popBackStack()
                    }
                },
            )
            trackerScreen()
            scheduleScreen(
                onAddTask = { date, hour ->
                    navController.navigate(
                        TaskEditorDestination.createRoute(
                            date = date.toString(),
                            hour = hour,
                        ),
                    )
                },
                onEditTask = { taskId ->
                    navController.navigate(TaskEditorDestination.createRoute(taskId))
                },
            )
            progressScreen()
            settingsScreen()
        }
    }
}

/**
 * Switches between top-level destinations while preserving each tab's state
 * and avoiding duplicate entries on the back stack.
 */
private fun androidx.navigation.NavController.navigateToTopLevel(
    destination: TopLevelDestination,
) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
