# Database

> **Status: implemented through Phase 7.** Schema version 2 is defined in
> `:core:database`; the exported schema lives in `core/database/schemas/`. This
> document describes the current schema and the rules that keep it safe to
> evolve.

## Principles

- Stable UUID string identifiers for every record.
- Timestamps stored as UTC epoch milliseconds; task/habit dates stored as
  ISO-8601 local calendar dates (`YYYY-MM-DD`).
- Soft deletion via `deleted_at` tombstones; no hard delete of synchronized
  records.
- Every schema change has an explicit migration and a migration test.
- Room entities/DAOs stay in `:core:database`; domain models stay in
  `:core:model`. Mappers convert between them.
- Avoid storing derived values (counts, percentages, streaks) in the database;
  compute them from records.

## Planned tables

### `tasks`

| Column | Type | Notes |
| --- | --- | --- |
| `id` | TEXT PK | UUID |
| `title` | TEXT NOT NULL | non-blank (validated in domain) |
| `priority` | TEXT NOT NULL | `LOW`, `MEDIUM`, `HIGH` |
| `scheduled_date` | TEXT NOT NULL | local calendar date |
| `hour_slot` | INTEGER NULL | within the configured schedule range (default 6..23); null means "any time" |
| `reminder_offset_minutes` | INTEGER NULL | minutes before `hour_slot`; null means no reminder |
| `recurrence_id` | TEXT NULL | definition that generated this occurrence |
| `recurrence_date` | TEXT NULL | occurrence date inside a recurrence series |
| `original_date` | TEXT NULL | first date the task was scheduled on after a rollover |
| `is_completed` | INTEGER NOT NULL | 0/1 |
| `completed_at` | INTEGER NULL | UTC epoch millis |
| `created_at` | INTEGER NOT NULL | UTC epoch millis |
| `updated_at` | INTEGER NOT NULL | UTC epoch millis |
| `deleted_at` | INTEGER NULL | tombstone |
| `sync_status` | TEXT NOT NULL | `PENDING`, `SYNCED`, `CONFLICT` |

Indexes:

- `(scheduled_date, deleted_at)` for daily and unfinished-task queries.
- `(is_completed, scheduled_date)` for completion analytics.
- `(updated_at)` for synchronization scans.
- Unique `(recurrence_id, recurrence_date)` so each series date materializes at
  most once. Ordinary tasks keep both columns null, and SQLite allows multiple
  null rows in a unique index.

### `habits`

| Column | Type | Notes |
| --- | --- | --- |
| `id` | TEXT PK | UUID |
| `name` | TEXT NOT NULL | non-blank |
| `created_at` | INTEGER NOT NULL | UTC epoch millis |
| `updated_at` | INTEGER NOT NULL | UTC epoch millis |
| `deleted_at` | INTEGER NULL | tombstone; historical logs survive |
| `reminder_hour` | INTEGER NULL | local reminder hour (0..23); null means reminders are off |
| `reminder_minute` | INTEGER NOT NULL | local reminder minute (0..59), default 0 |

### `habit_logs`

| Column | Type | Notes |
| --- | --- | --- |
| `id` | TEXT PK | UUID |
| `habit_id` | TEXT NOT NULL | reference by ID, no cascade delete |
| `date` | TEXT NOT NULL | local calendar date |
| `status` | TEXT NOT NULL | `NONE`, `COMPLETED`, `MISSED` |
| `updated_at` | INTEGER NOT NULL | UTC epoch millis |

Constraints and indexes:

- Unique `(habit_id, date)` to prevent duplicate daily logs.
- Index `(date)` for monthly queries.
- Deleting a habit writes a tombstone and must not delete its logs.
- Upserts are an atomic read-modify-write transaction on `(habit_id, date)`, so
  concurrent updates cannot violate the unique index.

### `recurring_tasks`

| Column | Type | Notes |
| --- | --- | --- |
| `id` | TEXT PK | UUID |
| `title` | TEXT NOT NULL | copied into each generated occurrence |
| `priority` | TEXT NOT NULL | `LOW`, `MEDIUM`, `HIGH` |
| `hour_slot` | INTEGER NULL | copied into occurrences |
| `start_date` | TEXT NOT NULL | first day the series may occur |
| `recurrence_kind` | TEXT NOT NULL | `DAILY`, `WEEKLY` |
| `weekdays` | TEXT NOT NULL | comma-separated ISO day names; empty means the start date's weekday |
| `reminder_offset_minutes` | INTEGER NULL | copied into occurrences |
| `created_at` | INTEGER NOT NULL | UTC epoch millis |
| `updated_at` | INTEGER NOT NULL | UTC epoch millis |
| `deleted_at` | INTEGER NULL | tombstone; past occurrences survive |
| `sync_status` | TEXT NOT NULL | `PENDING`, `SYNCED`, `CONFLICT` |

Indexes:

- `(updated_at)` for synchronization scans.
- `(deleted_at)` for active-definition queries.

Concrete occurrences live in `tasks` and reference this row through
`recurrence_id`. Only a bounded horizon is materialized, so the definition table
never generates an unlimited future history.

## Queries needed by features

| Feature | Query |
| --- | --- |
| Home | tasks for a date, ordered by priority; incomplete tasks before a date |
| Home | completed/total counts for a date |
| Schedule | tasks for a date with a non-null hour, grouped by hour |
| Tracker | active habits; habit logs for a month range |
| Progress | daily completion counts for a month; per-hour completion counts |
| Reminders | tasks with a reminder offset and incomplete status; habits with a reminder hour |
| Recurrence | active definitions; occurrences generated after a date |
| Widget | tasks for today, ordered by priority |
| Sync | records changed since the last sync, including tombstones |

## Room configuration

- Room 2.8.5 with KSP (`androidx.room:room-runtime`, `room-ktx`,
  `room-compiler` via `ksp`).
- One `TempoDatabase` in `:core:database`, version 2.
- Type converters for `LocalDate` (ISO-8601 string), `Instant` (UTC epoch
  millis), `TaskPriority`, `HabitStatus`, `SyncStatus` and `RecurrenceKind`.
- `exportSchema = true`; the generated schema is committed under
  `core/database/schemas/`.
- Migrations are registered through `DatabaseMigrations.ALL` and applied by
  `Room.databaseBuilder(...).addMigrations(...)` in `DatabaseModule`
  (`:core:database`).
- No `fallbackToDestructiveMigration` in production.

## Migrations

Version 2 (`MIGRATION_1_2`) adds the reminder and recurrence columns to `tasks`
and `habits`, creates the `recurring_tasks` table and adds the unique
recurrence-occurrence index. New columns are nullable or have safe defaults, so
existing rows are preserved.

For every schema change:

1. Increment the database version.
2. Add a `Migration` with explicit SQL.
3. Add a migration test using `MigrationTestHelper`.
4. Verify existing rows survive.
5. Never use destructive migration in production without an explicit, backed-up
   user action.

## Testing

Automated tests are out of scope by project decision. Persistence is verified
by the build (Room compiles the schema and DAOs) and by user runtime checks on
the emulator. No test suites are added in any phase.

## Deferred models

Not implemented until needed: `SyncMetadata` and `BackupMetadata`. The schema is
designed to accommodate them without breaking existing tables. User preferences
are stored in DataStore (`:core:datastore`), not in Room.
