# Database plan

> **Status: not implemented.** Persistence is Phase 2. This document defines the
> intended schema and rules so Phase 2 can implement it without redesigning the
> domain model.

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
| `hour_slot` | INTEGER NULL | 6..23; null means "any time" |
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

## Queries needed by features

| Feature | Query |
| --- | --- |
| Home | tasks for a date, ordered by priority; incomplete tasks before a date |
| Home | completed/total counts for a date |
| Schedule | tasks for a date with a non-null hour, grouped by hour |
| Tracker | active habits; habit logs for a month range |
| Progress | daily completion counts for a month; per-hour completion counts |
| Sync | records changed since the last sync, including tombstones |

## Room configuration (Phase 2)

- Room 2.8.4 with KSP (`androidx.room:room-runtime`, `room-ktx`,
  `room-compiler` via `ksp`).
- One `TempoDatabase` in `:core:database`.
- Type converters for `LocalDate`, `Instant`, enums and UUID strings.
- `exportSchema = true`; schemas committed under
  `core/database/schemas/`.
- Transactions for multi-row operations (for example habit-log upserts and
  rollover).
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

- In-memory Room tests for CRUD and constraints.
- Date-range query tests (including leap years and month boundaries).
- Duplicate habit-log prevention test.
- Tombstone behaviour tests (deleted records stay deleted after merge).
- Migration tests from every previous schema version.

## Deferred models

Not implemented until needed: `RecurringTask`, `Reminder`, `TaskRecurrence`,
`UserPreferences`, `SyncMetadata`, `BackupMetadata`. The schema is designed to
accommodate them without breaking existing tables.
