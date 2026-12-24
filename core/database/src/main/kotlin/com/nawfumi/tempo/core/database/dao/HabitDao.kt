package com.nawfumi.tempo.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nawfumi.tempo.core.database.entity.HabitEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Instant

@Dao
interface HabitDao {

    @Query("SELECT * FROM habits WHERE deleted_at IS NULL ORDER BY created_at")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id AND deleted_at IS NULL LIMIT 1")
    suspend fun getById(id: String): HabitEntity?

    @Query(
        "SELECT * FROM habits WHERE deleted_at IS NULL AND reminder_hour IS NOT NULL",
    )
    suspend fun getHabitsWithReminders(): List<HabitEntity>

    @Upsert
    suspend fun upsert(habit: HabitEntity)

    @Query(
        "UPDATE habits SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE id = :id AND deleted_at IS NULL",
    )
    suspend fun tombstone(id: String, deletedAt: Instant)
}
