package com.nawfumi.tempo.core.domain.reminder

import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.model.habit.Habit
import com.nawfumi.tempo.core.model.reminder.ReminderKind
import com.nawfumi.tempo.core.model.task.Task
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

/**
 * Keeps the platform alarm for a single record in sync with its persisted
 * state.
 *
 * Repository implementations call [syncTask] and [syncHabit] after every
 * mutation, so creating, editing, completing, deleting or restoring a record
 * immediately updates its reminder. Scheduling failures are swallowed: a
 * notification problem must never make saving user data fail.
 */
class ReminderSync @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val planner: ReminderPlanner,
    private val scheduler: ReminderScheduler,
) {

    suspend fun syncTask(task: Task) {
        safe {
            scheduler.cancel(ReminderKind.TASK, task.id)
            if (!notificationsEnabled()) return@safe
            planner.taskReminder(task)?.let { scheduler.schedule(it) }
        }
    }

    suspend fun syncHabit(habit: Habit) {
        safe {
            scheduler.cancel(ReminderKind.HABIT, habit.id)
            if (!notificationsEnabled()) return@safe
            planner.habitReminder(habit)?.let { scheduler.schedule(it) }
        }
    }

    suspend fun cancelTask(taskId: String) {
        safe { scheduler.cancel(ReminderKind.TASK, taskId) }
    }

    suspend fun cancelHabit(habitId: String) {
        safe { scheduler.cancel(ReminderKind.HABIT, habitId) }
    }

    private suspend fun notificationsEnabled(): Boolean =
        preferencesRepository.preferences.first().notificationsEnabled

    private suspend fun safe(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Reminders are best-effort. The persisted record remains valid.
        }
    }
}
