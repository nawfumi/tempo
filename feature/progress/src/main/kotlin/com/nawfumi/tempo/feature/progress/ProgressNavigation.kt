package com.nawfumi.tempo.feature.progress

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.nawfumi.tempo.core.navigation.TopLevelDestination

/** Registers the Progress destination with the application navigation graph. */
fun NavGraphBuilder.progressScreen() {
    composable(route = TopLevelDestination.Progress.route) {
        ProgressScreen(modifier = Modifier.fillMaxSize())
    }
}
