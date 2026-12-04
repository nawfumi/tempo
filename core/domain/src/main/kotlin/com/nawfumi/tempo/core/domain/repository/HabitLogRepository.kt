package com.nawfumi.tempo.core.domain.repository

import com.nawfumi.tempo.core.model.habit.HabitLog
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

/** Single source of truth for daily habit entries. */
interface HabitLogRepository {
    /** Logs in the inclusive date range, ordered by date. */
    fun observeLogsBetween(start: LocalDate, endInclusive: LocalDate): Flow<List<HabitLog>>

    /** All logs for one habit, ordered by date. */
    fun observeLogsForHabit(habitId: String): Flow<List<HabitLog>>

    /** Returns the log for a habit and day, if one exists. */
    suspend fun getLog(habitId: String, date: LocalDate): HabitLog?

    /**
     * Atomically inserts or updates the log for `(habitId, date)` and returns
     * the stored row.
     *
     * Implementations must make the read/write atomic so concurrent updates for
     * the same day cannot violate the unique `(habitId, date)` constraint.
     */
    suspend fun upsertLog(log: HabitLog): HabitLog
}
