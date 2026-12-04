package com.nawfumi.tempo.core.domain.repository

import com.nawfumi.tempo.core.model.task.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * Single source of truth for tasks.
 *
 * Implementations may throw on storage failures; use cases convert unexpected
 * exceptions into [com.nawfumi.tempo.core.common.result.TempoError.Storage].
 */
interface TaskRepository {
    /** Tasks scheduled for [date], excluding tombstones, ordered by priority then hour. */
    fun observeTasks(date: LocalDate): Flow<List<Task>>

    /** Incomplete tasks scheduled before [before], excluding tombstones. */
    fun observeUnfinishedTasks(before: LocalDate): Flow<List<Task>>

    /** Tasks scheduled in the inclusive range, excluding tombstones. */
    fun observeTasksBetween(start: LocalDate, endInclusive: LocalDate): Flow<List<Task>>

    /** Returns the task or `null` when it does not exist or is a tombstone. */
    suspend fun getTask(id: String): Task?

    /** Inserts or replaces a task. */
    suspend fun upsertTask(task: Task)

    /** Marks a task as deleted without removing the row (synchronization tombstone). */
    suspend fun deleteTask(id: String, deletedAt: Instant)
}
