package com.nawfumi.tempo.feature.progress

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nawfumi.tempo.core.designsystem.component.TempoEmptyState
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme
import com.nawfumi.tempo.core.ui.preview.ThemePreviews

/**
 * Productivity analytics.
 *
 * Phase 1 provides the screen shell; charts arrive in Phase 6.
 */
@Composable
fun ProgressScreen(modifier: Modifier = Modifier) {
    TempoEmptyState(
        icon = Icons.Filled.Star,
        title = stringResource(R.string.progress_empty_title),
        message = stringResource(R.string.progress_empty_message),
        modifier = modifier,
    )
}

@ThemePreviews
@Composable
private fun ProgressScreenPreview() {
    TempoTheme {
        ProgressScreen()
    }
}
