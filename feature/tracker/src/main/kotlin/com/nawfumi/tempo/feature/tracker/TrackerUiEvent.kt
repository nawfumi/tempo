package com.nawfumi.tempo.feature.tracker

import com.nawfumi.tempo.core.model.habit.Habit
import kotlinx.datetime.LocalDate

/** User intents handled by [TrackerViewModel]. */
sealed interface TrackerUiEvent {
    /** Shows the previous calendar month. */
    data object PreviousMonth : TrackerUiEvent

    /** Shows the next calendar month, unless already on the current month. */
    data object NextMonth : TrackerUiEvent

    /** Creates a habit with [name]. */
    data class AddHabit(val name: String) : TrackerUiEvent

    /** Renames [habit] to [name], preserving its history. */
    data class RenameHabit(val habit: Habit, val name: String) : TrackerUiEvent

    /** Soft-deletes [habit], preserving its historical logs. */
    data class DeleteHabit(val habit: Habit) : TrackerUiEvent

    /** Restores a habit that was just soft-deleted. */
    data class RestoreHabit(val habit: Habit) : TrackerUiEvent

    /** Sets or clears the daily reminder of [habit]. */
    data class SetReminder(
        val habit: Habit,
        val hour: Int?,
        val minute: Int = 0,
    ) : TrackerUiEvent

    /** Advances the status of [habit] on [date] through the three-state cycle. */
    data class CycleStatus(val habit: Habit, val date: LocalDate) : TrackerUiEvent

    /** Re-subscribes to the tracker flows after a loading failure. */
    data object Retry : TrackerUiEvent
}
