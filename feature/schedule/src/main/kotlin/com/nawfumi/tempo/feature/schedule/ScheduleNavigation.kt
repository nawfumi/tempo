package com.nawfumi.tempo.feature.schedule

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.nawfumi.tempo.core.navigation.TopLevelDestination
import kotlinx.datetime.LocalDate

/**
 * Registers the Schedule destination with the application navigation graph.
 *
 * The feature exposes navigation callbacks instead of depending on the task
 * feature, keeping the module graph acyclic.
 */
fun NavGraphBuilder.scheduleScreen(
    onAddTask: (LocalDate, Int?) -> Unit,
    onEditTask: (String) -> Unit,
) {
    composable(route = TopLevelDestination.Schedule.route) {
        ScheduleScreen(
            onAddTask = onAddTask,
            onEditTask = onEditTask,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
