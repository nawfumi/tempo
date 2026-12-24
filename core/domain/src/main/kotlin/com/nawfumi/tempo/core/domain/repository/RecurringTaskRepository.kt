package com.nawfumi.tempo.core.domain.repository

import com.nawfumi.tempo.core.model.recurrence.RecurringTask
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Instant

/**
 * Single source of truth for recurrence definitions.
 *
 * Concrete task rows are materialized from these definitions for a bounded
 * horizon by the domain layer; this repository stores the definition only.
 */
interface RecurringTaskRepository {
    /** Active definitions, excluding tombstones, ordered by creation time. */
    fun observeDefinitions(): Flow<List<RecurringTask>>

    /** Returns all active definitions. */
    suspend fun getActiveDefinitions(): List<RecurringTask>

    /** Returns the definition or `null` when it does not exist or is a tombstone. */
    suspend fun getDefinition(id: String): RecurringTask?

    /** Inserts or replaces a definition. */
    suspend fun upsertDefinition(definition: RecurringTask)

    /** Marks a definition as deleted without removing past occurrences. */
    suspend fun deleteDefinition(id: String, deletedAt: Instant)
}
