package com.nawfumi.tempo

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Application entry point. Hilt owns the dependency graph for the app. */
@HiltAndroidApp
class TempoApplication : Application()
