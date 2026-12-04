package com.nawfumi.tempo.core.domain.validation

import com.nawfumi.tempo.core.common.result.TempoError

/** Validation rules shared by habit use cases. */
object HabitValidator {
    const val NAME_FIELD = "name"

    fun validate(name: String): TempoError.Validation? =
        if (name.isBlank()) {
            TempoError.Validation("Habit name cannot be blank", NAME_FIELD)
        } else {
            null
        }
}
