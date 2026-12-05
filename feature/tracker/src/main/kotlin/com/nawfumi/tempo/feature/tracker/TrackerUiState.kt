package com.nawfumi.tempo.feature.tracker

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.model.habit.Habit
import com.nawfumi.tempo.core.model.habit.HabitStatus
import kotlinx.datetime.LocalDate

/**
 * Immutable snapshot rendered by the monthly tracker.
 *
 * [logsByHabit] is keyed by habit id and then by day so a cell lookup never
 * scans the whole month. Only the selected month's logs are observed.
 */
data class TrackerUiState(
    val month: TrackerMonth,
    val today: LocalDate,
    val habits: List<Habit> = emptyList(),
    val logsByHabit: Map<String, Map<LocalDate, HabitStatus>> = emptyMap(),
    val isLoading: Boolean = true,
    val error: TempoError? = null,
) {
    /** Whether there are habits to render beyond a loading or error state. */
    val hasContent: Boolean get() = habits.isNotEmpty()

    /** The month that contains today, used to prevent navigating into the future. */
    val currentMonth: TrackerMonth get() = TrackerMonth.from(today)

    /** Days in the selected month. */
    val days: List<LocalDate> get() = month.days

    /** The status for a habit on a day, defaulting to [HabitStatus.NONE]. */
    fun statusFor(habitId: String, date: LocalDate): HabitStatus =
        logsByHabit[habitId]?.get(date) ?: HabitStatus.NONE
}
