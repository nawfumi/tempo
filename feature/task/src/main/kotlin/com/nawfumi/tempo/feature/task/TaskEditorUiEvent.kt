package com.nawfumi.tempo.feature.task

import com.nawfumi.tempo.core.model.task.TaskPriority
import kotlinx.datetime.LocalDate

/** User intents handled by [TaskEditorViewModel]. */
sealed interface TaskEditorUiEvent {
    data class TitleChanged(val title: String) : TaskEditorUiEvent

    data class PriorityChanged(val priority: TaskPriority) : TaskEditorUiEvent

    data class DateChanged(val date: LocalDate) : TaskEditorUiEvent

    /** `null` means "any time that day". */
    data class HourSlotChanged(val hourSlot: Int?) : TaskEditorUiEvent

    /** Validates and persists the task. */
    data object Save : TaskEditorUiEvent

    /** Reloads the task after a loading failure. */
    data object RetryLoad : TaskEditorUiEvent
}
