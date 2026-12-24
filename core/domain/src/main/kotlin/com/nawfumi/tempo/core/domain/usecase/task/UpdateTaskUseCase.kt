package com.nawfumi.tempo.core.domain.usecase.task

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.domain.validation.TaskValidator
import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.Task
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Updates an existing task.
 *
 * The identifier and creation timestamp are preserved; completion state is
 * managed by [CompleteTaskUseCase].
 */
class UpdateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val preferencesRepository: PreferencesRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(task: Task): TempoResult<Task> {
        val existing = when (val result = tempoCatching { taskRepository.getTask(task.id) }) {
            is TempoResult.Success -> result.value
                ?: return TempoResult.Failure(TempoError.NotFound("Task ${task.id} was not found"))
            is TempoResult.Failure -> return result
        }

        val preferences = when (
            val result = tempoCatching { preferencesRepository.preferences.first() }
        ) {
            is TempoResult.Success -> result.value
            is TempoResult.Failure -> return result
        }

        val trimmedTitle = task.title.trim()
        // Only validate the hour slot when the user actually changes it. An
        // older task may legitimately sit outside the current schedule range
        // after the range is narrowed in Settings; editing its title or
        // priority must not fail because of that.
        val hourSlotToValidate = if (task.hourSlot == existing.hourSlot) null else task.hourSlot
        TaskValidator.validate(trimmedTitle, hourSlotToValidate, preferences.scheduleHourRange)?.let {
            return TempoResult.Failure(it)
        }
        TaskValidator.validateReminder(task.hourSlot, task.reminderOffsetMinutes)?.let {
            return TempoResult.Failure(it)
        }

        val updated = existing.copy(
            title = trimmedTitle,
            priority = task.priority,
            scheduledDate = task.scheduledDate,
            hourSlot = task.hourSlot,
            reminderOffsetMinutes = task.reminderOffsetMinutes,
            updatedAt = timeProvider.now(),
            syncStatus = SyncStatus.PENDING,
        )

        return tempoCatching {
            taskRepository.upsertTask(updated)
            updated
        }
    }
}
