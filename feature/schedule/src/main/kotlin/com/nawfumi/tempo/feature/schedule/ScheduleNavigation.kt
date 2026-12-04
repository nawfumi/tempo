package com.nawfumi.tempo.feature.schedule

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.nawfumi.tempo.core.navigation.TopLevelDestination

/** Registers the Schedule destination with the application navigation graph. */
fun NavGraphBuilder.scheduleScreen() {
    composable(route = TopLevelDestination.Schedule.route) {
        ScheduleScreen(modifier = Modifier.fillMaxSize())
    }
}
