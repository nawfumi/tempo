package com.nawfumi.tempo.core.model.task

import com.nawfumi.tempo.core.model.sync.SyncStatus
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * A single task for a calendar day.
 *
 * [scheduledDate] is a local calendar date (not an instant) because a task
 * belongs to a day in the user's time zone. [hourSlot] is optional; `null`
 * means "any time that day". [reminderOffsetMinutes] is the number of minutes
 * before [hourSlot] to notify, or `null` when reminders are off. A reminder
 * requires an hour slot, because an Anytime task has no trigger time.
 *
 * [recurrenceId] and [recurrenceDate] identify the definition that generated
 * this occurrence. The pair is unique, so materializing a recurrence twice can
 * never create duplicate tasks. [originalDate] records the first date the task
 * was scheduled on, preserving history after it is rolled over.
 */
data class Task(
    val id: String,
    val title: String,
    val priority: TaskPriority,
    val scheduledDate: LocalDate,
    val hourSlot: Int? = null,
    val reminderOffsetMinutes: Int? = null,
    val recurrenceId: String? = null,
    val recurrenceDate: LocalDate? = null,
    val originalDate: LocalDate? = null,
    val isCompleted: Boolean = false,
    val completedAt: Instant? = null,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant? = null,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
) {
    val isDeleted: Boolean get() = deletedAt != null

    val isRecurringOccurrence: Boolean get() = recurrenceId != null
}
