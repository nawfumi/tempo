package com.nawfumi.tempo.core.model.habit

import kotlinx.datetime.Instant

/**
 * A habit tracked as a monthly grid.
 *
 * [reminderHour] and [reminderMinute] define an optional daily reminder in the
 * user's local time. A `null` hour means reminders are disabled.
 */
data class Habit(
    val id: String,
    val name: String,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant? = null,
    val reminderHour: Int? = null,
    val reminderMinute: Int = 0,
) {
    val isDeleted: Boolean get() = deletedAt != null

    val hasReminder: Boolean get() = reminderHour != null
}
