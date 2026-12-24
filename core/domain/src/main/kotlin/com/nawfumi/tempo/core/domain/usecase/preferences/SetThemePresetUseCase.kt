package com.nawfumi.tempo.core.domain.usecase.preferences

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.model.preferences.ThemePreset
import javax.inject.Inject

/** Persists the selected theme preset. */
class SetThemePresetUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) {
    suspend operator fun invoke(preset: ThemePreset): TempoResult<Unit> =
        tempoCatching { preferencesRepository.setThemePreset(preset) }
}
