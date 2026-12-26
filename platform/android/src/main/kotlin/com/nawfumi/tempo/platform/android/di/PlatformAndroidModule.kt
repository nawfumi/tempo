package com.nawfumi.tempo.platform.android.di

import com.nawfumi.tempo.core.domain.app.AppInfoProvider
import com.nawfumi.tempo.core.domain.prayer.LocationProvider
import com.nawfumi.tempo.core.domain.reminder.ReminderScheduler
import com.nawfumi.tempo.core.domain.widget.TaskWidgetUpdater
import com.nawfumi.tempo.platform.android.app.AndroidAppInfoProvider
import com.nawfumi.tempo.platform.android.location.AndroidLocationProvider
import com.nawfumi.tempo.platform.android.reminder.ReminderSchedulerImpl
import com.nawfumi.tempo.platform.android.widget.TaskWidgetUpdaterImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Binds Android implementations of platform contracts. */
@Module
@InstallIn(SingletonComponent::class)
abstract class PlatformAndroidModule {

    @Binds
    @Singleton
    abstract fun bindReminderScheduler(impl: ReminderSchedulerImpl): ReminderScheduler

    @Binds
    @Singleton
    abstract fun bindTaskWidgetUpdater(impl: TaskWidgetUpdaterImpl): TaskWidgetUpdater

    @Binds
    @Singleton
    abstract fun bindLocationProvider(impl: AndroidLocationProvider): LocationProvider

    @Binds
    @Singleton
    abstract fun bindAppInfoProvider(impl: AndroidAppInfoProvider): AppInfoProvider
}
