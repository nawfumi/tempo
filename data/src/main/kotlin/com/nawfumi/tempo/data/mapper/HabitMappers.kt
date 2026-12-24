package com.nawfumi.tempo.data.mapper

import com.nawfumi.tempo.core.database.entity.HabitEntity
import com.nawfumi.tempo.core.model.habit.Habit

internal fun HabitEntity.toDomain(): Habit = Habit(
    id = id,
    name = name,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    reminderHour = reminderHour,
    reminderMinute = reminderMinute,
)

internal fun Habit.toEntity(): HabitEntity = HabitEntity(
    id = id,
    name = name,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    reminderHour = reminderHour,
    reminderMinute = reminderMinute,
)
