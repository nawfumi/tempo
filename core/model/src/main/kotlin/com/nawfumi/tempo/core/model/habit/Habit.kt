package com.nawfumi.tempo.core.model.habit

import kotlinx.datetime.Instant

/** A habit tracked as a monthly grid. */
data class Habit(
    val id: String,
    val name: String,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant? = null,
) {
    val isDeleted: Boolean get() = deletedAt != null
}
