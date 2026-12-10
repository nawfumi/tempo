package com.nawfumi.tempo.feature.schedule

import com.nawfumi.tempo.core.common.result.TempoError

/** One-off events emitted by [ScheduleViewModel] and consumed by the screen. */
sealed interface ScheduleUiEffect {
    /** Shows a snackbar for a failed action. */
    data class ShowError(val error: TempoError) : ScheduleUiEffect
}
