package com.nawfumi.tempo.core.domain.usecase.task

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import javax.inject.Inject

/** Soft-deletes a task by writing a synchronization tombstone. */
class DeleteTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(taskId: String): TempoResult<Unit> {
        val existing = when (val result = tempoCatching { taskRepository.getTask(taskId) }) {
            is TempoResult.Success -> result.value
            is TempoResult.Failure -> return result
        }

        if (existing == null) {
            return TempoResult.Failure(TempoError.NotFound("Task $taskId was not found"))
        }

        return tempoCatching {
            taskRepository.deleteTask(taskId, timeProvider.now())
        }
    }
}
