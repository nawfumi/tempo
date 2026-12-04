package com.nawfumi.tempo.feature.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nawfumi.tempo.core.designsystem.component.TempoEmptyState
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme
import com.nawfumi.tempo.core.ui.preview.ThemePreviews

/**
 * Settings.
 *
 * Phase 1 provides the screen shell; theme and synchronization controls are
 * added in later phases.
 */
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    TempoEmptyState(
        icon = Icons.Filled.Settings,
        title = stringResource(R.string.settings_empty_title),
        message = stringResource(R.string.settings_empty_message),
        modifier = modifier,
    )
}

@ThemePreviews
@Composable
private fun SettingsScreenPreview() {
    TempoTheme {
        SettingsScreen()
    }
}
