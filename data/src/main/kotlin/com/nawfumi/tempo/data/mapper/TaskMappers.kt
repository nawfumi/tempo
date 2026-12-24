package com.nawfumi.tempo.data.mapper

import com.nawfumi.tempo.core.database.entity.TaskEntity
import com.nawfumi.tempo.core.model.task.Task

internal fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    priority = priority,
    scheduledDate = scheduledDate,
    hourSlot = hourSlot,
    reminderOffsetMinutes = reminderOffsetMinutes,
    recurrenceId = recurrenceId,
    recurrenceDate = recurrenceDate,
    originalDate = originalDate,
    isCompleted = isCompleted,
    completedAt = completedAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    syncStatus = syncStatus,
)

internal fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    priority = priority,
    scheduledDate = scheduledDate,
    hourSlot = hourSlot,
    reminderOffsetMinutes = reminderOffsetMinutes,
    recurrenceId = recurrenceId,
    recurrenceDate = recurrenceDate,
    originalDate = originalDate,
    isCompleted = isCompleted,
    completedAt = completedAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    syncStatus = syncStatus,
)
