package com.nawfumi.tempo.platform.android.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.domain.usecase.task.CompleteTaskUseCase
import com.nawfumi.tempo.core.domain.usecase.task.GetTaskUseCase
import com.nawfumi.tempo.core.domain.widget.TaskWidgetUpdater
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Handles the widget's quick completion action. */
@AndroidEntryPoint
class WidgetActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var getTask: GetTaskUseCase

    @Inject
    lateinit var completeTask: CompleteTaskUseCase

    @Inject
    lateinit var widgetUpdater: TaskWidgetUpdater

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_TOGGLE_TASK) return
        val taskId = intent.getStringExtra(EXTRA_TASK_ID) ?: return

        val pendingResult = goAsync()
        scope.launch {
            try {
                val task = getTask(taskId)
                if (task != null && !task.isDeleted) {
                    when (completeTask(taskId, completed = !task.isCompleted)) {
                        is TempoResult.Success -> widgetUpdater.requestUpdate()
                        is TempoResult.Failure -> Unit
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_TASK = "com.nawfumi.tempo.action.TOGGLE_WIDGET_TASK"
        const val EXTRA_TASK_ID = "widget_task_id"
    }
}
