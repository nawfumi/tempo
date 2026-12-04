package com.nawfumi.tempo.core.model.task

import com.nawfumi.tempo.core.model.sync.SyncStatus
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * A single task for a calendar day.
 *
 * [scheduledDate] is a local calendar date (not an instant) because a task
 * belongs to a day in the user's time zone. [hourSlot] is optional; `null`
 * means "any time that day".
 */
data class Task(
    val id: String,
    val title: String,
    val priority: TaskPriority,
    val scheduledDate: LocalDate,
    val hourSlot: Int? = null,
    val isCompleted: Boolean = false,
    val completedAt: Instant? = null,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant? = null,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
) {
    val isDeleted: Boolean get() = deletedAt != null
}
