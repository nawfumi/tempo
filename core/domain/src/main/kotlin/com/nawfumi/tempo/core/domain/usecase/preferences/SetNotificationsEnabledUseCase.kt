package com.nawfumi.tempo.core.domain.usecase.preferences

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import javax.inject.Inject

/** Enables or disables reminders. */
class SetNotificationsEnabledUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) {
    suspend operator fun invoke(enabled: Boolean): TempoResult<Unit> =
        tempoCatching { preferencesRepository.setNotificationsEnabled(enabled) }
}
