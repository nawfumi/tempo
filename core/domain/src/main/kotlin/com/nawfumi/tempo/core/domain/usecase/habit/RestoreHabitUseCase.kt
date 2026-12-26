package com.nawfumi.tempo.core.domain.usecase.habit

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.HabitRepository
import com.nawfumi.tempo.core.model.habit.Habit
import javax.inject.Inject

/**
 * Restores a previously tombstoned habit, clearing its deletion marker.
 *
 * Used by the tracker's undo action. The caller passes the snapshot returned
 * by [DeleteHabitUseCase]; the row keeps its original identifier and its
 * historical logs remain intact. Upserting also re-registers the habit's
 * reminder if one was configured.
 */
class RestoreHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(habit: Habit): TempoResult<Habit> {
        if (!habit.isDeleted) {
            return TempoResult.Success(habit)
        }

        val restored = habit.copy(
            deletedAt = null,
            updatedAt = timeProvider.now(),
        )

        return tempoCatching {
            habitRepository.upsertHabit(restored)
            restored
        }
    }
}
