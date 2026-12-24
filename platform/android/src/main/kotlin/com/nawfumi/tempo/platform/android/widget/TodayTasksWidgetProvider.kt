package com.nawfumi.tempo.platform.android.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.nawfumi.tempo.core.common.time.TimeProvider
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.core.model.task.Task
import com.nawfumi.tempo.platform.android.AppLauncher
import com.nawfumi.tempo.platform.android.R
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Home-screen widget with today's task summary and a quick completion action.
 *
 * Updates are driven by the repository through [TaskWidgetUpdaterImpl], by the
 * platform's periodic `updatePeriodMillis` fallback, and by a daily maintenance
 * worker. Rendering is limited to a fixed number of rows to respect RemoteViews
 * background limits.
 */
@AndroidEntryPoint
class TodayTasksWidgetProvider : AppWidgetProvider() {

    @Inject
    lateinit var taskRepository: TaskRepository

    @Inject
    lateinit var timeProvider: TimeProvider

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pendingResult = goAsync()
        scope.launch {
            try {
                val tasks = taskRepository.observeTasks(timeProvider.today()).first()
                appWidgetIds.forEach { widgetId ->
                    appWidgetManager.updateAppWidget(widgetId, render(context, tasks))
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun render(context: Context, tasks: List<Task>): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.tempo_today_widget)
        val completed = tasks.count { it.isCompleted }
        val total = tasks.size

        views.setTextViewText(
            R.id.widget_summary,
            context.resources.getQuantityString(R.plurals.widget_summary, total, completed, total),
        )
        views.removeAllViews(R.id.widget_task_container)

        val visibleTasks = tasks.take(MAX_ROWS)
        visibleTasks.forEach { task ->
            views.addView(R.id.widget_task_container, taskRow(context, task))
        }

        views.setViewVisibility(
            R.id.widget_task_container,
            if (visibleTasks.isEmpty()) View.GONE else View.VISIBLE,
        )
        views.setViewVisibility(
            R.id.widget_empty,
            if (visibleTasks.isEmpty()) View.VISIBLE else View.GONE,
        )

        val openIntent = PendingIntent.getActivity(
            context,
            OPEN_REQUEST_CODE,
            AppLauncher.intent(context),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.widget_root, openIntent)
        views.setOnClickPendingIntent(R.id.widget_open, openIntent)
        return views
    }

    private fun taskRow(context: Context, task: Task): RemoteViews {
        val row = RemoteViews(context.packageName, R.layout.tempo_widget_task_row)
        row.setTextViewText(R.id.widget_task_title, task.title)
        row.setTextColor(
            R.id.widget_task_title,
            ContextCompat.getColor(
                context,
                if (task.isCompleted) {
                    R.color.widget_text_secondary
                } else {
                    R.color.widget_text_primary
                },
            ),
        )
        row.setImageViewResource(
            R.id.widget_task_check,
            if (task.isCompleted) {
                android.R.drawable.checkbox_on_background
            } else {
                android.R.drawable.checkbox_off_background
            },
        )
        row.setContentDescription(
            R.id.widget_task_check,
            context.getString(
                if (task.isCompleted) R.string.widget_reopen_task else R.string.widget_complete_task,
                task.title,
            ),
        )

        val toggleIntent = PendingIntent.getBroadcast(
            context,
            task.id.hashCode(),
            android.content.Intent(context, WidgetActionReceiver::class.java).apply {
                action = WidgetActionReceiver.ACTION_TOGGLE_TASK
                // Unique data URI avoids request-code collisions between ids.
                data = Uri.parse("tempo://widget/task/${task.id}")
                putExtra(WidgetActionReceiver.EXTRA_TASK_ID, task.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        row.setOnClickPendingIntent(R.id.widget_task_row, toggleIntent)
        return row
    }

    private companion object {
        const val MAX_ROWS = 5
        const val OPEN_REQUEST_CODE = 1
    }
}
