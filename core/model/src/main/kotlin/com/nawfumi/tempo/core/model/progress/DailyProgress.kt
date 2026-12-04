package com.nawfumi.tempo.core.model.progress

import kotlinx.datetime.LocalDate

/** Completion summary for a single day. */
data class DailyProgress(
    val date: LocalDate,
    val totalTasks: Int,
    val completedTasks: Int,
) {
    val completionRate: Float
        get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks
}
