package com.nawfumi.tempo.platform.android.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.reminder.ReminderSync
import com.nawfumi.tempo.core.domain.repository.HabitRepository
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.reminder.Reminder
import com.nawfumi.tempo.core.model.reminder.ReminderKind
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Handles a fired reminder alarm.
 *
 * The persisted record and preference are reloaded before posting, so a stale
 * alarm cannot notify for a deleted/completed record or when notifications
 * were disabled after scheduling. Habit reminders reschedule only themselves.
 */
@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {

    @Inject
    lateinit var notifications: ReminderNotifications

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    @Inject
    lateinit var taskRepository: TaskRepository

    @Inject
    lateinit var habitRepository: HabitRepository

    @Inject
    lateinit var reminderSync: ReminderSync

    @Inject
    lateinit var timeProvider: TimeProvider

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMIND) return

        val kind = intent.getStringExtra(EXTRA_KIND)
            ?.let { stored -> ReminderKind.entries.firstOrNull { it.name == stored } }
            ?: return
        val targetId = intent.getStringExtra(EXTRA_TARGET_ID) ?: return

        val pendingResult = goAsync()
        scope.launch {
            try {
                val enabled = preferencesRepository.preferences.first().notificationsEnabled
                when (kind) {
                    ReminderKind.TASK -> {
                        val task = taskRepository.getTask(targetId)
                        if (enabled && task != null && !task.isDeleted && !task.isCompleted) {
                            notifications.show(
                                Reminder(
                                    kind = kind,
                                    targetId = targetId,
                                    title = task.title,
                                    message = "",
                                    triggerAt = timeProvider.now(),
                                ),
                            )
                        }
                    }

                    ReminderKind.HABIT -> {
                        val habit = habitRepository.getHabit(targetId)
                        if (habit == null) {
                            reminderSync.cancelHabit(targetId)
                        } else {
                            if (enabled && !habit.isDeleted) {
                                notifications.show(
                                    Reminder(
                                        kind = kind,
                                        targetId = targetId,
                                        title = habit.name,
                                        message = "",
                                        triggerAt = timeProvider.now(),
                                    ),
                                )
                            }
                            // Reschedule only the habit that fired so other
                            // habits due at the same time are not cancelled.
                            reminderSync.syncHabit(habit)
                        }
                    }
                }
            } catch (_: Exception) {
                // Reminder delivery is best-effort; never crash the process.
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_REMIND = "com.nawfumi.tempo.action.REMIND"
        const val EXTRA_KIND = "reminder_kind"
        const val EXTRA_TARGET_ID = "reminder_target_id"
        const val EXTRA_TITLE = "reminder_title"
    }
}
