package com.nawfumi.tempo.core.domain.validation

import com.nawfumi.tempo.core.common.result.TempoError

/** Validation rules shared by every task use case. */
object TaskValidator {
    const val TITLE_FIELD = "title"
    const val HOUR_SLOT_FIELD = "hourSlot"
    const val REMINDER_FIELD = "reminderOffsetMinutes"

    /**
     * Returns the first validation error, or `null` when the input is valid.
     *
     * @param hourRange inclusive schedule range from user preferences.
     * @param reminderOffsetMinutes minutes before the hour slot, if enabled.
     */
    fun validate(
        title: String,
        hourSlot: Int?,
        hourRange: IntRange,
        reminderOffsetMinutes: Int? = null,
    ): TempoError.Validation? {
        if (title.isBlank()) {
            return TempoError.Validation("Task title cannot be blank", TITLE_FIELD)
        }
        if (hourSlot != null && hourSlot !in hourRange) {
            return TempoError.Validation(
                "Hour slot must be between ${hourRange.first} and ${hourRange.last}",
                HOUR_SLOT_FIELD,
            )
        }
        if (reminderOffsetMinutes != null) {
            validateReminder(hourSlot, reminderOffsetMinutes)?.let { return it }
        }
        return null
    }

    /** Validates an optional reminder against its hour slot. */
    fun validateReminder(
        hourSlot: Int?,
        reminderOffsetMinutes: Int?,
    ): TempoError.Validation? {
        if (reminderOffsetMinutes == null) return null
        if (hourSlot == null) {
            return TempoError.Validation(
                "A reminder requires an hour slot",
                REMINDER_FIELD,
            )
        }
        if (reminderOffsetMinutes !in 0..MAX_REMINDER_OFFSET_MINUTES) {
            return TempoError.Validation(
                "Reminder offset must be between 0 and $MAX_REMINDER_OFFSET_MINUTES minutes",
                REMINDER_FIELD,
            )
        }
        return null
    }

    /** The largest reminder lead time offered by the editor. */
    const val MAX_REMINDER_OFFSET_MINUTES = 24 * 60
}
