package com.nawfumi.tempo.core.domain.usecase.recurrence

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.RecurringTaskRepository
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import kotlinx.datetime.LocalDate
import javax.inject.Inject

/**
 * Stops a recurrence from generating further occurrences.
 *
 * Past occurrences survive unchanged. Occurrences already materialized after
 * [fromDate] are tombstoned so they disappear from the user's future schedule;
 * today's occurrence is preserved.
 */
class StopRecurringTaskUseCase @Inject constructor(
    private val recurringTaskRepository: RecurringTaskRepository,
    private val taskRepository: TaskRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(
        recurrenceId: String,
        fromDate: LocalDate = timeProvider.today(),
    ): TempoResult<Unit> {
        val definition = when (
            val result = tempoCatching { recurringTaskRepository.getDefinition(recurrenceId) }
        ) {
            is TempoResult.Success -> result.value
                ?: return TempoResult.Failure(
                    TempoError.NotFound("Recurrence $recurrenceId was not found"),
                )
            is TempoResult.Failure -> return result
        }

        val deletedAt = timeProvider.now()
        return tempoCatching {
            recurringTaskRepository.deleteDefinition(definition.id, deletedAt)
            taskRepository.deleteRecurrenceOccurrencesAfter(definition.id, fromDate, deletedAt)
        }
    }
}
