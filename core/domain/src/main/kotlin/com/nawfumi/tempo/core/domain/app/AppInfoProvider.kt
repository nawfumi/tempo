package com.nawfumi.tempo.core.domain.app

import com.nawfumi.tempo.core.model.app.AppInfo

/**
 * Supplies the installed application's version metadata without exposing
 * Android package APIs to the domain or presentation layers.
 */
interface AppInfoProvider {
    fun appInfo(): AppInfo
}
