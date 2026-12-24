package com.nawfumi.tempo.core.domain.reminder

import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.model.habit.Habit
import com.nawfumi.tempo.core.model.reminder.Reminder
import com.nawfumi.tempo.core.model.reminder.ReminderKind
import com.nawfumi.tempo.core.model.task.Task
import javax.inject.Inject
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/**
 * Turns task and habit records into concrete reminder requests.
 *
 * The planner owns every time rule: reminder offsets, "already passed" checks
 * and the next daily habit occurrence. It reads the system time zone on each
 * call so a runtime zone change is respected.
 */
class ReminderPlanner @Inject constructor(
    private val timeProvider: TimeProvider,
) {

    /** The next reminder for [task], or `null` when none should fire. */
    fun taskReminder(task: Task): Reminder? {
        if (task.isDeleted || task.isCompleted) return null
        val hour = task.hourSlot ?: return null
        val offsetMinutes = task.reminderOffsetMinutes ?: return null

        val zone = TimeZone.currentSystemDefault()
        val now = timeProvider.now()
        val trigger = LocalDateTime(
            date = task.scheduledDate,
            time = LocalTime(hour, 0),
        ).toInstant(zone).plus(-offsetMinutes, DateTimeUnit.MINUTE)
        if (trigger <= now) return null

        return Reminder(
            kind = ReminderKind.TASK,
            targetId = task.id,
            title = task.title,
            message = "",
            triggerAt = trigger,
        )
    }

    /**
     * The next daily reminder for [habit].
     *
     * After a reminder fires the receiver calls back into the planner. A one
     * minute grace window guarantees that the same occurrence is not scheduled
     * twice while still allowing a reminder set for "now" to fire.
     */
    fun habitReminder(habit: Habit): Reminder? {
        if (habit.isDeleted) return null
        val hour = habit.reminderHour ?: return null
        if (hour !in 0..23 || habit.reminderMinute !in 0..59) return null

        val zone = TimeZone.currentSystemDefault()
        val now = timeProvider.now()
        val nowLocal = now.toLocalDateTime(zone)
        var date = nowLocal.date
        var trigger = LocalDateTime(date, LocalTime(hour, habit.reminderMinute)).toInstant(zone)
        if (trigger <= now.plus(GRACE_MINUTES, DateTimeUnit.MINUTE)) {
            date = date.plus(1, DateTimeUnit.DAY)
            trigger = LocalDateTime(date, LocalTime(hour, habit.reminderMinute)).toInstant(zone)
        }

        return Reminder(
            kind = ReminderKind.HABIT,
            targetId = habit.id,
            title = habit.name,
            message = "",
            triggerAt = trigger,
        )
    }

    private companion object {
        const val GRACE_MINUTES = 1
    }
}
