package com.nawfumi.tempo.core.domain.validation

import com.nawfumi.tempo.core.common.result.TempoError
import com.nawfumi.tempo.core.model.preferences.UserPreferences

/** Validation rules for user settings. */
object PreferencesValidator {
    const val SCHEDULE_RANGE_FIELD = "scheduleRange"

    fun validateScheduleRange(startHour: Int, endHour: Int): TempoError.Validation? {
        if (startHour !in UserPreferences.MIN_HOUR..UserPreferences.MAX_HOUR) {
            return TempoError.Validation(
                "Start hour must be between ${UserPreferences.MIN_HOUR} and ${UserPreferences.MAX_HOUR}",
                SCHEDULE_RANGE_FIELD,
            )
        }
        if (endHour !in UserPreferences.MIN_HOUR..UserPreferences.MAX_HOUR) {
            return TempoError.Validation(
                "End hour must be between ${UserPreferences.MIN_HOUR} and ${UserPreferences.MAX_HOUR}",
                SCHEDULE_RANGE_FIELD,
            )
        }
        if (startHour > endHour) {
            return TempoError.Validation(
                "Start hour cannot be after end hour",
                SCHEDULE_RANGE_FIELD,
            )
        }
        return null
    }
}
