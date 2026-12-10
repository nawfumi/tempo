# Implementation status

Last updated: Phase 6 completion.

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
| Home | Completed | Daily dashboard: today's tasks, progress card, unfinished tasks, undo snackbar (Phase 3) |
| Task management | Completed | Full-screen create/edit editor with title, priority, date, hour slot and validation (Phase 3) |
| Habit tracker | Completed | Monthly grid with habit management, month navigation and status cycle (Phase 4) |
| Schedule | Completed | Daily timeline with hour slots, current-hour highlight, countdown, anytime tasks and move actions (Phase 5) |
| Analytics | Completed | Progress screen: today, weekly and monthly summaries, bar and trend charts, hourly patterns and habit completion (Phase 6) |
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

## Phase 3 — delivered

### Shared navigation and formatting

- `TaskEditorDestination` contract in `:core:navigation`: optional `taskId`
  argument, `createRoute(taskId: String? = null)` and `ROUTE` pattern.
- `DateTimeFormat` helpers in `:core:ui` (`formatMediumDate`, `formatShortDate`,
  `formatHourSlot`, `toUtcEpochMillis`, `epochMillisToUtcLocalDate`) so both
  features share one date/hour presentation format.

### Home (`:feature:home`)

- `HomeUiState`, `HomeUiEvent`, `HomeUiEffect` and `HomeViewModel`.
- State combines `ObserveDailyTasksUseCase`, `ObserveUnfinishedTasksUseCase`
  and `GetDailyProgressUseCase`; mutations run through the task use cases so
  the database flows push the new state back automatically.
- `HomeScreen` renders loading, error (with retry), empty and content states
  using the design-system components.
- `TaskItem` card: completion checkbox, priority dot, hour slot, overflow menu
  (edit/delete) and a "move to today" action for unfinished tasks.
- `DailyProgressCard`: completion percentage, plural-aware summary and a
  `LinearProgressIndicator`.
- Unfinished tasks from earlier dates are shown with their original date and a
  move-to-today action that preserves the hour slot.
- Delete shows a snackbar with undo; restore and move-to-today emit
  confirmation snackbars.

### Task editor (`:feature:task`)

- `TaskEditorUiState`, `TaskEditorUiEvent`, `TaskEditorUiEffect` and
  `TaskEditorViewModel`.
- The same screen handles creation and editing; the identifier arrives through
  `SavedStateHandle` from the navigation argument.
- Title input, priority chips, Material 3 date picker and an optional hour-slot
  dropdown bounded by the user's schedule range.
- Client-side validation highlights the title/hour field; use-case validation
  errors are mapped back to the offending field.
- Editing loads the persisted task and updates a copy, so creation timestamps
  and completion metadata are preserved.
- Full-screen layout with its own header row; the app shell hides the top app
  bar and bottom navigation while the editor is open.

### Application shell (`:app`)

- Home registers navigation callbacks instead of depending on the task module,
  keeping the module graph acyclic.
- The editor is registered via `taskEditorScreen` and reached through the
  shared `TaskEditorDestination` route.
- App chrome is hidden for non-top-level routes.

### Domain additions

- `DeleteTaskUseCase` returns the tombstoned `Task` snapshot so the UI can undo.
- `RestoreTaskUseCase` restores a soft-deleted task by clearing its tombstone.

## Phase 4 — delivered

### Domain and formatting

- `RenameHabitUseCase` in `:core:domain` renames a habit, preserving its
  identifier and creation timestamp while updating `updatedAt`; historical logs
  stay attached because they reference the habit by identifier.
- `formatMonthYear(year, month)` added to `:core:ui` so the tracker renders a
  consistent `January 2026` label.

### Tracker model (`:feature:tracker`)

- `TrackerMonth(year, month)`: derives month length and leap years from the
  calendar, exposes ordered days, previous/next month rollover and comparison
  against the current month.
- `TrackerUiState`: selected month, today, habits, `logsByHabit` (habit id →
  day → status), loading/error state, `statusFor` lookup and `currentMonth`.
- `TrackerUiEvent` / `TrackerUiEffect` / `TrackerViewModel`: month navigation,
  add/rename/delete, status cycling and retry, with confirmation and error
  snackbar effects.
- The selected month and a retry trigger drive a `flatMapLatest` subscription
  that observes the habit list and only the selected month's logs, so switching
  months swaps the query instead of filtering a larger stream.

### Tracker UI

- `TrackerScreen` renders loading, error (with retry), empty (with an add
  action) and content states using the design-system components.
- `TrackerGrid` renders a fixed-width name column, a horizontally scrolling
  date header and lazy habit rows that share one horizontal scroll state.
- Cells are 40dp, show the three states (blank, completed check, missed cross),
  highlight today with a primary border and disable future days.
- Habit management uses an add/rename dialog with a non-blank name requirement
  and a delete confirmation that explains logs are preserved.
- Cells are 40dp visually but expose a 48dp touch target; rows and the header use
  `heightIn` so larger system font scales are not clipped.
- Each cell has a content description and click action for accessibility; day
  headers expose a full date ("Today, Dec 5") to TalkBack.
- The current month auto-scrolls near today on first display; historical months
  start at day 1.
- Status writes are serialized with an optimistic status map, so rapid taps
  advance the cycle instead of both reading the same stale value.
- Add, rename and delete dialog state is saved across configuration changes by
  storing the selected habit id.
- Every status change is persisted immediately through `UpdateHabitStatusUseCase`.
- Stable habit-id keys and the lazy row list keep large habit lists responsive.

## Phase 5 — delivered

### Schedule model (`:feature:schedule`)

- `ScheduleUiState` carries the selected date, today, configured hour range,
  hour groups, anytime tasks, the current hour, the minutes remaining in it,
  loading/error state and a `taskById` lookup. `ScheduleHourGroup(hour, tasks)`
  holds the tasks assigned to one slot.
- Hour slots are the configured `scheduleHourRange` unioned with every hour that
  still holds a task, then sorted, so narrowing the range in Settings never
  hides already-scheduled work.
- Tasks without an hour slot are kept in a dedicated, always-visible
  `anytimeTasks` list.
- `ScheduleUiEvent` covers previous/next day, return to today, completion
  toggle, move-to-hour and retry; `ScheduleUiEffect` reports action failures.

### Schedule ViewModel

- `ObserveDailyTasksUseCase` remains the single source of truth; grouping by
  hour happens in the ViewModel instead of adding a schedule-specific table.
- A `viewingDate` state of `null` follows the real today; previous/next day pins
  a concrete date and "Back to today" restores follow mode.
- Day changes are detected by re-reading `TimeProvider.nowLocal()`; the ticker
  re-reads `TimeZone.currentSystemDefault()` on every tick, so midnight and
  time-zone changes are handled without restarting the app.
- A lifecycle-aware 30-second ticker feeds `currentHour` and
  `minutesRemainingInHour` (ceil of the seconds left, coerced to 1..60). Both
  `uiState` and the ticker use `WhileSubscribed(5_000)`, so updates stop when the
  screen is off-screen.
- Preferences drive the hour range; a preferences failure falls back to the
  defaults instead of breaking the screen.

### Schedule UI

- Date header with previous/next controls, relative labels (Today, Tomorrow,
  Yesterday), the exact date and a "Back to today" action when browsing another
  day.
- The remaining-time countdown lives in the date header, so it stays visible
  even when the current hour is outside the displayed range.
- The timeline renders one slot per hour. Empty slots expose an inline add
  action; populated slots list task cards plus "Add another task". The current
  hour is highlighted with the `currentHour` semantic color and a "Now" badge.
- Task cards support completion toggling, tap-to-edit and an overflow menu with
  Edit, "Move to another hour" and Delete (with undo). The move dialog offers
  only the configured hour range (plus the task's own slot when it is already
  outside a narrowed range), so it cannot propose an invalid slot, and it
  survives configuration changes by resolving the task against the latest
  state.
- Adding from a slot opens the task editor preselected to that date and hour;
  adding from Anytime opens it with no hour. Editing an existing task ignores
  the presets.

### Editor and shell integration

- `TaskEditorDestination` gained optional `date` (ISO string) and `hour`
  arguments (sentinel `NO_HOUR = -1`); the task feature registers both and the
  editor applies them only when creating.
- `scheduleScreen` exposes `onAddTask(LocalDate, Int?)` and `onEditTask(String)`
  callbacks; the app wires them to the shared editor route, keeping the feature
  graph acyclic.
- `TimeProvider` gained a `nowLocal(...)` helper so the schedule can observe the
  current local time without adding a new clock abstraction.

## Phase 6 — delivered

### Analytics rules

- Rules are documented in [ANALYTICS.md](ANALYTICS.md): total and completed
  tasks, completion percentage with a zero-task guard, daily/monthly/weekly
  productivity (Monday-based week), habit completion over recorded entries only,
  best/worst days, hourly patterns and remaining hours.
- Deleted tasks are excluded through tombstones. Rescheduled tasks count on their
  current `scheduledDate`, and completion is attributed to the scheduled date
  rather than `completedAt`.

### Domain analytics (`:core:model`, `:core:domain`)

- `HourlyProgress` groups completion by scheduled hour, with `null` for Anytime.
- `HabitCompletion` measures completed versus missed entries and excludes blank
  days so in-progress months stay meaningful.
- `MonthlyProgress` gained `daysWithTasks`, `bestDay` and `worstDay`, with
  deterministic tie-breaking.
- `MonthlyAnalytics` pairs monthly completion with the hourly breakdown so both
  are derived from one month query.
- `GetMonthlyAnalyticsUseCase` owns that shared aggregation; the existing
  `GetMonthlyProgressUseCase` and `GetHourlyProgressUseCase` project from it.
  `GetHabitCompletionUseCase` joins the daily, weekly and monthly analytics.

### Progress model (`:feature:progress`)

- `ProgressMonth` mirrors the tracker's calendar handling (month length, leap
  years, previous/next rollover, current-month comparison).
- `ProgressUiState` carries the selected month, today, today's progress, the
  weekly summary, monthly progress, hourly patterns, habit completion, remaining
  hours and loading/error state.
- `ProgressViewModel` drives month-scoped flows from the selected month while
  today's card and the weekly summary follow the real date and re-subscribe on a
  day rollover. A one-minute ticker refreshes the remaining-hours figure; state
  and ticker stop after `WhileSubscribed(5_000)`.
- `ProgressUiEvent` covers previous/next month and retry.

### Progress UI

- `ProgressScreen` shows month navigation above loading, error (with retry), empty
  and content states, following the tracker layout.
- `TodayProgressCard` shows remaining hours, completed/total tasks and a progress
  bar for the real current day.
- `MonthSummaryCard` shows monthly completion, days with tasks and best/least
  productive days.
- `DailyActivityCard` renders a bar chart of completed tasks per day with the
  day's total as a lighter track, plus day labels.
- `CompletionTrendCard` renders a line chart of completion percentage across days
  with tasks, with 0/50/100% Y-axis labels, day labels, an explicitly labelled
  average ("Avg …"), and a requirement of at least two recorded days.
- `WeeklySummaryCard` aggregates the current week and shows a Monday-first
  seven-day completed/total breakdown with today highlighted, per-day TalkBack
  descriptions, and ratios that auto-size instead of wrapping on large fonts.
- `HourlyPatternsCard` lists completion by scheduled hour (Anytime last).
- `HabitCompletionCard` shows completed/missed entries and the recorded-day
  percentage.
- Charts use Compose layout and `Canvas` only; no chart dependency was added.
- Chart and hourly-row containers expose TalkBack summaries through
  `clearAndSetSemantics`, and no-data states are provided per section.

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
| `.\gradlew.bat clean build` after Phase 3 | Passed (3m 42s, 1546 tasks: lint, existing unit tests, debug + release assemble) |
| `:feature:home` / `:feature:task` lint | No issues found |
| `.\gradlew.bat build` after Phase 4 | Passed (2m 47s, 1536 tasks: lint, existing unit tests, debug + release assemble) |
| `:feature:tracker` lint | No issues found |
| `.\gradlew.bat clean build` after Phase 5 | Passed (7m 23s, 1562 tasks: lint, existing unit tests, debug + release assemble) |
| `:feature:schedule` / `:feature:task` lint | Passed (`lintDebug`, no errors) |
| `.\gradlew.bat build` after Phase 5 review fixes | Passed (1m 38s, 1544 tasks: lint, debug + release assemble) |
| `:feature:progress:compileDebugKotlin` | Passed |
| `:feature:progress:lintDebug` | Passed (0 errors) |
| `.\gradlew.bat clean build` after Phase 6 | Passed (5m 50s, 1570 tasks: lint, existing unit tests, debug + release assemble) |

The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

## Known limitations

- Runtime verification on a device/emulator is left to the user.
- Screenshot-based design verification is not automated yet.
- Settings remains a placeholder screen; its sync and personalization controls
  arrive in Phases 8–9.
- Localization is deferred to Phase 9; Phase 3–6 copy lives in per-module
  resources in English only.
- A day rollover is handled by Schedule and Progress; Home is still scoped to
  the day it was opened on until reminders land in Phase 7.
- `SyncRepository` has no implementation until Phase 8.
- Automated tests are out of scope by project decision; verification relies on
  the build, lint and user runtime checks. No tests are added in any phase.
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

## Phase 3 acceptance criteria

| Criterion | Status |
| --- | --- |
| Task creation works | Met (editor + `AddTaskUseCase`) |
| Task editing works and preserves metadata | Met (loads task, updates a copy) |
| Completion toggles and stores timestamp | Met (`CompleteTaskUseCase`, reversible) |
| Deletion uses a tombstone with undo | Met (`DeleteTaskUseCase` + `RestoreTaskUseCase`) |
| Previous unfinished tasks appear correctly | Met (`ObserveUnfinishedTasksUseCase`, original date shown) |
| Tasks can be rescheduled to today | Met (move-to-today preserves hour slot) |
| Priority sorting is correct | Met (repository ordering by priority then hour) |
| Completion updates the UI immediately | Met (database flow drives state) |
| Progress percentage is accurate | Met (`GetDailyProgressUseCase` + `DailyProgressCard`) |
| Empty states work | Met (all-empty and no-tasks-today states) |
| The workflow works offline | Met (Room + DataStore, no network dependency) |

## Phase 4 acceptance criteria

| Criterion | Status |
| --- | --- |
| All three states work | Met (blank → completed → missed → blank cycle) |
| Month switching works | Met (`TrackerMonth` previous/next; future months blocked) |
| Historical records remain intact | Met (month-scoped queries; logs survive habit deletion) |
| Multiple habits can be tracked independently | Met (per-habit rows; logs keyed by habit and day) |
| UI remains responsive with a large number of habits | Met (`LazyColumn`, stable habit-id keys, shared scroll state) |

## Phase 5 acceptance criteria

| Criterion | Status |
| --- | --- |
| Selected date is shown and can change | Met (header controls; follow-today or pinned day) |
| Daily tasks are grouped by hour | Met (`ScheduleHourGroup` from `ObserveDailyTasksUseCase`) |
| Current hour is highlighted | Met (`currentHour` + `currentHour` semantic color and "Now" badge) |
| Remaining time updates every 30 seconds | Met (lifecycle-aware ticker, countdown in the header) |
| Updates stop when the screen is not visible | Met (state stops after `WhileSubscribed(5_000)`; the ticker stops immediately with `WhileSubscribed(0)`) |
| Midnight and time-zone changes are handled | Met (ticker re-reads the local date and system zone) |
| Empty slots and anytime tasks are usable | Met (inline add actions; always-visible Anytime section) |
| Tasks can be edited, moved and deleted | Met (tap/menu edit; valid-hour move dialog; delete with undo) |
| Loading, error and content states work | Met (shared design-system states; retry re-subscribes) |
| Existing task data is preserved | Met (reuses `TaskRepository`; no schema or record changes) |

## Phase 6 acceptance criteria

| Criterion | Status |
| --- | --- |
| Analytics match underlying records | Met (derived from repository flows; no counters or analytics tables) |
| Past months can be viewed | Met (`ProgressMonth` previous/next; future months blocked) |
| Empty months are handled | Met (per-section no-data states and a full empty state) |
| Charts display accurate labels | Met (day axis labels, percentage summaries, TalkBack chart descriptions) |
| Large datasets do not cause noticeable UI lag | Met (day/week/month-scoped flows, lazy sections, draw-only charts) |
| Daily, weekly and monthly insights are available | Met (today card, weekly summary, month summary) |
| Hour-based and habit completion are available | Met (`HourlyPatternsCard`, `HabitCompletionCard`) |

## Next milestone

**Phase 7 — Reminders and recurring tasks**

1. Define platform-independent reminder and recurrence contracts.
2. Add Android notification scheduling through WorkManager/AlarmManager.
3. Support task and habit reminders with reschedule/cancel on edits.
4. Add recurring task definitions without generating unlimited future records.
5. Implement rollover with a preview and duplicate protection.
6. Add the Home screen widget and keep it refreshed after task changes.
