package com.nawfumi.tempo.feature.tracker

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nawfumi.tempo.core.designsystem.component.TempoEmptyState
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme
import com.nawfumi.tempo.core.ui.preview.ThemePreviews

/**
 * Monthly habit tracker.
 *
 * Phase 1 provides the screen shell; the habit grid arrives in Phase 4.
 */
@Composable
fun TrackerScreen(modifier: Modifier = Modifier) {
    TempoEmptyState(
        icon = Icons.AutoMirrored.Filled.List,
        title = stringResource(R.string.tracker_empty_title),
        message = stringResource(R.string.tracker_empty_message),
        modifier = modifier,
    )
}

@ThemePreviews
@Composable
private fun TrackerScreenPreview() {
    TempoTheme {
        TrackerScreen()
    }
}
