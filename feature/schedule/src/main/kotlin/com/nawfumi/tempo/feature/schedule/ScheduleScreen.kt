package com.nawfumi.tempo.feature.schedule

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nawfumi.tempo.core.designsystem.component.TempoEmptyState
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme
import com.nawfumi.tempo.core.ui.preview.ThemePreviews

/**
 * Hourly schedule.
 *
 * Phase 1 provides the screen shell; the timetable arrives in Phase 5.
 */
@Composable
fun ScheduleScreen(modifier: Modifier = Modifier) {
    TempoEmptyState(
        icon = Icons.Filled.DateRange,
        title = stringResource(R.string.schedule_empty_title),
        message = stringResource(R.string.schedule_empty_message),
        modifier = modifier,
    )
}

@ThemePreviews
@Composable
private fun ScheduleScreenPreview() {
    TempoTheme {
        ScheduleScreen()
    }
}
