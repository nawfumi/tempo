package com.nawfumi.tempo.feature.home

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.model.task.Task

/** One-off events emitted by [HomeViewModel] and consumed by the screen. */
sealed interface HomeUiEffect {
    /** Shows a snackbar for a failed action. */
    data class ShowError(val error: TempoError) : HomeUiEffect

    /** Shows the "deleted" snackbar with an undo action for [task]. */
    data class TaskDeleted(val task: Task) : HomeUiEffect

    /** Confirms that a deleted task was restored. */
    data object TaskRestored : HomeUiEffect

    /** Confirms that an unfinished task was moved to today. */
    data object TaskMovedToToday : HomeUiEffect

    /** Confirms that [count] unfinished tasks were moved to today. */
    data class TasksRolledOver(val count: Int) : HomeUiEffect
}
