package com.nawfumi.tempo.core.domain.usecase.habit

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.HabitRepository
import com.nawfumi.tempo.core.domain.validation.HabitValidator
import com.nawfumi.tempo.core.model.habit.Habit
import javax.inject.Inject

/**
 * Enables, changes or disables the daily reminder of a habit.
 *
 * Passing a `null` [hour] disables the reminder. The habit name and history are
 * untouched.
 */
class SetHabitReminderUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(
        habitId: String,
        hour: Int?,
        minute: Int = 0,
    ): TempoResult<Habit> {
        HabitValidator.validateReminder(hour, minute)?.let { return TempoResult.Failure(it) }

        val existing = when (val result = tempoCatching { habitRepository.getHabit(habitId) }) {
            is TempoResult.Success -> result.value
                ?: return TempoResult.Failure(TempoError.NotFound("Habit $habitId was not found"))
            is TempoResult.Failure -> return result
        }

        if (existing.reminderHour == hour && existing.reminderMinute == minute) {
            return TempoResult.Success(existing)
        }

        val updated = existing.copy(
            reminderHour = hour,
            reminderMinute = minute,
            updatedAt = timeProvider.now(),
        )

        return tempoCatching {
            habitRepository.upsertHabit(updated)
            updated
        }
    }
}
