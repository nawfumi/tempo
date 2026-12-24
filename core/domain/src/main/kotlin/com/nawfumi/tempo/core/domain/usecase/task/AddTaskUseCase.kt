package com.nawfumi.tempo.core.domain.usecase.task

import com.nawfumi.tempo.core.common.id.IdProvider
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.domain.validation.TaskValidator
import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.Task
import com.nawfumi.tempo.core.model.task.TaskPriority
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import javax.inject.Inject

/** Creates and persists a new task after validating the input. */
class AddTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val preferencesRepository: PreferencesRepository,
    private val timeProvider: TimeProvider,
    private val idProvider: IdProvider,
) {
    suspend operator fun invoke(
        title: String,
        priority: TaskPriority,
        scheduledDate: LocalDate,
        hourSlot: Int? = null,
        reminderOffsetMinutes: Int? = null,
    ): TempoResult<Task> {
        val preferences = when (
            val result = tempoCatching { preferencesRepository.preferences.first() }
        ) {
            is TempoResult.Success -> result.value
            is TempoResult.Failure -> return result
        }

        val trimmedTitle = title.trim()
        TaskValidator.validate(
            title = trimmedTitle,
            hourSlot = hourSlot,
            hourRange = preferences.scheduleHourRange,
            reminderOffsetMinutes = reminderOffsetMinutes,
        )?.let {
            return TempoResult.Failure(it)
        }

        val now = timeProvider.now()
        val task = Task(
            id = idProvider.newId(),
            title = trimmedTitle,
            priority = priority,
            scheduledDate = scheduledDate,
            hourSlot = hourSlot,
            reminderOffsetMinutes = reminderOffsetMinutes,
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING,
        )

        return tempoCatching {
            taskRepository.upsertTask(task)
            task
        }
    }
}
