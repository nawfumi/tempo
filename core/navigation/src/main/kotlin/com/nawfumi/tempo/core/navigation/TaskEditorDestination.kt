package com.nawfumi.tempo.core.navigation

/**
 * Contract for the task create/edit destination.
 *
 * The task identifier is optional: an empty value means "create a new task",
 * a non-empty value means "edit the task with that identifier". A new task can
 * also carry an initial calendar date (ISO-8601, `yyyy-MM-dd`) and hour slot so
 * the schedule can open the editor directly on a tapped slot. Both are ignored
 * when an identifier is present. Keeping the contract here lets other features
 * open the editor without depending on the task module.
 */
object TaskEditorDestination {
    /** Navigation argument holding the identifier of the task being edited. */
    const val TASK_ID_ARG = "taskId"

    /** Navigation argument holding the initial date of a new task. */
    const val DATE_ARG = "date"

    /** Navigation argument holding the initial hour slot of a new task. */
    const val HOUR_ARG = "hour"

    /** Sentinel used when no hour was preselected. */
    const val NO_HOUR = -1

    /** Route pattern registered with the navigation graph. */
    const val ROUTE =
        "task_editor?$TASK_ID_ARG={$TASK_ID_ARG}" +
            "&$DATE_ARG={$DATE_ARG}" +
            "&$HOUR_ARG={$HOUR_ARG}"

    /** Builds a concrete route for creating or editing a task. */
    fun createRoute(
        taskId: String? = null,
        date: String? = null,
        hour: Int? = null,
    ): String =
        "task_editor?$TASK_ID_ARG=${taskId.orEmpty()}" +
            "&$DATE_ARG=${date.orEmpty()}" +
            "&$HOUR_ARG=${hour ?: NO_HOUR}"
}
