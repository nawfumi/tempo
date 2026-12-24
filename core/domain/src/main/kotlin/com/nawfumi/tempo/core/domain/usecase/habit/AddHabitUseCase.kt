package com.nawfumi.tempo.core.domain.usecase.habit

import com.nawfumi.tempo.core.common.id.IdProvider
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.HabitRepository
import com.nawfumi.tempo.core.domain.validation.HabitValidator
import com.nawfumi.tempo.core.model.habit.Habit
import javax.inject.Inject

/** Creates a habit after validating its name. */
class AddHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val timeProvider: TimeProvider,
    private val idProvider: IdProvider,
) {
    suspend operator fun invoke(
        name: String,
        reminderHour: Int? = null,
        reminderMinute: Int = 0,
    ): TempoResult<Habit> {
        val trimmedName = name.trim()
        HabitValidator.validate(trimmedName)?.let { return TempoResult.Failure(it) }
        HabitValidator.validateReminder(reminderHour, reminderMinute)?.let {
            return TempoResult.Failure(it)
        }

        val now = timeProvider.now()
        val habit = Habit(
            id = idProvider.newId(),
            name = trimmedName,
            createdAt = now,
            updatedAt = now,
            reminderHour = reminderHour,
            reminderMinute = reminderMinute,
        )

        return tempoCatching {
            habitRepository.upsertHabit(habit)
            habit
        }
    }
}
