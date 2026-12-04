package com.nawfumi.tempo.core.domain.usecase.preferences

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.domain.validation.PreferencesValidator
import javax.inject.Inject

/** Validates and persists the schedule hour range. */
class SetScheduleRangeUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) {
    suspend operator fun invoke(startHour: Int, endHour: Int): TempoResult<Unit> {
        PreferencesValidator.validateScheduleRange(startHour, endHour)?.let {
            return TempoResult.Failure(it)
        }
        return tempoCatching { preferencesRepository.setScheduleRange(startHour, endHour) }
    }
}
