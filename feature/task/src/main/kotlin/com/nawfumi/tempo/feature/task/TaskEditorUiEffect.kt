package com.nawfumi.tempo.feature.task

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.model.task.Task

/** One-off events emitted by [TaskEditorViewModel]. */
sealed interface TaskEditorUiEffect {
    /** The task was persisted; the screen should close. */
    data object Saved : TaskEditorUiEffect

    /** The recurrence was stopped; the current occurrence is unchanged. */
    data object RecurrenceStopped : TaskEditorUiEffect

    /** The task was soft-deleted; the editor offers an undo snackbar. */
    data class Deleted(val task: Task) : TaskEditorUiEffect

    /** The task was restored after an undo; the editor should close. */
    data object Restored : TaskEditorUiEffect

    /** Shows a snackbar for a failure that is not tied to a form field. */
    data class ShowError(val error: TempoError) : TaskEditorUiEffect
}
