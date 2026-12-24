package com.nawfumi.tempo.core.domain.widget

/**
 * Requests a refresh of the platform home-screen widget.
 *
 * The data and domain layers call this after task mutations; the Android
 * implementation owns `AppWidgetManager` details.
 */
fun interface TaskWidgetUpdater {
    fun requestUpdate()
}
