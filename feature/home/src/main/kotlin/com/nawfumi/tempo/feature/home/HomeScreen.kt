package com.nawfumi.tempo.feature.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nawfumi.tempo.core.designsystem.component.TempoEmptyState
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme
import com.nawfumi.tempo.core.ui.preview.ThemePreviews

/**
 * Home dashboard.
 *
 * Phase 1 provides the screen shell; tasks and daily progress arrive in
 * Phase 3.
 */
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    TempoEmptyState(
        icon = Icons.Filled.Home,
        title = stringResource(R.string.home_empty_title),
        message = stringResource(R.string.home_empty_message),
        modifier = modifier,
    )
}

@ThemePreviews
@Composable
private fun HomeScreenPreview() {
    TempoTheme {
        HomeScreen()
    }
}
