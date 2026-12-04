package com.nawfumi.tempo.feature.settings

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.nawfumi.tempo.core.navigation.TopLevelDestination

/** Registers the Settings destination with the application navigation graph. */
fun NavGraphBuilder.settingsScreen() {
    composable(route = TopLevelDestination.Settings.route) {
        SettingsScreen(modifier = Modifier.fillMaxSize())
    }
}
