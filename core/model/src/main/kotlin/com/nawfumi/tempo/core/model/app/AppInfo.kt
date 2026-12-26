package com.nawfumi.tempo.core.model.app

/** Installed application version shown in Settings > About. */
data class AppInfo(
    val versionName: String,
    val versionCode: Long,
)
