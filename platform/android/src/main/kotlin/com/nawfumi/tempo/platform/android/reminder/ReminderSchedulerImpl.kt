package com.nawfumi.tempo.platform.android.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.nawfumi.tempo.core.domain.reminder.ReminderScheduler
import com.nawfumi.tempo.core.model.reminder.Reminder
import com.nawfumi.tempo.core.model.reminder.ReminderKind
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AlarmManager-backed reminder scheduler.
 *
 * Uses `setAndAllowWhileIdle` rather than exact alarms: it needs no special
 * alarm permission on Android 12+, survives Doze windows and still fires close
 * to the requested time. Every reminder is a one-shot alarm; habit reminders
 * are re-scheduled by [ReminderReceiver] after they fire.
 */
@Singleton
class ReminderSchedulerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notifications: ReminderNotifications,
) : ReminderScheduler {

    private val alarmManager: AlarmManager? =
        context.getSystemService(AlarmManager::class.java)

    override suspend fun schedule(reminder: Reminder) {
        val manager = alarmManager ?: return
        notifications.ensureChannel()

        val pendingIntent = pendingIntent(reminder.kind, reminder.targetId, reminder.title)
        manager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            reminder.triggerAt.toEpochMilliseconds(),
            pendingIntent,
        )
    }

    override suspend fun cancel(kind: ReminderKind, targetId: String) {
        val manager = alarmManager ?: return
        val pendingIntent = pendingIntent(kind, targetId, title = null)
        manager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun pendingIntent(
        kind: ReminderKind,
        targetId: String,
        title: String?,
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMIND
            // A unique data URI guarantees distinct PendingIntents even if two
            // targets happen to share a String.hashCode request code.
            data = Uri.parse("tempo://reminder/${kind.name.lowercase()}/$targetId")
            putExtra(ReminderReceiver.EXTRA_KIND, kind.name)
            putExtra(ReminderReceiver.EXTRA_TARGET_ID, targetId)
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(kind, targetId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun requestCode(kind: ReminderKind, targetId: String): Int =
        kind.ordinal * 100_003 + targetId.hashCode()
}
