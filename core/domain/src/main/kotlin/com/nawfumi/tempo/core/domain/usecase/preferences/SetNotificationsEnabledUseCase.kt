package com.nawfumi.tempo.core.domain.usecase.preferences

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.domain.usecase.reminder.RescheduleRemindersUseCase
import javax.inject.Inject

/** Enables or disables reminders and immediately updates pending alarms. */
class SetNotificationsEnabledUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val rescheduleReminders: RescheduleRemindersUseCase,
) {
    suspend operator fun invoke(enabled: Boolean): TempoResult<Unit> {
        val update = tempoCatching { preferencesRepository.setNotificationsEnabled(enabled) }
        if (update is TempoResult.Failure) return update

        // Apply the new setting to already scheduled reminders instead of
        // waiting for the next reboot or daily maintenance run.
        return rescheduleReminders()
    }
}
