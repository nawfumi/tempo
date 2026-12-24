package com.nawfumi.tempo.core.model.reminder

import kotlinx.datetime.Instant

/** What a [Reminder] points at. */
enum class ReminderKind {
    TASK,
    HABIT,
}

/**
 * A platform-independent request to notify the user at [triggerAt].
 *
 * Presentation details (channels, icons, exact alarm APIs) stay in the
 * platform layer. `targetId` is stable so scheduling the same reminder again
 * replaces the previous pending notification instead of stacking duplicates.
 */
data class Reminder(
    val kind: ReminderKind,
    val targetId: String,
    val title: String,
    val message: String,
    val triggerAt: Instant,
)
