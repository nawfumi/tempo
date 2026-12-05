package com.nawfumi.tempo.core.navigation

/**
 * Contract for the task create/edit destination.
 *
 * The task identifier is optional: an empty value means "create a new task",
 * a non-empty value means "edit the task with that identifier". Keeping the
 * contract here lets the Home feature open the editor without depending on the
 * task feature module.
 */
object TaskEditorDestination {
    /** Navigation argument holding the identifier of the task being edited. */
    const val TASK_ID_ARG = "taskId"

    /** Route pattern registered with the navigation graph. */
    const val ROUTE = "task_editor?$TASK_ID_ARG={$TASK_ID_ARG}"

    /** Builds a concrete route for creating or editing a task. */
    fun createRoute(taskId: String? = null): String =
        "task_editor?$TASK_ID_ARG=${taskId.orEmpty()}"
}
