package com.nawfumi.tempo.core.domain.usecase.habit

import com.nawfumi.tempo.core.domain.repository.HabitLogRepository
import com.nawfumi.tempo.core.model.habit.HabitLog
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import javax.inject.Inject

/** Observes every habit log in a calendar month. */
class ObserveMonthlyHabitLogsUseCase @Inject constructor(
    private val habitLogRepository: HabitLogRepository,
) {
    operator fun invoke(year: Int, month: Int): Flow<List<HabitLog>> {
        val start = LocalDate(year, month, 1)
        val end = start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
        return habitLogRepository.observeLogsBetween(start, end)
    }
}
