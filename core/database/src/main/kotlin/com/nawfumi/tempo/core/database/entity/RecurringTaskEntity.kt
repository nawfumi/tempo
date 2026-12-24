package com.nawfumi.tempo.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nawfumi.tempo.core.model.recurrence.RecurrenceKind
import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.TaskPriority
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * Stored recurrence definition.
 *
 * Concrete occurrences live in `tasks` and reference this row through
 * `recurrence_id`, so the definition itself never grows without bound.
 * [weekdays] is a comma-separated list of ISO day names.
 */
@Entity(
    tableName = "recurring_tasks",
    indices = [
        Index(value = ["updated_at"]),
        Index(value = ["deleted_at"]),
    ],
)
data class RecurringTaskEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "priority")
    val priority: TaskPriority,
    @ColumnInfo(name = "hour_slot")
    val hourSlot: Int?,
    @ColumnInfo(name = "start_date")
    val startDate: LocalDate,
    @ColumnInfo(name = "recurrence_kind")
    val recurrenceKind: RecurrenceKind,
    @ColumnInfo(name = "weekdays")
    val weekdays: String,
    @ColumnInfo(name = "reminder_offset_minutes")
    val reminderOffsetMinutes: Int?,
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Instant?,
    @ColumnInfo(name = "sync_status")
    val syncStatus: SyncStatus,
)
