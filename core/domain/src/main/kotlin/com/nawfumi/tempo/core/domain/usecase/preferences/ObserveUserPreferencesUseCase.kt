package com.nawfumi.tempo.core.domain.usecase.preferences

import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.model.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Observes user settings. */
class ObserveUserPreferencesUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) {
    operator fun invoke(): Flow<UserPreferences> = preferencesRepository.preferences
}
