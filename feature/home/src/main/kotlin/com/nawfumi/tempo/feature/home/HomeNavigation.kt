package com.nawfumi.tempo.feature.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.nawfumi.tempo.core.navigation.TopLevelDestination

/**
 * Registers the Home destination with the application navigation graph.
 *
 * The feature exposes navigation callbacks instead of depending on the task
 * feature, keeping the module graph acyclic.
 */
fun NavGraphBuilder.homeScreen(
    onAddTask: () -> Unit,
    onEditTask: (String) -> Unit,
) {
    composable(route = TopLevelDestination.Home.route) {
        HomeScreen(
            onAddTask = onAddTask,
            onEditTask = onEditTask,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
