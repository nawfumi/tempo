package com.nawfumi.tempo.core.domain.usecase.habit

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.HabitRepository
import javax.inject.Inject

/**
 * Soft-deletes a habit.
 *
 * Historical logs are preserved: the repository only tombstones the habit row.
 */
class DeleteHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(habitId: String): TempoResult<Unit> {
        val existing = when (val result = tempoCatching { habitRepository.getHabit(habitId) }) {
            is TempoResult.Success -> result.value
            is TempoResult.Failure -> return result
        }

        if (existing == null) {
            return TempoResult.Failure(TempoError.NotFound("Habit $habitId was not found"))
        }

        return tempoCatching {
            habitRepository.deleteHabit(habitId, timeProvider.now())
        }
    }
}
