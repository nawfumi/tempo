package com.nawfumi.tempo.core.domain.usecase.recurrence

import com.nawfumi.tempo.core.common.id.IdProvider
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.domain.repository.RecurringTaskRepository
import com.nawfumi.tempo.core.domain.validation.TaskValidator
import com.nawfumi.tempo.core.model.recurrence.RecurrenceKind
import com.nawfumi.tempo.core.model.recurrence.RecurringTask
import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.TaskPriority
import kotlinx.coroutines.flow.first
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import javax.inject.Inject

/**
 * Creates a recurrence definition and immediately materializes its occurrences
 * for the bounded horizon. Future occurrences are produced by the maintenance
 * worker, never by an unbounded generator.
 */
class AddRecurringTaskUseCase @Inject constructor(
    private val recurringTaskRepository: RecurringTaskRepository,
    private val preferencesRepository: PreferencesRepository,
    private val materializeRecurringTasks: MaterializeRecurringTasksUseCase,
    private val timeProvider: TimeProvider,
    private val idProvider: IdProvider,
) {
    suspend operator fun invoke(
        title: String,
        priority: TaskPriority,
        startDate: LocalDate,
        hourSlot: Int?,
        recurrenceKind: RecurrenceKind,
        weekdays: Set<DayOfWeek>,
        reminderOffsetMinutes: Int? = null,
    ): TempoResult<RecurringTask> {
        val preferences = when (
            val result = tempoCatching { preferencesRepository.preferences.first() }
        ) {
            is TempoResult.Success -> result.value
            is TempoResult.Failure -> return result
        }

        val trimmedTitle = title.trim()
        TaskValidator.validate(
            title = trimmedTitle,
            hourSlot = hourSlot,
            hourRange = preferences.scheduleHourRange,
            reminderOffsetMinutes = reminderOffsetMinutes,
        )?.let { return TempoResult.Failure(it) }

        val now = timeProvider.now()
        val definition = RecurringTask(
            id = idProvider.newId(),
            title = trimmedTitle,
            priority = priority,
            hourSlot = hourSlot,
            startDate = startDate,
            recurrenceKind = recurrenceKind,
            weekdays = if (recurrenceKind == RecurrenceKind.DAILY) emptySet() else weekdays,
            reminderOffsetMinutes = reminderOffsetMinutes,
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING,
        )

        return tempoCatching {
            recurringTaskRepository.upsertDefinition(definition)
            // The definition is already persisted. Initial materialization is
            // best-effort: a TempoResult.Failure here is retried by the daily
            // maintenance worker (and when Home opens again).
            materializeRecurringTasks()
            definition
        }
    }
}
