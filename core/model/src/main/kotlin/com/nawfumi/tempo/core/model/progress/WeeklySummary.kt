package com.nawfumi.tempo.core.model.progress

import kotlinx.datetime.LocalDate

/** Completion summary for a seven-day window. */
data class WeeklySummary(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val days: List<DailyProgress>,
) {
    val totalTasks: Int get() = days.sumOf { it.totalTasks }

    val completedTasks: Int get() = days.sumOf { it.completedTasks }

    val completionRate: Float
        get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks
}
