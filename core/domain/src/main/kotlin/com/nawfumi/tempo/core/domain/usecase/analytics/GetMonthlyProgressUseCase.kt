package com.nawfumi.tempo.core.domain.usecase.analytics

import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.progress.DailyProgress
import com.nawfumi.tempo.core.model.progress.MonthlyProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import javax.inject.Inject

/**
 * Observes completion counts for every day of a month.
 *
 * Days without tasks are included with zero counts so charts and calendars have
 * a stable shape.
 */
class GetMonthlyProgressUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(year: Int, month: Int): Flow<MonthlyProgress> {
        val start = LocalDate(year, month, 1)
        val end = start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)

        return taskRepository.observeTasksBetween(start, end).map { tasks ->
            val tasksByDate = tasks.groupBy { it.scheduledDate }
            val days = generateSequence(start) { it.plus(1, DateTimeUnit.DAY) }
                .takeWhile { it <= end }
                .map { date ->
                    val dayTasks = tasksByDate[date].orEmpty()
                    DailyProgress(
                        date = date,
                        totalTasks = dayTasks.size,
                        completedTasks = dayTasks.count { it.isCompleted },
                    )
                }
                .toList()

            MonthlyProgress(year = year, month = month, days = days)
        }
    }
}
