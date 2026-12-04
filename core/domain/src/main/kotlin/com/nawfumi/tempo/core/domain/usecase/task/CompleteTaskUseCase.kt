package com.nawfumi.tempo.core.domain.usecase.task

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.Task
import javax.inject.Inject

/** Completes or re-opens a task. Completion is intentionally reversible. */
class CompleteTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(taskId: String, completed: Boolean = true): TempoResult<Task> {
        val existing = when (val result = tempoCatching { taskRepository.getTask(taskId) }) {
            is TempoResult.Success -> result.value
                ?: return TempoResult.Failure(TempoError.NotFound("Task $taskId was not found"))
            is TempoResult.Failure -> return result
        }

        // Idempotent: re-applying the current state must not move the
        // completion timestamp or mark the row dirty for synchronization.
        if (existing.isCompleted == completed) {
            return TempoResult.Success(existing)
        }

        val now = timeProvider.now()
        val updated = existing.copy(
            isCompleted = completed,
            completedAt = if (completed) now else null,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING,
        )

        return tempoCatching {
            taskRepository.upsertTask(updated)
            updated
        }
    }
}
