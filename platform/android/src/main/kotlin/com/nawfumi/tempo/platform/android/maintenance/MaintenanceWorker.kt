package com.nawfumi.tempo.platform.android.maintenance

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.domain.usecase.recurrence.MaterializeRecurringTasksUseCase
import com.nawfumi.tempo.core.domain.usecase.reminder.RescheduleRemindersUseCase
import com.nawfumi.tempo.core.domain.widget.TaskWidgetUpdater
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * Daily background maintenance: extend the recurring-task horizon, rebuild
 * reminders after time changes and refresh the widget date.
 *
 * The worker resolves its dependencies through a Hilt entry point instead of a
 * custom WorkerFactory, keeping WorkManager's default initializer intact.
 */
class MaintenanceWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            MaintenanceEntryPoint::class.java,
        )
        return try {
            // Use cases report failures through TempoResult rather than
            // throwing, so inspect the result explicitly to trigger retries.
            val materialized = entryPoint.materializeRecurringTasks()()
            val reminders = entryPoint.rescheduleReminders()()
            if (materialized is TempoResult.Failure || reminders is TempoResult.Failure) {
                Result.retry()
            } else {
                entryPoint.taskWidgetUpdater().requestUpdate()
                Result.success()
            }
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface MaintenanceEntryPoint {
    fun materializeRecurringTasks(): MaterializeRecurringTasksUseCase

    fun rescheduleReminders(): RescheduleRemindersUseCase

    fun taskWidgetUpdater(): TaskWidgetUpdater
}
