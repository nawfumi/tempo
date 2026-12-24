package com.nawfumi.tempo.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.TaskPriority
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["scheduled_date", "deleted_at"]),
        Index(value = ["is_completed", "scheduled_date"]),
        Index(value = ["updated_at"]),
        // Multiple NULL recurrence ids are allowed by SQLite, so ordinary
        // tasks are unaffected while each occurrence of a definition stays
        // unique for its date.
        Index(value = ["recurrence_id", "recurrence_date"], unique = true),
    ],
)
data class TaskEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "priority")
    val priority: TaskPriority,
    @ColumnInfo(name = "scheduled_date")
    val scheduledDate: LocalDate,
    @ColumnInfo(name = "hour_slot")
    val hourSlot: Int?,
    @ColumnInfo(name = "reminder_offset_minutes")
    val reminderOffsetMinutes: Int?,
    @ColumnInfo(name = "recurrence_id")
    val recurrenceId: String?,
    @ColumnInfo(name = "recurrence_date")
    val recurrenceDate: LocalDate?,
    @ColumnInfo(name = "original_date")
    val originalDate: LocalDate?,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean,
    @ColumnInfo(name = "completed_at")
    val completedAt: Instant?,
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Instant?,
    @ColumnInfo(name = "sync_status")
    val syncStatus: SyncStatus,
)
