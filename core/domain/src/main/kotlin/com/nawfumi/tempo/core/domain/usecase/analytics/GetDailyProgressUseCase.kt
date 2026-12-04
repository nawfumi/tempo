package com.nawfumi.tempo.core.domain.usecase.analytics

import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.progress.DailyProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import javax.inject.Inject

/** Observes completion counts for a single day. */
class GetDailyProgressUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(date: LocalDate): Flow<DailyProgress> =
        taskRepository.observeTasks(date).map { tasks ->
            DailyProgress(
                date = date,
                totalTasks = tasks.size,
                completedTasks = tasks.count { it.isCompleted },
            )
        }
}
