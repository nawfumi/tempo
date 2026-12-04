package com.nawfumi.tempo.data.mapper

import com.nawfumi.tempo.core.database.entity.HabitLogEntity
import com.nawfumi.tempo.core.model.habit.HabitLog

internal fun HabitLogEntity.toDomain(): HabitLog = HabitLog(
    id = id,
    habitId = habitId,
    date = date,
    status = status,
    updatedAt = updatedAt,
)

internal fun HabitLog.toEntity(): HabitLogEntity = HabitLogEntity(
    id = id,
    habitId = habitId,
    date = date,
    status = status,
    updatedAt = updatedAt,
)
