package com.nawfumi.tempo.feature.tracker

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.nawfumi.tempo.core.navigation.TopLevelDestination

/** Registers the Tracker destination with the application navigation graph. */
fun NavGraphBuilder.trackerScreen() {
    composable(route = TopLevelDestination.Tracker.route) {
        TrackerScreen(modifier = Modifier.fillMaxSize())
    }
}
