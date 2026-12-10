package com.nawfumi.tempo.core.domain.usecase.analytics

import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.progress.DailyProgress
import com.nawfumi.tempo.core.model.progress.HourlyProgress
import com.nawfumi.tempo.core.model.progress.MonthlyAnalytics
import com.nawfumi.tempo.core.model.progress.MonthlyProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import javax.inject.Inject

/**
 * Observes the month-scoped task analytics in one query.
 *
 * Daily completion and hourly patterns both need the same month of tasks, so
 * they are aggregated together instead of subscribing to the repository twice.
 * Days without tasks keep zero counts for a stable chart shape, and only hours
 * that contain tasks are returned, sorted with Anytime (`null`) last.
 */
class GetMonthlyAnalyticsUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(year: Int, month: Int): Flow<MonthlyAnalytics> {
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

            val tasksByHour = tasks.groupBy { it.hourSlot }
            val hourly = tasksByHour.keys
                .sortedWith(nullsLast(naturalOrder()))
                .map { hour ->
                    val hourTasks = tasksByHour.getValue(hour)
                    HourlyProgress(
                        hour = hour,
                        totalTasks = hourTasks.size,
                        completedTasks = hourTasks.count { it.isCompleted },
                    )
                }

            MonthlyAnalytics(
                progress = MonthlyProgress(year = year, month = month, days = days),
                hourly = hourly,
            )
        }
    }
}
