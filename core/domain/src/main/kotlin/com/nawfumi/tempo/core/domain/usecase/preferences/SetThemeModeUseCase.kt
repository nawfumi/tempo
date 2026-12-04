package com.nawfumi.tempo.core.domain.usecase.preferences

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.model.preferences.ThemeMode
import javax.inject.Inject

/** Persists the selected theme mode. */
class SetThemeModeUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) {
    suspend operator fun invoke(mode: ThemeMode): TempoResult<Unit> =
        tempoCatching { preferencesRepository.setThemeMode(mode) }
}
