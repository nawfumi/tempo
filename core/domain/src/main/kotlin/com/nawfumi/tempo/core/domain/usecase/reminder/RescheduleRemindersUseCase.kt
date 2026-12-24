package com.nawfumi.tempo.core.domain.usecase.reminder

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.domain.reminder.ReminderPlanner
import com.nawfumi.tempo.core.domain.reminder.ReminderScheduler
import com.nawfumi.tempo.core.domain.repository.HabitRepository
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.reminder.ReminderKind
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Rebuilds every pending reminder after events that invalidate platform
 * alarms, such as a device reboot, a time-zone change or an app update.
 *
 * Cancelling before scheduling makes the operation idempotent.
 */
class RescheduleRemindersUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val habitRepository: HabitRepository,
    private val preferencesRepository: PreferencesRepository,
    private val planner: ReminderPlanner,
    private val scheduler: ReminderScheduler,
) {
    suspend operator fun invoke(): TempoResult<Unit> = tempoCatching {
        val notificationsEnabled = preferencesRepository.preferences.first().notificationsEnabled
        val tasks = taskRepository.getTasksWithReminders()
        val habits = habitRepository.getHabitsWithReminders()

        tasks.forEach { scheduler.cancel(ReminderKind.TASK, it.id) }
        habits.forEach { scheduler.cancel(ReminderKind.HABIT, it.id) }

        if (notificationsEnabled) {
            tasks.forEach { task ->
                planner.taskReminder(task)?.let { scheduler.schedule(it) }
            }
            habits.forEach { habit ->
                planner.habitReminder(habit)?.let { scheduler.schedule(it) }
            }
        }
    }
}
