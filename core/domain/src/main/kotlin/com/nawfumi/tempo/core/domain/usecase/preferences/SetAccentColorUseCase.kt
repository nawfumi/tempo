package com.nawfumi.tempo.core.domain.usecase.preferences

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.model.preferences.ColorChoice
import javax.inject.Inject

/** Persists the optional accent color override. */
class SetAccentColorUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) {
    suspend operator fun invoke(color: ColorChoice): TempoResult<Unit> =
        tempoCatching { preferencesRepository.setAccentColor(color) }
}
