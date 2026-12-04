package com.nawfumi.tempo.core.domain.usecase.analytics

import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.progress.DailyProgress
import com.nawfumi.tempo.core.model.progress.WeeklySummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import javax.inject.Inject

/** Observes completion counts for the seven days starting at [weekStart]. */
class GetWeeklySummaryUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(weekStart: LocalDate): Flow<WeeklySummary> {
        val end = weekStart.plus(6, DateTimeUnit.DAY)

        return taskRepository.observeTasksBetween(weekStart, end).map { tasks ->
            val tasksByDate = tasks.groupBy { it.scheduledDate }
            val days = (0..6).map { offset ->
                val date = weekStart.plus(offset, DateTimeUnit.DAY)
                val dayTasks = tasksByDate[date].orEmpty()
                DailyProgress(
                    date = date,
                    totalTasks = dayTasks.size,
                    completedTasks = dayTasks.count { it.isCompleted },
                )
            }

            WeeklySummary(startDate = weekStart, endDate = end, days = days)
        }
    }
}
