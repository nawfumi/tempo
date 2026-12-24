package com.nawfumi.tempo.core.domain.repository

import com.nawfumi.tempo.core.model.habit.Habit
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Instant

/** Single source of truth for habits. */
interface HabitRepository {
    /** Active habits, excluding tombstones, ordered by creation time. */
    fun observeHabits(): Flow<List<Habit>>

    /** Returns the habit or `null` when it does not exist or is a tombstone. */
    suspend fun getHabit(id: String): Habit?

    /** Active habits that have a daily reminder configured. */
    suspend fun getHabitsWithReminders(): List<Habit>

    /** Inserts or replaces a habit. */
    suspend fun upsertHabit(habit: Habit)

    /**
     * Marks a habit as deleted without removing the row or its historical logs.
     */
    suspend fun deleteHabit(id: String, deletedAt: Instant)
}
