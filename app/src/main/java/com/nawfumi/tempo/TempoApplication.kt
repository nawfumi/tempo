package com.nawfumi.tempo

import android.app.Application
import com.nawfumi.tempo.platform.android.maintenance.MaintenanceScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/** Application entry point. Hilt owns the dependency graph for the app. */
@HiltAndroidApp
class TempoApplication : Application() {

    @Inject
    lateinit var maintenanceScheduler: MaintenanceScheduler

    override fun onCreate() {
        super.onCreate()
        // Recurring-task materialization, reminder rebuilds and widget refreshes
        // are optional background work: never block startup on them.
        maintenanceScheduler.schedule()
        maintenanceScheduler.runNow()
    }
}
