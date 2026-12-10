package com.nawfumi.tempo.core.model.progress

/**
 * Completion summary for the tasks that share one scheduled hour.
 *
 * [hour] is `null` for tasks without an hour slot ("Anytime").
 */
data class HourlyProgress(
    val hour: Int?,
    val totalTasks: Int,
    val completedTasks: Int,
) {
    val completionRate: Float
        get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks
}
