package com.nawfumi.tempo.core.database.di

import android.content.Context
import androidx.room.Room
import com.nawfumi.tempo.core.database.TempoDatabase
import com.nawfumi.tempo.core.database.dao.HabitDao
import com.nawfumi.tempo.core.database.dao.HabitLogDao
import com.nawfumi.tempo.core.database.dao.RecurringTaskDao
import com.nawfumi.tempo.core.database.dao.TaskDao
import com.nawfumi.tempo.core.database.migration.DatabaseMigrations
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Builds the Room database and exposes its DAOs to the graph. */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideTempoDatabase(@ApplicationContext context: Context): TempoDatabase =
        Room.databaseBuilder(context, TempoDatabase::class.java, TempoDatabase.NAME)
            .addMigrations(*DatabaseMigrations.ALL)
            .build()

    @Provides
    fun provideTaskDao(database: TempoDatabase): TaskDao = database.taskDao()

    @Provides
    fun provideHabitDao(database: TempoDatabase): HabitDao = database.habitDao()

    @Provides
    fun provideHabitLogDao(database: TempoDatabase): HabitLogDao = database.habitLogDao()

    @Provides
    fun provideRecurringTaskDao(database: TempoDatabase): RecurringTaskDao =
        database.recurringTaskDao()
}
