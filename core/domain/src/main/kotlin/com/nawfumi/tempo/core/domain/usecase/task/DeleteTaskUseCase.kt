package com.nawfumi.tempo.core.domain.usecase.task

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.Task
import javax.inject.Inject

/**
 * Soft-deletes a task by writing a synchronization tombstone.
 *
 * Returns the tombstoned snapshot so the presentation layer can offer an undo
 * action without re-reading a row that is no longer visible to `getTask`.
 */
class DeleteTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(taskId: String): TempoResult<Task> {
        val existing = when (val result = tempoCatching { taskRepository.getTask(taskId) }) {
            is TempoResult.Success -> result.value
                ?: return TempoResult.Failure(TempoError.NotFound("Task $taskId was not found"))
            is TempoResult.Failure -> return result
        }

        val deletedAt = timeProvider.now()
        val tombstone = existing.copy(
            deletedAt = deletedAt,
            updatedAt = deletedAt,
            syncStatus = SyncStatus.PENDING,
        )

        return tempoCatching {
            taskRepository.deleteTask(taskId, deletedAt)
            tombstone
        }
    }
}
