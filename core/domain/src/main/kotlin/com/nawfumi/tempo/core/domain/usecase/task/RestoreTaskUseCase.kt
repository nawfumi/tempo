package com.nawfumi.tempo.core.domain.usecase.task

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.Task
import javax.inject.Inject

/**
 * Restores a previously tombstoned task, clearing its deletion marker.
 *
 * Used by the Home screen's undo action. The caller passes the snapshot that
 * was returned by [DeleteTaskUseCase]; the row keeps its original identifier so
 * synchronization still treats it as the same record.
 */
class RestoreTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(task: Task): TempoResult<Task> {
        if (!task.isDeleted) {
            return TempoResult.Success(task)
        }

        val restored = task.copy(
            deletedAt = null,
            updatedAt = timeProvider.now(),
            syncStatus = SyncStatus.PENDING,
        )

        return tempoCatching {
            taskRepository.upsertTask(restored)
            restored
        }
    }
}
