package com.nawfumi.tempo.feature.progress

/** User intents handled by [ProgressViewModel]. */
sealed interface ProgressUiEvent {
    /** Shows the previous calendar month. */
    data object PreviousMonth : ProgressUiEvent

    /** Shows the next calendar month, unless already on the current month. */
    data object NextMonth : ProgressUiEvent

    /** Re-subscribes to the analytics flows after a loading failure. */
    data object Retry : ProgressUiEvent
}
