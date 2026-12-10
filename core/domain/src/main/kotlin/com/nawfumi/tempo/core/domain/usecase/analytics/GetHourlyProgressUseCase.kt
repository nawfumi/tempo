package com.nawfumi.tempo.core.domain.usecase.analytics

import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.progress.HourlyProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import javax.inject.Inject

/**
 * Observes completion counts grouped by scheduled hour for a calendar month.
 *
 * Only hours that actually contain tasks are returned, sorted with the
 * "Anytime" bucket (`null`) last. This keeps the pattern list focused instead
 * of showing 24 mostly empty rows.
 */
class GetHourlyProgressUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(year: Int, month: Int): Flow<List<HourlyProgress>> {
        val start = LocalDate(year, month, 1)
        val end = start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)

        return taskRepository.observeTasksBetween(start, end).map { tasks ->
            val tasksByHour = tasks.groupBy { it.hourSlot }
            tasksByHour.keys
                .sortedWith(nullsLast(naturalOrder()))
                .map { hour ->
                    val hourTasks = tasksByHour.getValue(hour)
                    HourlyProgress(
                        hour = hour,
                        totalTasks = hourTasks.size,
                        completedTasks = hourTasks.count { it.isCompleted },
                    )
                }
        }
    }
}
