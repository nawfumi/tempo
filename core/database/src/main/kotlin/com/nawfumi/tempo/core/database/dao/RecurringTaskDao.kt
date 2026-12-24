package com.nawfumi.tempo.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nawfumi.tempo.core.database.entity.RecurringTaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Instant

@Dao
interface RecurringTaskDao {

    @Query("SELECT * FROM recurring_tasks WHERE deleted_at IS NULL ORDER BY created_at")
    fun observeActive(): Flow<List<RecurringTaskEntity>>

    @Query("SELECT * FROM recurring_tasks WHERE deleted_at IS NULL")
    suspend fun getActive(): List<RecurringTaskEntity>

    @Query("SELECT * FROM recurring_tasks WHERE id = :id AND deleted_at IS NULL LIMIT 1")
    suspend fun getById(id: String): RecurringTaskEntity?

    @Upsert
    suspend fun upsert(definition: RecurringTaskEntity)

    @Query(
        """
        UPDATE recurring_tasks
        SET deleted_at = :deletedAt, updated_at = :deletedAt, sync_status = 'PENDING'
        WHERE id = :id AND deleted_at IS NULL
        """,
    )
    suspend fun tombstone(id: String, deletedAt: Instant)
}
