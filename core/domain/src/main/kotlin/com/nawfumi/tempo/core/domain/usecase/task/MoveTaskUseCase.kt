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
import kotlinx.datetime.LocalDate
import javax.inject.Inject

/** Moves a task to another date and/or hour slot. */
class MoveTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val preferencesRepository: PreferencesRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(
        taskId: String,
        newDate: LocalDate,
        newHourSlot: Int? = null,
    ): TempoResult<Task> {
        val existing = when (val result = tempoCatching { taskRepository.getTask(taskId) }) {
            is TempoResult.Success -> result.value
                ?: return TempoResult.Failure(TempoError.NotFound("Task $taskId was not found"))
            is TempoResult.Failure -> return result
        }

        val preferences = when (
            val result = tempoCatching { preferencesRepository.preferences.first() }
        ) {
            is TempoResult.Success -> result.value
            is TempoResult.Failure -> return result
        }

        // Only validate the hour slot when it changes; moving a task whose
        // unchanged slot is outside a newly narrowed range must still work.
        val hourSlotToValidate = if (newHourSlot == existing.hourSlot) null else newHourSlot
        TaskValidator.validate(existing.title, hourSlotToValidate, preferences.scheduleHourRange)?.let {
            return TempoResult.Failure(it)
        }
        val reminderOffsetMinutes = if (newHourSlot == null) null else existing.reminderOffsetMinutes
        TaskValidator.validateReminder(newHourSlot, reminderOffsetMinutes)?.let {
            return TempoResult.Failure(it)
        }

        val updated = existing.copy(
            scheduledDate = newDate,
            hourSlot = newHourSlot,
            reminderOffsetMinutes = reminderOffsetMinutes,
            // Remember the first date the work was planned for, even after
            // repeated moves, without changing the task identity.
            originalDate = existing.originalDate
                ?: existing.scheduledDate.takeIf { newDate != existing.scheduledDate },
            updatedAt = timeProvider.now(),
            syncStatus = SyncStatus.PENDING,
        )

        return tempoCatching {
            taskRepository.upsertTask(updated)
            updated
        }
    }
}
