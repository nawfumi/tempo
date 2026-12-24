package com.nawfumi.tempo.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.nawfumi.tempo.core.database.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

@Dao
interface TaskDao {

    @Query(
        """
        SELECT * FROM tasks
        WHERE deleted_at IS NULL AND scheduled_date = :date
        ORDER BY
            CASE priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 ELSE 2 END,
            hour_slot IS NULL,
            hour_slot,
            created_at
        """,
    )
    fun observeTasksForDate(date: LocalDate): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE deleted_at IS NULL AND is_completed = 0 AND scheduled_date < :before
        ORDER BY
            scheduled_date,
            CASE priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 ELSE 2 END,
            created_at
        """,
    )
    fun observeUnfinishedBefore(before: LocalDate): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE deleted_at IS NULL AND scheduled_date BETWEEN :start AND :endInclusive
        ORDER BY
            scheduled_date,
            CASE priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 ELSE 2 END,
            created_at
        """,
    )
    fun observeBetween(start: LocalDate, endInclusive: LocalDate): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id AND deleted_at IS NULL LIMIT 1")
    suspend fun getById(id: String): TaskEntity?

    /** Incomplete tasks before [before], used by the rollover preview. */
    @Query(
        """
        SELECT * FROM tasks
        WHERE deleted_at IS NULL AND is_completed = 0 AND scheduled_date < :before
        ORDER BY scheduled_date, created_at
        """,
    )
    suspend fun getUnfinishedBefore(before: LocalDate): List<TaskEntity>

    /**
     * Tasks that may need a pending reminder.
     *
     * Past and completed tasks are filtered by the planner, which owns the
     * time-zone and "already passed" rules.
     */
    @Query(
        """
        SELECT * FROM tasks
        WHERE deleted_at IS NULL
            AND is_completed = 0
            AND reminder_offset_minutes IS NOT NULL
            AND hour_slot IS NOT NULL
        """,
    )
    suspend fun getTasksWithReminders(): List<TaskEntity>

    @Upsert
    suspend fun upsert(task: TaskEntity)

    @Upsert
    suspend fun upsertAll(tasks: List<TaskEntity>)

    /**
     * Inserts a recurrence occurrence if `(recurrence_id, recurrence_date)` is
     * still free. Returns the new row id, or `-1` when the occurrence already
     * exists (including a tombstoned occurrence).
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(task: TaskEntity): Long

    @Query(
        """
        UPDATE tasks
        SET deleted_at = :deletedAt, updated_at = :deletedAt, sync_status = 'PENDING'
        WHERE id = :id AND deleted_at IS NULL
        """,
    )
    suspend fun tombstone(id: String, deletedAt: Instant)

    /** Stops future materialized occurrences without touching past history. */
    @Query(
        """
        UPDATE tasks
        SET deleted_at = :deletedAt, updated_at = :deletedAt, sync_status = 'PENDING'
        WHERE recurrence_id = :recurrenceId
            AND scheduled_date > :afterDate
            AND deleted_at IS NULL
        """,
    )
    suspend fun tombstoneRecurrenceAfter(
        recurrenceId: String,
        afterDate: LocalDate,
        deletedAt: Instant,
    )

    /** Ids of occurrences that [tombstoneRecurrenceAfter] will remove. */
    @Query(
        """
        SELECT id FROM tasks
        WHERE recurrence_id = :recurrenceId
            AND scheduled_date > :afterDate
            AND deleted_at IS NULL
        """,
    )
    suspend fun getRecurrenceOccurrenceIdsAfter(
        recurrenceId: String,
        afterDate: LocalDate,
    ): List<String>
}
