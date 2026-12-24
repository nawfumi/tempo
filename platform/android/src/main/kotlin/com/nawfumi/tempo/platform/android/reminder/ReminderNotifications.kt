package com.nawfumi.tempo.platform.android.reminder

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.nawfumi.tempo.core.model.reminder.Reminder
import com.nawfumi.tempo.core.model.reminder.ReminderKind
import com.nawfumi.tempo.platform.android.AppLauncher
import com.nawfumi.tempo.platform.android.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Creates the notification channel and posts reminder notifications. */
@Singleton
class ReminderNotifications @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.reminder_channel_description)
        }
        manager.createNotificationChannel(channel)
    }

    /** Posts [reminder]; returns `false` when notifications are not allowed. */
    @SuppressLint("MissingPermission")
    fun show(reminder: Reminder): Boolean {
        if (!canNotify()) return false
        ensureChannel()

        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId(reminder.kind, reminder.targetId),
            AppLauncher.intent(context).apply {
                data = Uri.parse(
                    "tempo://notification/${reminder.kind.name.lowercase()}/${reminder.targetId}",
                )
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val body = when (reminder.kind) {
            ReminderKind.TASK -> R.string.reminder_task_body
            ReminderKind.HABIT -> R.string.reminder_habit_body
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(reminder.title)
            .setContentText(context.getString(body))
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context)
            .notify(notificationId(reminder.kind, reminder.targetId), notification)
        return true
    }

    private fun canNotify(): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun notificationId(kind: ReminderKind, targetId: String): Int =
        kind.ordinal * 100_003 + targetId.hashCode()

    companion object {
        const val CHANNEL_ID = "tempo_reminders"
    }
}
