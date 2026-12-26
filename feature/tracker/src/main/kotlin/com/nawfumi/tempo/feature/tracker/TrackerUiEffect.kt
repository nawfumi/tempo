package com.nawfumi.tempo.feature.tracker

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.model.habit.Habit

/** One-off events emitted by [TrackerViewModel] and consumed by the screen. */
sealed interface TrackerUiEffect {
    /** Shows a snackbar for a failed action. */
    data class ShowError(val error: TempoError) : TrackerUiEffect

    /** Confirms that a habit was created. */
    data object HabitAdded : TrackerUiEffect

    /** Confirms that a habit was renamed. */
    data object HabitRenamed : TrackerUiEffect

    /** Confirms that a habit was deleted and offers an undo action. */
    data class HabitDeleted(val habit: Habit) : TrackerUiEffect

    /** Confirms that a just-deleted habit was restored. */
    data object HabitRestored : TrackerUiEffect

    /** Confirms that a habit reminder was changed. */
    data object HabitReminderUpdated : TrackerUiEffect
}
