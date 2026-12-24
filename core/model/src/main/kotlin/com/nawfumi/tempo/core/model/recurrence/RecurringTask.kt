package com.nawfumi.tempo.core.model.recurrence

import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.TaskPriority
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/** How a [RecurringTask] repeats. */
enum class RecurrenceKind {
    DAILY,
    WEEKLY,
}

/**
 * A definition that materializes task occurrences.
 *
 * Only the concrete task rows are stored for a bounded horizon; the definition
 * itself never generates an unlimited future history.
 *
 * [weekdays] is only meaningful for [RecurrenceKind.WEEKLY]. An empty set means
 * the schedule repeats on [startDate]'s weekday.
 */
data class RecurringTask(
    val id: String,
    val title: String,
    val priority: TaskPriority,
    val hourSlot: Int?,
    val startDate: LocalDate,
    val recurrenceKind: RecurrenceKind,
    val weekdays: Set<DayOfWeek> = emptySet(),
    val reminderOffsetMinutes: Int? = null,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant? = null,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
) {
    val isDeleted: Boolean get() = deletedAt != null

    /** Whether this definition produces an occurrence on [date]. */
    fun occursOn(date: LocalDate): Boolean {
        if (date < startDate) return false
        return when (recurrenceKind) {
            RecurrenceKind.DAILY -> true
            RecurrenceKind.WEEKLY -> date.dayOfWeek in effectiveWeekdays
        }
    }

    private val effectiveWeekdays: Set<DayOfWeek>
        get() = weekdays.ifEmpty { setOf(startDate.dayOfWeek) }
}
