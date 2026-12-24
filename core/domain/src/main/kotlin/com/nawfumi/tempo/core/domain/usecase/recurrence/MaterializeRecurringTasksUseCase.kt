package com.nawfumi.tempo.core.domain.usecase.recurrence

import com.nawfumi.tempo.core.common.id.IdProvider
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.RecurringTaskRepository
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.Task
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import javax.inject.Inject

/**
 * Materializes concrete task occurrences from recurrence definitions.
 *
 * Only a bounded horizon is generated ([HORIZON_DAYS] days from today) so a
 * daily recurrence never creates an unlimited future history. The unique
 * `(recurrenceId, recurrenceDate)` index makes the operation idempotent: an
 * occurrence that already exists, including a tombstoned one, is skipped.
 */
class MaterializeRecurringTasksUseCase @Inject constructor(
    private val recurringTaskRepository: RecurringTaskRepository,
    private val taskRepository: TaskRepository,
    private val timeProvider: TimeProvider,
    private val idProvider: IdProvider,
) {
    suspend operator fun invoke(from: LocalDate = timeProvider.today()): TempoResult<Int> =
        tempoCatching {
            val definitions = recurringTaskRepository.getActiveDefinitions()
            if (definitions.isEmpty()) return@tempoCatching 0

            val now = timeProvider.now()
            var inserted = 0

            definitions.forEach { definition ->
                // Start from the recurrence start so a future series is fully
                // materialized for its first [HORIZON_DAYS] days instead of
                // waiting until the series begins. A startDate in the past is
                // clamped to `from` so a series can never generate an
                // unbounded backlog of historical tasks.
                val firstDate = if (definition.startDate > from) definition.startDate else from
                val lastDate = firstDate.plus(HORIZON_DAYS - 1, DateTimeUnit.DAY)
                var date = firstDate
                while (date <= lastDate) {
                    if (definition.occursOn(date)) {
                        val occurrence = Task(
                            id = idProvider.newId(),
                            title = definition.title,
                            priority = definition.priority,
                            scheduledDate = date,
                            hourSlot = definition.hourSlot,
                            reminderOffsetMinutes = definition.reminderOffsetMinutes,
                            recurrenceId = definition.id,
                            recurrenceDate = date,
                            createdAt = now,
                            updatedAt = now,
                            syncStatus = SyncStatus.PENDING,
                        )
                        if (taskRepository.insertTaskIfAbsent(occurrence)) inserted++
                    }
                    date = date.plus(1, DateTimeUnit.DAY)
                }
            }
            inserted
        }

    companion object {
        /** Number of days, including today, that are materialized ahead. */
        const val HORIZON_DAYS = 14
    }
}
