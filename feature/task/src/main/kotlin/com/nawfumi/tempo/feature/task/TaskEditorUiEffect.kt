package com.nawfumi.tempo.feature.task

import com.nawfumi.tempo.core.common.result.TempoError

/** One-off events emitted by [TaskEditorViewModel]. */
sealed interface TaskEditorUiEffect {
    /** The task was persisted; the screen should close. */
    data object Saved : TaskEditorUiEffect

    /** The recurrence was stopped; the current occurrence is unchanged. */
    data object RecurrenceStopped : TaskEditorUiEffect

    /** Shows a snackbar for a failure that is not tied to a form field. */
    data class ShowError(val error: TempoError) : TaskEditorUiEffect
}
