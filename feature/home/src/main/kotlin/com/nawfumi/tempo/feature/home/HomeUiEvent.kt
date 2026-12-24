package com.nawfumi.tempo.feature.home

import com.nawfumi.tempo.core.model.task.Task

/** User intents handled by [HomeViewModel]. */
sealed interface HomeUiEvent {
    /** Completes or re-opens [task]. */
    data class ToggleCompletion(val task: Task) : HomeUiEvent

    /** Soft-deletes [task] and offers an undo action. */
    data class Delete(val task: Task) : HomeUiEvent

    /** Restores a task that was just deleted. */
    data class Restore(val task: Task) : HomeUiEvent

    /** Reschedules an unfinished [task] to today, keeping its hour slot. */
    data class MoveToToday(val task: Task) : HomeUiEvent

    /** Moves every supplied unfinished task to today, preserving identity. */
    data class RolloverAll(val tasks: List<Task>) : HomeUiEvent

    /** Re-subscribes to the task flows after a loading failure. */
    data object Retry : HomeUiEvent
}
