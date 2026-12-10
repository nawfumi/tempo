package com.nawfumi.tempo.feature.schedule

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.model.task.Task

/** One-off events emitted by [ScheduleViewModel] and consumed by the screen. */
sealed interface ScheduleUiEffect {
    /** Shows a snackbar for a failed action. */
    data class ShowError(val error: TempoError) : ScheduleUiEffect

    /** Shows the "deleted" snackbar with an undo action for [task]. */
    data class TaskDeleted(val task: Task) : ScheduleUiEffect

    /** Confirms that a deleted task was restored. */
    data object TaskRestored : ScheduleUiEffect
}
