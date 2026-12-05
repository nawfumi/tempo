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
 * Renames an existing habit.
 *
 * The identifier and creation timestamp are preserved; historical logs are
 * untouched because they reference the habit by identifier.
 */
class RenameHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(habitId: String, name: String): TempoResult<Habit> {
        val existing = when (val result = tempoCatching { habitRepository.getHabit(habitId) }) {
            is TempoResult.Success -> result.value
                ?: return TempoResult.Failure(TempoError.NotFound("Habit $habitId was not found"))
            is TempoResult.Failure -> return result
        }

        val trimmedName = name.trim()
        HabitValidator.validate(trimmedName)?.let { return TempoResult.Failure(it) }

        // No-op rename: skip the write and timestamp bump.
        if (trimmedName == existing.name) {
            return TempoResult.Success(existing)
        }

        val updated = existing.copy(
            name = trimmedName,
            updatedAt = timeProvider.now(),
        )

        return tempoCatching {
            habitRepository.upsertHabit(updated)
            updated
        }
    }
}
