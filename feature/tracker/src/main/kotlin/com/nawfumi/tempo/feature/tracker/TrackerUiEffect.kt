package com.nawfumi.tempo.feature.tracker

import com.nawfumi.tempo.core.common.result.TempoError

/** One-off events emitted by [TrackerViewModel] and consumed by the screen. */
sealed interface TrackerUiEffect {
    /** Shows a snackbar for a failed action. */
    data class ShowError(val error: TempoError) : TrackerUiEffect

    /** Confirms that a habit was created. */
    data object HabitAdded : TrackerUiEffect

    /** Confirms that a habit was renamed. */
    data object HabitRenamed : TrackerUiEffect

    /** Confirms that a habit was deleted. */
    data object HabitDeleted : TrackerUiEffect

    /** Confirms that a habit reminder was changed. */
    data object HabitReminderUpdated : TrackerUiEffect
}
