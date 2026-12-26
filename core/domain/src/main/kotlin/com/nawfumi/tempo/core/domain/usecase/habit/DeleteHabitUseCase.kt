package com.nawfumi.tempo.core.domain.usecase.habit

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.HabitRepository
import com.nawfumi.tempo.core.model.habit.Habit
import javax.inject.Inject

/**
 * Soft-deletes a habit.
 *
 * Historical logs are preserved: the repository only tombstones the habit row.
 * Returns the tombstoned snapshot so the presentation layer can offer an undo
 * action without re-reading a row that is no longer visible to `getHabit`.
 */
class DeleteHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(habitId: String): TempoResult<Habit> {
        val existing = when (val result = tempoCatching { habitRepository.getHabit(habitId) }) {
            is TempoResult.Success -> result.value
                ?: return TempoResult.Failure(TempoError.NotFound("Habit $habitId was not found"))
            is TempoResult.Failure -> return result
        }

        val deletedAt = timeProvider.now()
        val tombstone = existing.copy(
            deletedAt = deletedAt,
            updatedAt = deletedAt,
        )

        return tempoCatching {
            habitRepository.deleteHabit(habitId, deletedAt)
            tombstone
        }
    }
}
