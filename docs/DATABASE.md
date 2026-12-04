# Database

> **Status: implemented in Phase 2.** Schema version 1 is defined in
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

### `habits`

| Column | Type | Notes |
| --- | --- | --- |
| `id` | TEXT PK | UUID |
| `name` | TEXT NOT NULL | non-blank |
| `created_at` | INTEGER NOT NULL | UTC epoch millis |
| `updated_at` | INTEGER NOT NULL | UTC epoch millis |
| `deleted_at` | INTEGER NULL | tombstone; historical logs survive |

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

## Queries needed by features

| Feature | Query |
| --- | --- |
| Home | tasks for a date, ordered by priority; incomplete tasks before a date |
| Home | completed/total counts for a date |
| Schedule | tasks for a date with a non-null hour, grouped by hour |
| Tracker | active habits; habit logs for a month range |
| Progress | daily completion counts for a month; per-hour completion counts |
| Sync | records changed since the last sync, including tombstones |

## Room configuration

- Room 2.8.5 with KSP (`androidx.room:room-runtime`, `room-ktx`,
  `room-compiler` via `ksp`).
- One `TempoDatabase` in `:core:database`, version 1.
- Type converters for `LocalDate` (ISO-8601 string), `Instant` (UTC epoch
  millis), `TaskPriority`, `HabitStatus` and `SyncStatus`.
- `exportSchema = true`; the generated schema is committed under
  `core/database/schemas/`.
- Migrations are registered through `DatabaseMigrations.ALL` and applied by
  `Room.databaseBuilder(...).addMigrations(...)` in `DatabaseModule`
  (`:core:database`).
- No `fallbackToDestructiveMigration` in production.

## Migrations

For every schema change:

1. Increment the database version.
2. Add a `Migration` with explicit SQL.
3. Add a migration test using `MigrationTestHelper`.
4. Verify existing rows survive.
5. Never use destructive migration in production without an explicit, backed-up
   user action.

## Testing

Persistence is currently verified by the build (Room compiles the schema and
DAOs) and by user runtime checks on the emulator. Automated database tests are
intentionally deferred for now; when added, they should cover:

- In-memory Room tests for CRUD and constraints.
- Date-range query tests (including leap years and month boundaries).
- Duplicate habit-log prevention test.
- Tombstone behaviour tests (deleted records stay deleted after merge).
- Migration tests from every previous schema version.

## Deferred models

Not implemented until needed: `RecurringTask`, `Reminder`, `TaskRecurrence`,
`SyncMetadata`, `BackupMetadata`. The schema is designed to accommodate them
without breaking existing tables. User preferences are stored in DataStore
(`:core:datastore`), not in Room.
