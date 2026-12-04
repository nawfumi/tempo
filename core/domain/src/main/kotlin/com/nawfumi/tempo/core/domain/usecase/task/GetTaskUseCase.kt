package com.nawfumi.tempo.core.domain.usecase.task

import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.task.Task
import javax.inject.Inject

/** Loads a single task, or `null` when it does not exist or was deleted. */
class GetTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(taskId: String): Task? = taskRepository.getTask(taskId)
}
