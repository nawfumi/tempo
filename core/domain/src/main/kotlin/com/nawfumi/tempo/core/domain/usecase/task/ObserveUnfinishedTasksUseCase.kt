package com.nawfumi.tempo.core.domain.usecase.task

import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.task.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import javax.inject.Inject

/** Observes incomplete tasks scheduled before the given date. */
class ObserveUnfinishedTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(before: LocalDate): Flow<List<Task>> =
        taskRepository.observeUnfinishedTasks(before)
}
