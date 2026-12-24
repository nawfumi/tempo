package com.nawfumi.tempo.core.domain.usecase.task

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.Task
import kotlinx.datetime.LocalDate
import javax.inject.Inject

/**
 * Moves a set of unfinished tasks to today in one idempotent operation.
 *
 * Each task keeps its identifier, so history and synchronization identity are
 * preserved. The first date it was scheduled on is recorded in
 * [Task.originalDate]. Tasks that are already on or after [today] are ignored,
 * so confirming a stale preview twice cannot move the same work twice.
 */
class RolloverTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(
        tasks: List<Task>,
        today: LocalDate = timeProvider.today(),
    ): TempoResult<Int> = tempoCatching {
        val now = timeProvider.now()
        // Reload every task so a preview that was opened earlier can never
        // overwrite newer edits, and a task deleted in the meantime is not
        // brought back.
        val moved = tasks
            .distinctBy { it.id }
            .mapNotNull { taskRepository.getTask(it.id) }
            .filter { !it.isDeleted && !it.isCompleted && it.scheduledDate < today }
            .map { task ->
                task.copy(
                    scheduledDate = today,
                    originalDate = task.originalDate ?: task.scheduledDate,
                    updatedAt = now,
                    syncStatus = SyncStatus.PENDING,
                )
            }

        if (moved.isNotEmpty()) {
            taskRepository.upsertTasks(moved)
        }
        moved.size
    }
}
