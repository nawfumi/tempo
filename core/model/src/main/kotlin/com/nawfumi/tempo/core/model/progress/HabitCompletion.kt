package com.nawfumi.tempo.core.model.progress

/**
 * Habit completion for a month, measured over recorded entries only.
 *
 * A habit day is either completed, missed or blank. Blank days were never
 * recorded, so they are excluded instead of counting as failures. This keeps
 * the percentage meaningful for months that are still in progress.
 */
data class HabitCompletion(
    val completedEntries: Int = 0,
    val missedEntries: Int = 0,
) {
    /** Days that were explicitly marked completed or missed. */
    val recordedEntries: Int get() = completedEntries + missedEntries

    val completionRate: Float
        get() = if (recordedEntries == 0) 0f else completedEntries.toFloat() / recordedEntries

    val hasData: Boolean get() = recordedEntries > 0
}
