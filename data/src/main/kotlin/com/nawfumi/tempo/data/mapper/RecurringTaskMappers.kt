package com.nawfumi.tempo.data.mapper

import com.nawfumi.tempo.core.database.entity.RecurringTaskEntity
import com.nawfumi.tempo.core.model.recurrence.RecurringTask
import kotlinx.datetime.DayOfWeek

internal fun RecurringTaskEntity.toDomain(): RecurringTask = RecurringTask(
    id = id,
    title = title,
    priority = priority,
    hourSlot = hourSlot,
    startDate = startDate,
    recurrenceKind = recurrenceKind,
    weekdays = weekdays
        .split(',')
        .mapNotNull { stored -> DayOfWeek.entries.firstOrNull { it.name == stored } }
        .toSet(),
    reminderOffsetMinutes = reminderOffsetMinutes,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    syncStatus = syncStatus,
)

internal fun RecurringTask.toEntity(): RecurringTaskEntity = RecurringTaskEntity(
    id = id,
    title = title,
    priority = priority,
    hourSlot = hourSlot,
    startDate = startDate,
    recurrenceKind = recurrenceKind,
    weekdays = weekdays.joinToString(separator = ",") { it.name },
    reminderOffsetMinutes = reminderOffsetMinutes,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    syncStatus = syncStatus,
)
