# Architecture

## Status

Phase 1 established the module boundaries, dependency injection, design system
and navigation shell. Phase 2 added the domain model, repository contracts, use
cases and the Room/DataStore persistence implementations. Phases 3–6 delivered
the Home dashboard, task editor, monthly tracker, hourly schedule and progress
analytics. Phase 7 added reminders, recurring tasks, rollover and the home-screen
widget. Phase 8 is deferred for now; Phase 9 added personalization, English and
Bangla localization, locale-aware formatting and optional offline prayer times.

## Goals

- **Offline-first**: every core feature works without a network.
- **Single source of truth**: Home, Tracker, Schedule and Progress observe the
  same repositories; no screen keeps its own copy of the data.
- **Maintainable boundaries**: business rules do not depend on Compose, Android
  or the database implementation.
- **Incremental growth**: a new feature can be added without editing unrelated
  features.
- **KMP-ready**: shared logic uses multiplatform types and avoids Android APIs,
  so it can later move into shared source sets without a rewrite.

## Layers

| Layer | Modules | Responsibilities |
| --- | --- | --- |
| Presentation | `:app`, `:feature:*` | Compose screens, ViewModels, UI state/events, navigation integration |
| Domain | `:core:domain`, `:core:model`, `:core:common` | Entities, repository contracts, use cases, validation, time and dispatcher abstractions |
| Data | `:data`, `:core:database`, `:core:datastore` | Repository implementations, Room entities/DAOs, mapping, preferences |
| Platform | `:platform:android` | Android APIs: notifications, WorkManager, Google auth, Drive |
| Foundation | `:core:designsystem`, `:core:ui`, `:core:navigation`, `:core:testing`, `build-logic` | Theme, shared UI, navigation contracts, test utilities, build conventions |

The dependency direction is:

```
:app
  ├── :feature:*  ──► :core:domain, :core:model, :core:common,
  │                   :core:designsystem, :core:ui, :core:navigation
  ├── :data       ──► :core:domain, :core:model, :core:common,
  │                   :core:database
  ├── :core:datastore ──► :core:domain, :core:model, :core:common
  └── :platform:android ──► :core:domain, :core:model, :core:common

:core:domain ──► :core:model, :core:common
:core:database ──► :core:model, :core:common
:data ──► :core:database, :core:domain, :core:model, :core:common
```

`:app` is the only module allowed to assemble implementations into the Hilt
graph. Feature modules never see Room, DataStore, Google APIs or the Android
`Context` of a data source.

## Module responsibilities

### `:app`

- `TempoApplication` (`@HiltAndroidApp`) and `MainActivity` (`@AndroidEntryPoint`).
- Application-level Hilt bindings:
  - `AppModule`: `DispatcherProvider`, `TimeProvider`, `IdProvider`.
  - `DataModule`: repository contract → implementation bindings.
- Database and DataStore Hilt modules live with their owning core modules
  (`DatabaseModule` in `:core:database`, `DataStoreModule` in `:core:datastore`),
  so `:app` does not depend on Room or DataStore directly.
- `TempoApp` composable: bottom navigation, `NavHost`, back-stack
  policy.
- No business logic.

### `:core:common`

- `DispatcherProvider` / `DefaultDispatcherProvider`.
- `TimeProvider` / `SystemTimeProvider` (system clock and time zone).
- `IdProvider` / `UuidProvider` for record identifiers.
- `TempoResult` / `TempoError` plus `tempoCatching` for explicit, non-throwing
  domain outcomes.

Business code injects these abstractions instead of touching `Dispatchers`,
`Clock.System` or `UUID` directly, keeping use cases deterministic in tests.

### `:core:model`

Platform-independent domain entities and enums: `Task`, `TaskPriority`, `Habit`,
`HabitLog`, `HabitStatus`, `Reminder`, `ReminderKind`, `RecurringTask`,
`RecurrenceKind`, `SyncStatus`, `SyncResult`, `DailyProgress`, `MonthlyProgress`,
`MonthlyAnalytics`, `WeeklySummary`, `HourlyProgress`, `HabitCompletion`, `ThemeMode`, `ThemePreset`, `ColorChoice`,
`PrayerCalculationMethod`, `PrayerLocation`, `PrayerTimes`, `PrayerName` and
`UserPreferences`.

### `:core:domain`

Repository contracts (`TaskRepository`, `HabitRepository`,
`HabitLogRepository`, `RecurringTaskRepository`, `PreferencesRepository`,
`SyncRepository`), validators and use cases. `ReminderScheduler` is the platform
contract for alarms, while `ReminderPlanner` and `ReminderSync` own the time
rules and keep persisted records in sync with scheduled notifications.
`TaskWidgetUpdater` requests widget refreshes without exposing Android types.
Analytics use cases aggregate observed tasks and habit logs; their rules are
documented in [ANALYTICS.md](ANALYTICS.md). No Android, Compose, Room or Hilt
types. Constructor injection of `DispatcherProvider`, `TimeProvider` and
`IdProvider` is allowed. Use cases return `TempoResult` rather than throwing.

### `:core:database`

Room database (`TempoDatabase`, version 2), entities, DAOs, type converters and
the migration registry. `DatabaseModule` provides the database and DAOs to
Hilt. Room types must never leak into `:core:domain` or features. See
[DATABASE.md](DATABASE.md).

### `:core:datastore`

`PreferencesRepositoryImpl`: DataStore-backed user preferences (theme mode,
preset, optional accent and priority colors, dynamic color, auto-sync,
notifications, schedule hours, optional prayer settings and cached prayer times
with coordinates). `DataStoreModule` provides the preferences `DataStore` to
Hilt.

### `:core:designsystem`

Single source of visual truth: color schemes, semantic colors, typography,
shapes, spacing and reusable components. Feature modules must not hardcode
colors. See [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md).

### `:core:ui`

Shared presentation utilities that are not visual tokens: preview annotations
(`@ThemePreviews`, `@DevicePreviews`), locale-aware date/time formatting
following the device locale and 12/24-hour setting, and runtime permission
helpers (notifications, plus location requested by Settings through its own
launcher).

### `:core:navigation`

`TopLevelDestination`: route, localized label resource and icon for the five
primary destinations. This module contains contracts only; it does not own the
`NavHost`.

### `:core:testing`

`MainDispatcherRule` and, later, shared fakes for repositories and clocks.
Consumed with `testImplementation(project(":core:testing"))`.

### `:feature:*`

Each feature owns its screen, ViewModel (from Phase 3), UI state/events and its
navigation registration:

```kotlin
fun NavGraphBuilder.homeScreen() {
    composable(route = TopLevelDestination.Home.route) { HomeScreen() }
}
```

The app shell calls these extensions. Feature-to-feature dependencies are not
allowed; shared behaviour belongs in `core`.

### `:data`

Repository implementations and mappers. Implements `core:domain` contracts and
depends on `core:database`. Entities map to domain models here so Room stays
behind the repository boundary.

### `:platform:android`

Android-only integrations behind interfaces: AlarmManager-based reminders and
notification channels, WorkManager maintenance, the RemoteViews home-screen
widget, approximate location lookup for offline prayer times, Google
authentication, Drive access and backup file access. `AndroidLocationProvider`
implements `LocationProvider` and returns `null` cleanly when permission or
location services are unavailable. `AndroidAppInfoProvider` implements
`AppInfoProvider` using `PackageManager` so Settings > About can show the
installed version without exposing Android APIs to domain or presentation code.

### `build-logic`

Convention plugins:

- `tempo.android.library` — `com.android.library`, compileSdk 37, minSdk 24,
  Java 17, shared test runner.
- `tempo.android.library.compose` — the above plus Compose compiler support.

This keeps module build files short without hiding dependency declarations.

## Dependency rules

1. Features may depend on `core:domain`, `core:model`, `core:common`,
   `core:designsystem`, `core:ui` and `core:navigation`.
2. Features must not access Room DAOs, DataStore or Google Drive APIs.
3. Features must not depend on other features.
4. Domain must not depend on data, presentation, platform or Android classes.
5. Data implements domain contracts; domain never imports data types.
6. Platform implementations are injected through interfaces declared in domain
   or common modules.
7. `:app` assembles the graph and owns the navigation host.
8. Shared UI must not contain feature-specific business logic.
9. Circular dependencies are forbidden.
10. `:core:model`, `:core:domain` and `:core:common` must remain free of
    `android.*` imports (checked in review; a dependency-analysis task can be
    added later).

## MVVM and unidirectional data flow

Each feature follows the same shape (introduced fully in Phase 3):

```
Screen ──events──► ViewModel ──► UseCase ──► Repository ──► Database
   ▲                                                              │
   └──────────── StateFlow / UI state ◄── Flow ◄──────────────────┘
```

- One immutable `UiState` per screen (loading, content, empty, error).
- `StateFlow` for state; a channel/`SharedFlow` for one-time effects.
- `collectAsStateWithLifecycle()` in Compose.
- ViewModels invoke use cases and never query DAOs directly.
- Composables are stateless where possible and receive state plus callbacks.

## Dependency injection

- Hilt entry points are at the application boundary:
  - `TempoApplication` with `@HiltAndroidApp`.
  - `MainActivity` with `@AndroidEntryPoint`.
- Provider/binding modules live with the layer they configure:
  - `AppModule` (`:app`) provides `DispatcherProvider`, `TimeProvider` and
    `IdProvider`.
  - `DatabaseModule` (`:core:database`) builds `TempoDatabase` and exposes DAOs.
  - `DataStoreModule` (`:core:datastore`) provides the preferences `DataStore`.
  - `DataModule` (`:app`) binds repository contracts to implementations.
- Platform implementations are bound in `:platform:android` modules (or in
  `:app` when they need Android context).
- Domain and model modules have no Hilt dependency, so a future non-Android
  target can use a different DI mechanism.
- `SyncRepository` is declared in domain but intentionally unbound until its
  Google Drive implementation exists in Phase 8.

## Navigation

- Navigation Compose with string routes declared in `TopLevelDestination`.
- The app shell shows a `NavigationBar` with the five destinations.
- Switching tabs uses `popUpTo(startDestination) { saveState = true }`,
  `launchSingleTop` and `restoreState`, preserving each tab's state and
  preventing duplicate back-stack entries.
- Deep routes (for example a task editor) will live in the owning feature and be
  registered through that feature's `NavGraphBuilder` extension.
- The navigation host contains no business logic.

## Key decisions

| Decision | Rationale |
| --- | --- |
| AGP 9.2.1 with built-in Kotlin | Removes the `kotlin-android` plugin and version conflicts; the Compose plugin still pins KGP 2.2.10. |
| compileSdk/targetSdk 37 | `androidx.core:core-ktx:1.19.0` and lifecycle 2.11.0 require API 37. |
| Version catalog + convention plugins | One place for versions; consistent SDK/Java config across 18 modules. |
| `kotlinx-datetime` 0.6.2 | Stable multiplatform date/time types. Version 0.7+ moves `Instant`/`Clock` to `kotlin.time`, which is still experimental on Kotlin 2.2.10; revisit after upgrading Kotlin. |
| Dynamic color off by default | Semantic priority colors and a restrained palette must stay consistent across devices. |
| String routes | Simple and stable for five top-level destinations. Type-safe routes can be adopted when nested graphs grow. |
| Android library modules for core | Simplest Phase 1 setup. Pure Kotlin code inside them keeps a later move to KMP shared source sets straightforward. |
| `TempoResult` instead of exceptions | Domain operations return explicit success/failure values; `tempoCatching` maps unexpected exceptions to `TempoError.Storage` and rethrows cancellation. |
| IDs and timestamps via providers | Use cases inject `IdProvider` and `TimeProvider` so records are deterministic in tests and IDs are not generated inside repositories. |
| Tombstone deletes | Repositories mark rows deleted (`deleted_at`) rather than removing them, preserving history for Phase 8 synchronization. |
| Repository contracts carry explicit timestamps | `deleteTask(id, deletedAt)` / `deleteHabit(id, deletedAt)` keep the clock in the domain, not the data layer. |
| Hilt modules live with their layer | `:core:database` owns `DatabaseModule` and `:core:datastore` owns `DataStoreModule`, so `:app` does not depend on Room or DataStore directly; repository bindings stay in `:app`. |
| Schedule range from preferences | Hour-slot validation uses the user's configured range, not a hardcoded 6..23. |
| Room 2.8.5 + DataStore 1.3.0 | Current stable releases compatible with AGP 9 / compileSdk 37. |
| AlarmManager one-shot reminders | `setAndAllowWhileIdle` provides close timing without the exact-alarm permission; habits reschedule themselves after firing. |
| WorkManager for maintenance | Daily recurrence materialization and reminder rebuilding are deferrable; unique periodic/immediate work prevents duplicate workers. |
| Recurrence definition + 14-day horizon | Keeps the definition table bounded while still showing upcoming occurrences promptly. |
| Duplicate protection in the database | A unique `(recurrence_id, recurrence_date)` index plus `insertTaskIfAbsent` makes materialization idempotent even if workers overlap. |
| Reminder sync inside repositories | Every task/habit mutation immediately updates its alarm without features coordinating reminders manually; failures never fail the write. |
| Idempotent, reload-based rollover | The use case reloads tasks before moving them so stale previews cannot overwrite newer edits, and `originalDate` preserves history. |
| RemoteViews widget | Works on the minimum supported API without adding Glance or another UI stack; refresh requests flow through a domain contract. |
| On-device prayer calculation | The optional feature needs no network; only an approximate location is requested on demand, and the last coordinates/times are cached locally. |
| English + Bangla resources with locale formatting | Every screen module owns its strings and `values-bn` translations; formatting uses platform locale patterns and the device 12/24-hour setting instead of hardcoded patterns. |

## Deferred / open questions

- Google Drive `SyncRepository` implementation (Phase 8).
- Whether `core:model`, `core:domain` and `core:common` become pure Kotlin or
  KMP modules when the multiplatform migration starts.
- Type-safe Navigation Compose routes.
- Automated module-boundary checks (for example the Gradle dependency-analysis
  plugin).
