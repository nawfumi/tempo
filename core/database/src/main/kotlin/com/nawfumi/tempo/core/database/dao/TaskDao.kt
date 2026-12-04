package com.nawfumi.tempo.core.database.dao

import androidx.room.Dao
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

    @Upsert
    suspend fun upsert(task: TaskEntity)

    @Query(
        """
        UPDATE tasks
        SET deleted_at = :deletedAt, updated_at = :deletedAt, sync_status = 'PENDING'
        WHERE id = :id AND deleted_at IS NULL
        """,
    )
    suspend fun tombstone(id: String, deletedAt: Instant)
}
