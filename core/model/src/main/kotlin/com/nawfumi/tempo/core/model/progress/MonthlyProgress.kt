package com.nawfumi.tempo.core.model.progress

/** Completion summary for every day of a month. */
data class MonthlyProgress(
    val year: Int,
    val month: Int,
    val days: List<DailyProgress>,
) {
    val totalTasks: Int get() = days.sumOf { it.totalTasks }

    val completedTasks: Int get() = days.sumOf { it.completedTasks }

    val completionRate: Float
        get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks
}
