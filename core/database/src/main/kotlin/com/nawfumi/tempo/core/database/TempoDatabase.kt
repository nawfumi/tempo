package com.nawfumi.tempo.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nawfumi.tempo.core.database.converter.Converters
import com.nawfumi.tempo.core.database.dao.HabitDao
import com.nawfumi.tempo.core.database.dao.HabitLogDao
import com.nawfumi.tempo.core.database.dao.RecurringTaskDao
import com.nawfumi.tempo.core.database.dao.TaskDao
import com.nawfumi.tempo.core.database.entity.HabitEntity
import com.nawfumi.tempo.core.database.entity.HabitLogEntity
import com.nawfumi.tempo.core.database.entity.RecurringTaskEntity
import com.nawfumi.tempo.core.database.entity.TaskEntity

/**
 * Application database.
 *
 * Schema changes must bump [version] and add an explicit migration to
 * [com.nawfumi.tempo.core.database.migration.DatabaseMigrations.ALL].
 */
@Database(
    entities = [
        TaskEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        RecurringTaskEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class TempoDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    abstract fun habitDao(): HabitDao

    abstract fun habitLogDao(): HabitLogDao

    abstract fun recurringTaskDao(): RecurringTaskDao

    companion object {
        const val NAME = "tempo.db"
    }
}
