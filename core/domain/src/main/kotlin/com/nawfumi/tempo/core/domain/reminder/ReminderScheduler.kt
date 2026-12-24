package com.nawfumi.tempo.core.domain.reminder

import com.nawfumi.tempo.core.model.reminder.Reminder
import com.nawfumi.tempo.core.model.reminder.ReminderKind

/**
 * Platform-independent scheduling contract for local notifications.
 *
 * Implementations decide whether to use `AlarmManager`, `WorkManager` or a
 * platform-specific equivalent. Scheduling the same reminder twice must
 * replace the previous request rather than create a duplicate.
 */
interface ReminderScheduler {
    /** Schedules [reminder], replacing any pending request for its target. */
    suspend fun schedule(reminder: Reminder)

    /** Cancels the pending reminder for a target, if any. */
    suspend fun cancel(kind: ReminderKind, targetId: String)
}
