package com.nawfumi.tempo.ui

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
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nawfumi.tempo.core.navigation.TopLevelDestination
import com.nawfumi.tempo.feature.home.homeScreen
import com.nawfumi.tempo.feature.progress.progressScreen
import com.nawfumi.tempo.feature.schedule.scheduleScreen
import com.nawfumi.tempo.feature.settings.settingsScreen
import com.nawfumi.tempo.feature.tracker.trackerScreen

/**
 * Application shell: top app bar, bottom navigation and the navigation host.
 *
 * The shell owns no business logic; each destination is registered by the
 * feature module that owns it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TempoApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = TopLevelDestination.fromRoute(backStackEntry?.destination?.route)
        ?: TopLevelDestination.Home

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = stringResource(currentDestination.labelRes))
                },
            )
        },
        bottomBar = {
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
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            homeScreen()
            trackerScreen()
            scheduleScreen()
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
