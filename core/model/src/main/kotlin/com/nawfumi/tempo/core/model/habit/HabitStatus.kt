package com.nawfumi.tempo.core.model.habit

/** Daily state of a habit. */
enum class HabitStatus {
    /** No explicit entry for the day. */
    NONE,

    /** The habit was performed. */
    COMPLETED,

    /** The habit was not performed. */
    MISSED,
}
