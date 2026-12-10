package com.nawfumi.tempo.core.domain.usecase.analytics

import com.nawfumi.tempo.core.domain.repository.HabitLogRepository
import com.nawfumi.tempo.core.model.habit.HabitStatus
import com.nawfumi.tempo.core.model.progress.HabitCompletion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import javax.inject.Inject

/**
 * Observes habit completion for a calendar month.
 *
 * Only recorded entries are counted: a completed or missed day is an explicit
 * signal, while a blank day means the user never recorded anything that day.
 */
class GetHabitCompletionUseCase @Inject constructor(
    private val habitLogRepository: HabitLogRepository,
) {
    operator fun invoke(year: Int, month: Int): Flow<HabitCompletion> {
        val start = LocalDate(year, month, 1)
        val end = start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)

        return habitLogRepository.observeLogsBetween(start, end).map { logs ->
            HabitCompletion(
                completedEntries = logs.count { it.status == HabitStatus.COMPLETED },
                missedEntries = logs.count { it.status == HabitStatus.MISSED },
            )
        }
    }
}
