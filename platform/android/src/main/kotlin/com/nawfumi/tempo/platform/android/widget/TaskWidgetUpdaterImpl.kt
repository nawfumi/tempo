package com.nawfumi.tempo.platform.android.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.nawfumi.tempo.core.domain.widget.TaskWidgetUpdater
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Refreshes every placed Today widget after task data changes. */
@Singleton
class TaskWidgetUpdaterImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : TaskWidgetUpdater {

    override fun requestUpdate() {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            ComponentName(context, TodayTasksWidgetProvider::class.java),
        )
        if (ids.isEmpty()) return

        context.sendBroadcast(
            Intent(context, TodayTasksWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            },
        )
    }
}
