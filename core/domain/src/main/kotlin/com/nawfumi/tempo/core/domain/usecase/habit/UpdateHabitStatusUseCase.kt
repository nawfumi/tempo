package com.nawfumi.tempo.core.domain.usecase.habit

import com.nawfumi.tempo.core.common.id.IdProvider
import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.HabitLogRepository
import com.nawfumi.tempo.core.domain.repository.HabitRepository
import com.nawfumi.tempo.core.model.habit.HabitLog
import com.nawfumi.tempo.core.model.habit.HabitStatus
import kotlinx.datetime.LocalDate
import javax.inject.Inject

/**
 * Records a habit's state for a day.
 *
 * Reuses the existing log for `(habitId, date)` so the unique constraint is
 * never violated and the log keeps a stable identifier.
 */
class UpdateHabitStatusUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val habitLogRepository: HabitLogRepository,
    private val timeProvider: TimeProvider,
    private val idProvider: IdProvider,
) {
    suspend operator fun invoke(
        habitId: String,
        date: LocalDate,
        status: HabitStatus,
    ): TempoResult<HabitLog> {
        val habit = when (val result = tempoCatching { habitRepository.getHabit(habitId) }) {
            is TempoResult.Success -> result.value
            is TempoResult.Failure -> return result
        }

        if (habit == null) {
            return TempoResult.Failure(TempoError.NotFound("Habit $habitId was not found"))
        }

        val existing = when (
            val result = tempoCatching { habitLogRepository.getLog(habitId, date) }
        ) {
            is TempoResult.Success -> result.value
            is TempoResult.Failure -> return result
        }

        val now = timeProvider.now()
        val log = existing?.copy(status = status, updatedAt = now)
            ?: HabitLog(
                id = idProvider.newId(),
                habitId = habitId,
                date = date,
                status = status,
                updatedAt = now,
            )

        return tempoCatching {
            habitLogRepository.upsertLog(log)
            log
        }
    }
}
