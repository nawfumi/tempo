package com.nawfumi.tempo.feature.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.nawfumi.tempo.core.navigation.TopLevelDestination

/** Registers the Home destination with the application navigation graph. */
fun NavGraphBuilder.homeScreen() {
    composable(route = TopLevelDestination.Home.route) {
        HomeScreen(modifier = Modifier.fillMaxSize())
    }
}
