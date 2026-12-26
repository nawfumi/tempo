package com.nawfumi.tempo.feature.schedule

import com.nawfumi.tempo.core.model.task.Task
import kotlinx.datetime.LocalDate

/** User intents handled by [ScheduleViewModel]. */
sealed interface ScheduleUiEvent {
    /** Shows the previous calendar day. */
    data object PreviousDay : ScheduleUiEvent

    /** Shows the next calendar day. */
    data object NextDay : ScheduleUiEvent

    /** Returns to the real current day. */
    data object SelectToday : ScheduleUiEvent

    /** Shows the calendar day chosen from the date picker. */
    data class SelectDate(val date: LocalDate) : ScheduleUiEvent

    /** Completes or re-opens [task]. */
    data class ToggleCompletion(val task: Task) : ScheduleUiEvent

    /**
     * Moves a task to [hour] on its scheduled day.
     *
     * `null` means "any time that day".
     */
    data class MoveToHour(val taskId: String, val hour: Int?) : ScheduleUiEvent

    /** Soft-deletes [task] and offers an undo action. */
    data class Delete(val task: Task) : ScheduleUiEvent

    /** Restores a task that was just deleted. */
    data class Restore(val task: Task) : ScheduleUiEvent

    /** Re-subscribes to the task flow after a loading failure. */
    data object Retry : ScheduleUiEvent
}
