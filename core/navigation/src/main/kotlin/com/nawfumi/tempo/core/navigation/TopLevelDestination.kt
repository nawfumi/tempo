package com.nawfumi.tempo.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * The five primary destinations of the application.
 *
 * Routes are stable string identifiers so they can be used with Navigation
 * Compose without exposing implementation classes across modules.
 */
enum class TopLevelDestination(
    val route: String,
    @get:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Home(
        route = "home",
        labelRes = R.string.destination_home,
        icon = Icons.Filled.Home,
    ),
    Tracker(
        route = "tracker",
        labelRes = R.string.destination_tracker,
        icon = Icons.AutoMirrored.Filled.List,
    ),
    Schedule(
        route = "schedule",
        labelRes = R.string.destination_schedule,
        icon = Icons.Filled.DateRange,
    ),
    Progress(
        route = "progress",
        labelRes = R.string.destination_progress,
        icon = Icons.Filled.Star,
    ),
    Settings(
        route = "settings",
        labelRes = R.string.destination_settings,
        icon = Icons.Filled.Settings,
    ),
    ;

    companion object {
        /** Resolves a destination from a navigation route, if it is a top-level route. */
        fun fromRoute(route: String?): TopLevelDestination? =
            entries.firstOrNull { it.route == route }
    }
}
