package com.nawfumi.tempo.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nawfumi.tempo.core.model.habit.HabitStatus
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "habit_logs",
    indices = [
        Index(value = ["habit_id", "date"], unique = true),
        Index(value = ["date"]),
    ],
)
data class HabitLogEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "habit_id")
    val habitId: String,
    @ColumnInfo(name = "date")
    val date: LocalDate,
    @ColumnInfo(name = "status")
    val status: HabitStatus,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant,
)
