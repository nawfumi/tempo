package com.nawfumi.tempo.core.domain.usecase.preferences

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.model.prayer.PrayerCalculationMethod
import javax.inject.Inject

/** Persists the selected prayer-time calculation convention. */
class SetPrayerCalculationMethodUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) {
    suspend operator fun invoke(method: PrayerCalculationMethod): TempoResult<Unit> =
        tempoCatching { preferencesRepository.setPrayerCalculationMethod(method) }
}
