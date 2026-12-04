package com.nawfumi.tempo.core.database.migration

import androidx.room.migration.Migration

/**
 * Ordered list of schema migrations.
 *
 * For every schema change:
 * 1. Increment `TempoDatabase.version`.
 * 2. Add an explicit `Migration(old, new)` here.
 * 3. Add a migration test and verify existing rows survive.
 *
 * The database is at version 1, so there are no migrations yet. Never use
 * destructive migration in production.
 */
object DatabaseMigrations {
    val ALL: Array<Migration> = emptyArray()
}
