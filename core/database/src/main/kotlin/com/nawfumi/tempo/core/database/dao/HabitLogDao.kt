package com.nawfumi.tempo.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nawfumi.tempo.core.database.entity.HabitLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface HabitLogDao {

    @Query(
        "SELECT * FROM habit_logs WHERE date BETWEEN :start AND :endInclusive ORDER BY date, habit_id",
    )
    fun observeBetween(start: LocalDate, endInclusive: LocalDate): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habit_id = :habitId ORDER BY date")
    fun observeForHabit(habitId: String): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habit_id = :habitId AND date = :date LIMIT 1")
    suspend fun getForDate(habitId: String, date: LocalDate): HabitLogEntity?

    @Upsert
    suspend fun upsert(log: HabitLogEntity)
}
