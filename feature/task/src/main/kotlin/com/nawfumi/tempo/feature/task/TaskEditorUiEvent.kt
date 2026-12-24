package com.nawfumi.tempo.feature.task

import com.nawfumi.tempo.core.model.task.TaskPriority
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

/** User intents handled by [TaskEditorViewModel]. */
sealed interface TaskEditorUiEvent {
    data class TitleChanged(val title: String) : TaskEditorUiEvent

    data class PriorityChanged(val priority: TaskPriority) : TaskEditorUiEvent

    data class DateChanged(val date: LocalDate) : TaskEditorUiEvent

    /** `null` means "any time that day". */
    data class HourSlotChanged(val hourSlot: Int?) : TaskEditorUiEvent

    /** `null` turns the reminder off; otherwise minutes before the hour slot. */
    data class ReminderChanged(val reminderOffsetMinutes: Int?) : TaskEditorUiEvent

    /** Changes how a new task repeats. Ignored while editing. */
    data class RepeatOptionChanged(val option: RepeatOption) : TaskEditorUiEvent

    /** Toggles one weekday for [RepeatOption.SELECTED_DAYS]. */
    data class WeekdayToggled(val day: DayOfWeek) : TaskEditorUiEvent

    /** Stops the recurrence that produced the task being edited. */
    data object StopRecurrence : TaskEditorUiEvent

    /** Validates and persists the task. */
    data object Save : TaskEditorUiEvent

    /** Reloads the task after a loading failure. */
    data object RetryLoad : TaskEditorUiEvent
}
