package com.nawfumi.tempo.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.nawfumi.tempo.core.database.entity.HabitLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
abstract class HabitLogDao {

    @Query(
        "SELECT * FROM habit_logs WHERE date BETWEEN :start AND :endInclusive ORDER BY date, habit_id",
    )
    abstract fun observeBetween(start: LocalDate, endInclusive: LocalDate): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habit_id = :habitId ORDER BY date")
    abstract fun observeForHabit(habitId: String): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habit_id = :habitId AND date = :date LIMIT 1")
    abstract suspend fun getForDate(habitId: String, date: LocalDate): HabitLogEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertIgnore(log: HabitLogEntity)

    @Update
    abstract suspend fun update(log: HabitLogEntity)

    /**
     * Atomically inserts or updates the log for `(habitId, date)`.
     *
     * The read and write happen in a single transaction, so two concurrent
     * updates for a day that has no log yet cannot both insert a row and
     * violate the unique `(habit_id, date)` index. On update the existing
     * identifier is preserved and returned.
     */
    @Transaction
    open suspend fun upsertByHabitAndDate(log: HabitLogEntity): HabitLogEntity {
        val existing = getForDate(log.habitId, log.date)
        return if (existing == null) {
            insertIgnore(log)
            // If a concurrent insert won despite the transaction, return the
            // canonical stored row instead of the discarded identifier.
            getForDate(log.habitId, log.date) ?: log
        } else {
            val merged = log.copy(id = existing.id)
            update(merged)
            merged
        }
    }
}
