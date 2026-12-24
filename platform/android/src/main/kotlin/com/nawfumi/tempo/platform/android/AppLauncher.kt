package com.nawfumi.tempo.platform.android

import android.content.Context
import android.content.Intent

/** Builds the intent that brings the application's launcher activity forward. */
object AppLauncher {
    fun intent(context: Context): Intent =
        (context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: Intent(Intent.ACTION_MAIN).setPackage(context.packageName))
            .apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
}
