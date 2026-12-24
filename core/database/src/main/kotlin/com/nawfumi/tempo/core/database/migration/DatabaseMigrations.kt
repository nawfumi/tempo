package com.nawfumi.tempo.core.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Ordered list of schema migrations.
 *
 * For every schema change:
 * 1. Increment `TempoDatabase.version`.
 * 2. Add an explicit `Migration(old, new)` here.
 * 3. Add a migration test and verify existing rows survive.
 *
 * Never use destructive migration in production.
 */
object DatabaseMigrations {

    /**
     * Adds reminders, recurrence bookkeeping and recurring-task definitions.
     *
     * Existing tasks and habits keep their data; every new column is nullable
     * or has a safe default.
     */
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE tasks ADD COLUMN reminder_offset_minutes INTEGER")
            db.execSQL("ALTER TABLE tasks ADD COLUMN recurrence_id TEXT")
            db.execSQL("ALTER TABLE tasks ADD COLUMN recurrence_date TEXT")
            db.execSQL("ALTER TABLE tasks ADD COLUMN original_date TEXT")
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS " +
                    "index_tasks_recurrence_id_recurrence_date " +
                    "ON tasks (recurrence_id, recurrence_date)",
            )

            db.execSQL("ALTER TABLE habits ADD COLUMN reminder_hour INTEGER")
            db.execSQL(
                "ALTER TABLE habits ADD COLUMN reminder_minute INTEGER NOT NULL DEFAULT 0",
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS recurring_tasks (
                    id TEXT NOT NULL,
                    title TEXT NOT NULL,
                    priority TEXT NOT NULL,
                    hour_slot INTEGER,
                    start_date TEXT NOT NULL,
                    recurrence_kind TEXT NOT NULL,
                    weekdays TEXT NOT NULL,
                    reminder_offset_minutes INTEGER,
                    created_at INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL,
                    deleted_at INTEGER,
                    sync_status TEXT NOT NULL,
                    PRIMARY KEY(id)
                )
                """.trimIndent(),
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS index_recurring_tasks_updated_at " +
                    "ON recurring_tasks (updated_at)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS index_recurring_tasks_deleted_at " +
                    "ON recurring_tasks (deleted_at)",
            )
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
}
