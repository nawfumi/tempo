package com.nawfumi.tempo.feature.task

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nawfumi.tempo.core.navigation.TaskEditorDestination

/** Registers the task create/edit destination with the application graph. */
fun NavGraphBuilder.taskEditorScreen(onNavigateBack: () -> Unit) {
    composable(
        route = TaskEditorDestination.ROUTE,
        arguments = listOf(
            navArgument(TaskEditorDestination.TASK_ID_ARG) {
                type = NavType.StringType
                defaultValue = ""
            },
            navArgument(TaskEditorDestination.DATE_ARG) {
                type = NavType.StringType
                defaultValue = ""
            },
            navArgument(TaskEditorDestination.HOUR_ARG) {
                type = NavType.IntType
                defaultValue = TaskEditorDestination.NO_HOUR
            },
        ),
    ) {
        TaskEditorScreen(
            onNavigateBack = onNavigateBack,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
