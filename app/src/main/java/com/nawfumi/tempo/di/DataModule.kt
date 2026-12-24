package com.nawfumi.tempo.di

import com.nawfumi.tempo.core.datastore.PreferencesRepositoryImpl
import com.nawfumi.tempo.core.domain.repository.HabitLogRepository
import com.nawfumi.tempo.core.domain.repository.HabitRepository
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.domain.repository.RecurringTaskRepository
import com.nawfumi.tempo.core.domain.repository.TaskRepository
import com.nawfumi.tempo.data.repository.HabitLogRepositoryImpl
import com.nawfumi.tempo.data.repository.HabitRepositoryImpl
import com.nawfumi.tempo.data.repository.RecurringTaskRepositoryImpl
import com.nawfumi.tempo.data.repository.TaskRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Binds domain repository contracts to their data-layer implementations. */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindHabitRepository(impl: HabitRepositoryImpl): HabitRepository

    @Binds
    @Singleton
    abstract fun bindHabitLogRepository(impl: HabitLogRepositoryImpl): HabitLogRepository

    @Binds
    @Singleton
    abstract fun bindRecurringTaskRepository(
        impl: RecurringTaskRepositoryImpl,
    ): RecurringTaskRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(
        impl: PreferencesRepositoryImpl,
    ): PreferencesRepository
}
