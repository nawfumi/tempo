package com.nawfumi.tempo.core.domain.validation

import com.nawfumi.tempo.core.common.result.TempoError

/** Validation rules shared by every task use case. */
object TaskValidator {
    const val TITLE_FIELD = "title"
    const val HOUR_SLOT_FIELD = "hourSlot"

    /**
     * Returns the first validation error, or `null` when the input is valid.
     *
     * @param hourRange inclusive schedule range from user preferences.
     */
    fun validate(
        title: String,
        hourSlot: Int?,
        hourRange: IntRange,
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
        return null
    }
}
