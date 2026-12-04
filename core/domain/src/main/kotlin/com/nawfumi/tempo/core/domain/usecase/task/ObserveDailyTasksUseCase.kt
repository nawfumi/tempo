package com.nawfumi.tempo.core.domain.usecase.task

import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.task.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import javax.inject.Inject

/** Observes the tasks scheduled for one calendar day. */
class ObserveDailyTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(date: LocalDate): Flow<List<Task>> = taskRepository.observeTasks(date)
}
