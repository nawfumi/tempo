package com.nawfumi.tempo.core.domain.validation

import com.nawfumi.tempo.core.common.result.TempoError

/** Validation rules shared by habit use cases. */
object HabitValidator {
    const val NAME_FIELD = "name"
    const val REMINDER_FIELD = "reminder"

    fun validate(name: String): TempoError.Validation? =
        if (name.isBlank()) {
            TempoError.Validation("Habit name cannot be blank", NAME_FIELD)
        } else {
            null
        }

    /** Validates an optional daily reminder time. */
    fun validateReminder(hour: Int?, minute: Int): TempoError.Validation? {
        if (hour == null) return null
        if (hour !in 0..23 || minute !in 0..59) {
            return TempoError.Validation(
                "Reminder time must be a valid time of day",
                REMINDER_FIELD,
            )
        }
        return null
    }
}
