package com.nawfumi.tempo.core.model.habit

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * One habit's state on one day.
 *
 * `(habitId, date)` is unique. Logs are never deleted when a habit is deleted
 * so historical data survives.
 */
data class HabitLog(
    val id: String,
    val habitId: String,
    val date: LocalDate,
    val status: HabitStatus,
    val updatedAt: Instant,
)
