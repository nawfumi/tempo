# Implementation status

Last updated: Phase 2 completion.

## Milestones

| Milestone | Status | Evidence |
| --- | --- | --- |
| Repository audit | Completed | Fresh Compose scaffold inspected; baseline build reproduced and fixed (see below) |
| Module foundation | Completed | 18 modules configured; `:app:assembleDebug` succeeds |
| Material 3 design system | Completed | Theme, semantic colors, typography, shapes, spacing, 7 components, previews |
| Navigation shell | Completed | Five destinations, bottom bar, state-preserving tab switching |
| Dependency injection | Completed | Hilt 2.61 + KSP 2.3.15; `@HiltAndroidApp`, `@AndroidEntryPoint`, app bindings |
| Domain layer | Completed | Models, repository contracts, validators and use cases in `:core:model` / `:core:domain` |
| Local database | Completed | Room 2.8.5 schema v1, entities, DAOs, converters in `:core:database` |
| Local preferences | Completed | DataStore-backed `PreferencesRepositoryImpl` in `:core:datastore` |
| Home | Pending | Phase 3 (shell only) |
| Task management | Pending | Phase 3 (module only) |
| Habit tracker | Pending | Phase 4 (shell only) |
| Schedule | Pending | Phase 5 (shell only) |
| Analytics | Pending | Phase 6 (shell only) |
| Reminders | Pending | Phase 7 |
| Google Drive sync | Pending | Phase 8 |
| Backup / restore | Pending | Phase 8 |
| Personalization | Pending | Phase 9 |
| Release | Pending | Phase 10 |
| KMP/CMP preparation | Pending | Architecture boundaries established only |

## Phase 0 — audit summary

The repository started as an unmodified Android Studio Compose template:

- Single `:app` module with a "Hello Android" screen.
- Default purple theme, no navigation, no domain/data layers.
- No Room, DataStore, Hilt, WorkManager or sync code.
- No git repository initialized in the workspace.
- Baseline `:app:assembleDebug` failed because `androidx.core:core-ktx:1.19.0`
  and lifecycle 2.11.0 require `compileSdk 37`, while the template compiled
  against `android-36.1`.

Baseline was repaired by compiling against SDK 37 (installed locally), after
which the template built successfully. No user data or existing feature was
removed.

## Phase 1 — delivered

### Build foundation

- Version catalog with all dependency versions pinned
  (`gradle/libs.versions.toml`).
- `build-logic` included build with two convention plugins:
  - `tempo.android.library`
  - `tempo.android.library.compose`
- AGP 9.2.1 built-in Kotlin (no `kotlin-android` plugin).
- compileSdk/targetSdk 37, minSdk 24, Java 17.
- KSP and Hilt plugin aliases.

### Modules (18)

`:app`, `:core:common`, `:core:model`, `:core:domain`, `:core:database`,
`:core:datastore`, `:core:designsystem`, `:core:ui`, `:core:navigation`,
`:core:testing`, `:feature:home`, `:feature:task`, `:feature:tracker`,
`:feature:schedule`, `:feature:progress`, `:feature:settings`, `:data`,
`:platform:android`.

Modules without Phase 1 code (`model`, `domain`, `database`, `datastore`, `data`,
`platform:android`, `feature:task`) are intentionally empty scaffolds with
their build configuration and dependency boundaries in place.

### Design system

- Light and dark Material 3 color schemes.
- Semantic colors for priority, overdue, completion, habit states and the
  current schedule hour.
- Typography scale, shapes, 4dp spacing tokens.
- `TempoButton`, `TempoCard`, `TempoDialog`, `TempoLoadingIndicator`,
  `TempoEmptyState`, `TempoErrorState`, `TempoSectionHeader`.
- Light/dark component previews.
- Dynamic color off by default.

### Navigation and shell

- `TopLevelDestination` contract in `:core:navigation` with localized labels.
- Feature-owned `NavGraphBuilder` extensions.
- App shell with top app bar, Material 3 bottom navigation and `NavHost`.
- State-preserving tab switching (`saveState`/`restoreState`, single top).
- Placeholder empty states for all five destinations.

### Dependency injection

- `@HiltAndroidApp` application and `@AndroidEntryPoint` activity.
- `AppModule` provides `DispatcherProvider` and `TimeProvider`.
- Repository bindings deferred to Phase 2 by design.

### Tests

- `SystemTimeProviderTest` — UTC/local-date conversion and fixed clock.
- `TopLevelDestinationTest` — five destinations, unique routes, route lookup.
- Shared `MainDispatcherRule` in `:core:testing`.

## Phase 2 — delivered

### Domain model (`:core:model`)

- `Task`, `TaskPriority`, `Habit`, `HabitLog`, `HabitStatus`.
- `SyncStatus`, `SyncResult`.
- `DailyProgress`, `MonthlyProgress`, `WeeklySummary`.
- `ThemeMode`, `UserPreferences`.

### Domain contracts and use cases (`:core:domain`)

- Repository contracts: `TaskRepository`, `HabitRepository`,
  `HabitLogRepository`, `PreferencesRepository`, `SyncRepository`.
- Validators: `TaskValidator`, `HabitValidator`, `PreferencesValidator`.
- Task use cases: add, update, complete/reopen, delete (tombstone), move, get,
  observe daily, observe unfinished.
- Habit use cases: add, delete (tombstone), observe habits, update daily status
  (upsert that reuses the existing `(habitId, date)` log), observe monthly logs.
- Analytics use cases: daily progress, monthly progress (zero-filled days),
  weekly summary (exactly seven days).
- Preferences use cases: observe preferences, set theme, dynamic color,
  auto-sync, notifications and schedule range (validated).
- All use cases return `TempoResult`; unexpected exceptions become
  `TempoError.Storage` via `tempoCatching`.

### Shared utilities (`:core:common`)

- `TempoResult` / `TempoError` and `tempoCatching`.
- `IdProvider` / `UuidProvider`.

### Persistence (`:core:database`)

- `TempoDatabase` version 1 with exported schema at
  `core/database/schemas/`.
- Entities `TaskEntity`, `HabitEntity`, `HabitLogEntity` with the documented
  indices and unique `(habit_id, date)` constraint.
- DAOs `TaskDao`, `HabitDao`, `HabitLogDao` including tombstone updates and
  date-range queries.
- `HabitLogDao` upserts `(habit_id, date)` atomically in a transaction, so
  concurrent updates cannot violate the unique index.
- `Converters` for `LocalDate`, `Instant` and enums.
- `DatabaseMigrations.ALL` registry (empty at version 1).
- `DatabaseModule` provides the database and DAOs to Hilt.

### Preferences (`:core:datastore`)

- `PreferencesRepositoryImpl` backed by DataStore Preferences, with defaults and
  safe enum parsing.
- `DataStoreModule` provides the preferences `DataStore` to Hilt.

### Data layer (`:data`)

- `TaskRepositoryImpl`, `HabitRepositoryImpl`, `HabitLogRepositoryImpl`.
- Entity ↔ domain mappers; Room types never leave `:data`/`:core:database`.

### Dependency injection

- `AppModule` (`:app`) adds `IdProvider`.
- `DatabaseModule` (`:core:database`) builds `TempoDatabase` and exposes DAOs.
- `DataStoreModule` (`:core:datastore`) provides the preferences `DataStore`.
- `DataModule` (`:app`) binds repository contracts to implementations.
- `:app` no longer depends on Room or DataStore directly.
- `SyncRepository` remains unbound until Phase 8.

## Verification

| Check | Result |
| --- | --- |
| `.\gradlew.bat :app:assembleDebug` | Passed |
| `.\gradlew.bat :core:common:testDebugUnitTest` | Passed (3 tests) |
| `.\gradlew.bat :core:navigation:testDebugUnitTest` | Passed (4 tests) |
| Phase 2 module compile (`core:*`, `data`, `app` `assembleDebug`) | Passed (2m 23s, 408 tasks) |
| Room schema export | Produced at `core/database/schemas/.../1.json` |
| `.\gradlew.bat build` | Passed (5m 29s, 1493 tasks: lint, existing unit tests, debug + release assemble) |
| `.\gradlew.bat build` after Phase 2 review fixes | Passed (1m 54s, 1504 tasks: lint, debug + release assemble incl. relocated Hilt modules) |

The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

## Known limitations

- Runtime verification on a device/emulator is left to the user.
- Screenshot-based design verification is not automated yet.
- Feature screens are placeholders; only the shell and empty states exist.
- Feature UIs do not consume the new use cases yet (Phase 3 onward).
- `SyncRepository` has no implementation until Phase 8.
- Automated persistence/migration tests are deferred; the schema compiles and
  exports, and runtime checks are done by the user.
- Module boundary rules are enforced by review, not by an automated dependency
  check.

## Phase 1 acceptance criteria

| Criterion | Status |
| --- | --- |
| All modules compile | Met (`:app:assembleDebug` pulls in every module) |
| Dependency boundaries respected | Met by module graph and review |
| App launches successfully | Build verified; runtime check left to user |
| Navigation works | Implemented; unit-tested route contract |
| Design system is reusable | Met (theme + shared components) |
| Light and dark themes render correctly | Implemented; previews provided |
| A new feature can be added without modifying unrelated features | Met (feature module + nav extension pattern) |

## Phase 2 acceptance criteria

| Criterion | Status |
| --- | --- |
| Domain models defined and platform-independent | Met (`:core:model`) |
| Repository contracts are independent of Room | Met (contracts in `:core:domain`) |
| Use cases validate input and own IDs/timestamps | Met (validators + providers) |
| Room schema, entities, DAOs and converters implemented | Met (version 1, schema exported) |
| Tombstone deletes preserve history | Met (`deleted_at` updates) |
| Habit logs unique per `(habit_id, date)` | Met (unique index + upsert reuse) |
| DataStore preferences implemented | Met (`PreferencesRepositoryImpl`) |
| Repository bindings wired in the Hilt graph | Met (`DataModule` in `:app`) |
| All modules compile | Met (Phase 2 compile passed) |

## Next milestone

**Phase 3 — Task management and Home**

1. Build the Home dashboard backed by `ObserveDailyTasksUseCase` and
   `GetDailyProgressUseCase`.
2. Add task create/edit/complete/delete flows via the task use cases.
3. Wire ViewModels to use cases through Hilt.
4. Handle loading, empty, content and error states with the design system.
5. Verify against the emulator (user).
