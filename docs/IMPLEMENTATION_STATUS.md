# Implementation status

Last updated: Phase 10 follow-up Batch A.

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
| Reminders | Completed | Task and habit reminders through AlarmManager, notification channels, rescheduling and runtime permission (Phase 7) |
| Recurring tasks | Completed | Daily, weekly and selected-weekday definitions materialized for a bounded horizon (Phase 7) |
| Rollover | Completed | Unfinished tasks move to today with a preview, idempotent updates and original-date history (Phase 7) |
| Home widget | Completed | RemoteViews "Today" widget with summary, quick completion and repository-driven refresh (Phase 7) |
| Google Drive sync | Pending | Phase 8 (deferred for now) |
| Backup / restore | Pending | Phase 8 (deferred for now) |
| Personalization | Completed | Theme modes/presets, accent and priority colors, schedule hours, English/Bangla resources, locale-aware formatting, optional offline prayer times with cached location (Phase 9) |
| Release | Completed | Phase 10: custom adaptive/monochrome icon, splash screen, catalog versioning, optional keystore signing, R8 shrinking/resource optimization, privacy policy, Play Store listing and generated store graphics; signed upload/runtime check left to release owner |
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
- App shell with Material 3 bottom navigation and `NavHost` (the duplicate top
  app bar title was later removed in Phase 10).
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

## Phase 7 — delivered

### Platform-independent reminder contracts (`:core:model`, `:core:domain`)

- `Reminder` and `ReminderKind` describe a one-shot notification request with a
  stable target id, title and trigger instant. Presentation stays in the
  platform layer.
- `ReminderScheduler` is the scheduling contract; scheduling the same target
  again replaces the previous request.
- `ReminderPlanner` owns every time rule: task hour plus reminder offset,
  already-passed checks, and the next daily occurrence for habits (including a
  one-minute grace window).
- `ReminderSync` rebuilds or cancels alarms for one task/habit and swallows
  scheduling failures so notification problems never fail a database write.
  Repository implementations call it after every mutation.
- `RescheduleRemindersUseCase` rebuilds all pending reminders after reboot,
  app update, clock or time-zone changes.

### Android reminders (`:platform:android`)

- `ReminderSchedulerImpl` uses `AlarmManager.setAndAllowWhileIdle` with
  `RTC_WAKEUP` one-shot alarms. No exact-alarm permission is required.
- `ReminderNotifications` creates the `tempo_reminders` channel, checks runtime
  `POST_NOTIFICATIONS` permission on Android 13+ and posts the notification.
- `ReminderReceiver` reloads the persisted record and notification preference
  before posting, so stale alarms never notify for deleted/completed records or
  when notifications are disabled. It reschedules only the habit that fired, so
  habits due at the same time are not cancelled.
- `ReminderBootReceiver` handles `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`,
  `TIME_CHANGED` and `TIMEZONE_CHANGED`.
- `POST_NOTIFICATIONS` and `RECEIVE_BOOT_COMPLETED` are declared in the platform
  manifest; the editor and tracker request permission through the shared
  `:core:ui` helper.

### Recurring tasks

- `RecurringTask` and `RecurrenceKind` (`DAILY`, `WEEKLY`) hold the definition;
  `weekdays` supports selected weekdays, and an empty set repeats on the start
  date's weekday.
- `MaterializeRecurringTasksUseCase` materializes concrete task rows for a
  bounded 14-day horizon starting from the definition's start date (or today,
  whichever is later). A unique `(recurrence_id, recurrence_date)` index and
  `insertTaskIfAbsent` make repeated runs idempotent.
- `AddRecurringTaskUseCase` validates through the shared task rules, stores the
  definition and materializes immediately.
- `StopRecurringTaskUseCase` tombstones the definition and future occurrences
  while keeping past and today's occurrences intact.
- The task editor exposes None/Daily/Weekly/Selected-days repeat options and a
  stop-recurrence action when editing a generated occurrence.

### Rollover

- `RolloverTasksUseCase` reloads each task from the repository, skips deleted
  and completed rows, moves only tasks before today and records the first
  `originalDate`. The operation is idempotent, so confirming a stale preview
  twice cannot move the same work twice or overwrite newer edits.
- Home shows a preview dialog listing the tasks and a bulk "Rollover all"
  action; individual unfinished tasks still move one at a time.

### Background maintenance and widget

- `MaintenanceWorker` runs daily through a unique periodic WorkManager request
  (battery-not-low constraint) and immediately after launch through a unique
  one-time request. It extends the recurrence horizon, rebuilds reminders and
  refreshes the widget. Dependencies come from a Hilt `EntryPoint`, keeping
  WorkManager's default initializer.
- `TodayTasksWidgetProvider` renders a RemoteViews summary (completed/total),
  up to five rows, an empty state and a quick completion/reopen action.
- `TaskWidgetUpdater` is a domain-level contract; the Android implementation
  broadcasts to placed widgets after every task mutation and after maintenance.

### Home date handling

- Home now observes the local date instead of capturing it once. A coroutine
  waits until local midnight, switches the dashboard to the new day and
  materializes recurring occurrences; the recurring horizon is also extended on
  launch.

### Database schema v2

- `tasks` gained `reminder_offset_minutes`, `recurrence_id`, `recurrence_date`
  and `original_date`; `habits` gained `reminder_hour` and `reminder_minute`.
- New `recurring_tasks` table stores definitions only.
- `MIGRATION_1_2` adds every column and table explicitly with safe defaults, so
  existing tasks, habits and logs are preserved.

## Phase 9 — delivered

### Appearance and customization

- `ThemePreset` and `ColorChoice` model enums are persisted in DataStore along
  with `ThemeMode`. `UserPreferences` also stores optional priority color
  overrides, schedule hours and prayer-time settings/cache; new fields default
  safely, preserving existing preferences.
- `:core:designsystem` adds five presets (`Tempo`, `Ocean`, `Forest`, `Sunset`,
  `Violet`), optional accent overrides for primary roles, and custom high /
  medium / low priority colors while keeping semantic defaults when `DEFAULT`
  is selected.
- `MainActivity` observes preferences through `AppViewModel` and applies mode
  (system/light/dark), dynamic color, preset, accent and priority colors at the
  root, so appearance changes apply immediately and survive restarts.
- The Settings screen is now a full Hilt MVVM screen with sections for theme,
  presets, dynamic color, accent, priority colors, schedule hour range,
  notification toggle (wired to `SetNotificationsEnabledUseCase`) and prayer
  times. When dynamic color takes effect on Android 12+, a visible note explains
  that it overrides the preset and accent color, and those controls are disabled.
- Schedule range changes flow through the existing preferences contract and
  continue to bound task hour-slot validation and Schedule's hour list.

### Localization

- All user-facing feature strings live in per-module `res/values/strings.xml`
  resources, with complete `res/values-bn/strings.xml` Bangla translations for
  the app, navigation, platform widget/reminders, and every feature module.
- `app/src/main/res/xml/locales_config.xml` declares English and Bangla as
  supported app locales (Android 13+ per-app language support).
- `DateTimeFormat` now builds locale-aware patterns with
  `DateFormat.getBestDateTimePattern`/`SimpleDateFormat` and uses the device's
  12/24-hour setting, replacing hardcoded month/weekday English output.
- Tracker weekday header letters moved from a Kotlin constant into a translated
  string array; task editor and progress weekday arrays also have Bangla
  values.

### Optional prayer times

- `PrayerCalculationMethod` supports Muslim World League, ISNA, Egyptian,
  Karachi, Makkah (Umm Al-Qura), Dubai, Singapore and Diyanet/Turkey.
- `PrayerTimeCalculator` is a platform-independent offline solar calculator.
  `GetPrayerTimesUseCase` reuses cached results for the same day, method,
  location and UTC offset, and recomputes/caches best-effort when any of those
  change; the last times and coordinates persist in DataStore so the feature
  works offline and across restarts.
- `LocationProvider` is a domain contract; `AndroidLocationProvider` requests an
  approximate single fix through `LocationManager` only after the user enables
  prayer times and taps the location action. `ACCESS_COARSE_LOCATION` is
  declared with a contextual explanation on the Settings screen and a runtime
  permission request at the moment of use.
- Settings shows the location explanation, location action/status, method
  selector and today's times. Home shows an optional prayer-times card when the
  feature is enabled and a location is set; core task workflows do not depend on
  it.

## Phase 10 - delivered

### Branding and launch experience

- Replaced the template launcher assets with a custom Tempo adaptive icon:
  brand teal gradient background, white clock face with a teal check mark,
  and an alpha-only monochrome layer for themed icons. Legacy `mipmap-*`
  launchers are generated PNGs for mdpi through xxxhdpi (rounded and round);
  the template `.webp` files were removed.
- Launch theme foundation uses `tempo_window_background` and brand colors in
  light and night resources. Pre-Android 12 devices show
  `splash_background.xml` (a centered `ic_splash_logo` mark on the window
  background); Android 12+ uses `windowSplashScreenBackground` and
  `windowSplashScreenAnimatedIcon` in `values-v31/themes.xml`.
- The manifest launches `MainActivity` with `Theme.Tempo.Starting`;
  `MainActivity.onCreate` swaps to `Theme.Tempo` before `super.onCreate` so
  the Compose content uses the regular window theme.
- Settings gained an **About** section showing the app name, installed version
  and build number, a short description and a privacy summary (English and
  Bangla). Version metadata comes from `AppInfo` in `:core:model`,
  `AppInfoProvider`/`GetAppInfoUseCase` in `:core:domain`, and
  `AndroidAppInfoProvider` in `:platform:android` using `PackageManager`.

### Versioning, signing and R8

- App version lives in `gradle/libs.versions.toml` as `appVersionCode = "1"`
  and `appVersionName = "1.0.0"`, consumed by `app/build.gradle.kts`.
- Release signing reads the gitignored root `keystore.properties` when present
  and creates the `release` signing config. Without it the release build still
  succeeds and produces an unsigned APK for local inspection.
  `keystore.properties.example` documents the required keys; `.gitignore`
  excludes `keystore.properties`, `*.jks` and `*.keystore`.
- Release builds enable `optimization { enable = true }` and apply
  `proguard-android-optimize.txt` plus `app/proguard-rules.pro`. The project
  rules keep enum constant names used by DataStore and preserve source
  file/line metadata (renamed to `SourceFile`) for mapping-based stack trace
  deobfuscation. AGP 9.2 requires the documented opt-in
  `android.r8.gradual.support=true` in `gradle.properties`.
- Release builds produce R8 mapping/report outputs under
  `app/build/outputs/mapping/release/`. Debug remains unminified.

### Performance review and optimizations

- Removed the shell's `CenterAlignedTopAppBar` for the five top-level screens:
  its title duplicated the already-visible bottom navigation label and cost a
  full header row on every screen. `Scaffold` still supplies the status-bar
  inset through its inner padding, so content starts safely below the system
  bars; the task editor keeps its own header.
- Tracker grid day accessibility labels are formatted once per month and
  remembered instead of calling the formatter inside each of the up to 31 day
  header cells on every recomposition.
- Progress separates the remaining-hours value from the raw minute ticker with
  `distinctUntilChanged`, so UI state no longer emits every 60 seconds when the
  whole remaining-hours figure is unchanged. The ticker still wakes each
  minute only while subscribed and UI state still follows the local date.
- Audited the other hotspots and found no additional concrete changes needed:
  screens collect state with `collectAsStateWithLifecycle`; list items use
  stable keys; Home/Schedule/Progress tickers are lifecycle-bound; Room task
  and habit-log queries are date-scoped and backed by existing indices; startup
  schedules WorkManager maintenance without blocking initialization.
- No schema changes were made; existing Room data and preferences are
  untouched.

### Privacy, release documentation and store assets

- `docs/PRIVACY_POLICY.md` documents on-device storage, permissions (including
  library-merged local-background-work permissions and the absence of the
  `INTERNET` permission), device backup behavior, deletion and the deferred
  Phase 8 scope.
- `docs/RELEASE.md` covers version bumping, keystore creation/signing, APK/AAB
  outputs, R8 mapping retention, release smoke-test checklist, Play Console
  steps, store asset status and the decision not to include crash reporting.
- `docs/PLAY_STORE_LISTING.md` contains English and Bangla listing copy,
  short/full descriptions and a screenshot shot list. Generated store graphics
  live in `store/icon-512.png` (512x512) and `store/feature-graphic.png`
  (1024x500); `store/README.md` explains why screenshots are captured from a
  running release build rather than committed.
- Crash reporting is intentionally omitted for this release: Tempo remains
  privacy-first with no third-party SDKs and no network permission. The
  release guide documents the disclosure and Data safety updates required if a
  privacy-compatible option is added later.
- `README.md` and `docs/ARCHITECTURE.md` were refreshed for the complete
  feature set, release workflow and `AndroidAppInfoProvider`.

### Tests and follow-up

- Per the project's no-new-tests decision, roadmap Phase 10 test expansion
  (steps 1-5: unit, database, ViewModel, Compose UI and integration tests) is
  out of scope. The existing `:core:common` and `:core:navigation` unit tests
  remain and run as part of `build`; verification relies on the build, lint and
  the project owner's device checks.

## Phase 10 follow-up - Batch A

A post-release UX, accessibility and localization audit was split into batches;
this batch delivers the first sixteen low-risk items without schema changes.

### Destructive actions and guards

- Task Editor can now delete an edited task through `DeleteTaskUseCase` after a
  `TempoDialog` confirmation. The tombstoned snapshot is offered in a snackbar
  with **Undo**, which restores it through `RestoreTaskUseCase`; dismissing the
  snackbar or restoring navigates back instead of leaving a stale editor open.
- Task Editor tracks a baseline snapshot of editable fields and asks before
  discarding unsaved changes from either the header Back button or system back.
  Header Back is disabled while saving or deleting (`isBusy`), and form inputs
  are disabled during either operation.
- Habit deletion on the Tracker now confirms before calling
  `DeleteHabitUseCase`, which returns the tombstoned snapshot. The
  **Habit deleted** snackbar offers **Undo**, backed by the new
  `RestoreHabitUseCase` that clears `deletedAt` and re-registers any reminder
  through the repository.
- Removed the duplicate full-width **Move to today** button from task items;
  the overflow menu keeps the action.

### Scheduling and date selection

- The Schedule date header opens a Material3 `DatePickerDialog`; confirming
  emits `ScheduleUiEvent.SelectDate` and updates `viewingDate`.
- When viewing today, the schedule list scrolls to the current hour group on
  first display and skips scrolling if that hour is absent.
- `HabitReminderDialog` now follows the device 12/24-hour setting via
  `DateFormat.is24HourFormat` instead of hard-coding 24-hour time.

### String resources and localization

- ViewModels no longer embed English fallback copy in `TempoError.Storage`;
  storage errors carry `message.orEmpty()` and the UI maps them to translated
  generic resources.
- Added locale-aware digit helpers (`formatLocalizedNumber`,
  `formatLocalizedFraction`) and applied them to tracker day numbers, progress
  chart axis labels and progress fractions. Chart labels remain cached per
  month and continue to expose readable accessible descriptions.
- Added the new Schedule, Task Editor and Tracker strings in both English and
  Bangla; all module string keys remain in parity.

### Design system and performance polish

- Added `TextStyle.tabularNumerals()` (`fontFeatureSettings = "tnum"`) and
  applied it to numeric labels, progress values, prayer times, schedule hour
  labels and tracker day numbers.
- Removed `TextAutoSize` and the 9.sp auto-shrinking from `WeeklySummaryCard`;
  fractions now use a readable `labelSmall` style with ellipsis if needed.
- Added `contentType` to lazy list items on Home, Schedule, Tracker and
  Progress for better reuse during composition.
- Bottom navigation destinations now define filled/selected and outlined/
  unselected icon pairs, and the shell switches them by selected state.
- Gave `TrackerGrid` habit action menus explicit 48dp minimum touch targets;
  audited other icon buttons and kept Material3 `IconButton` defaults (48dp).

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
| `.\gradlew.bat :app:assembleDebug` after Phase 7 | Passed (debug APK produced) |
| `.\gradlew.bat build` after Phase 7 | Passed (1560 tasks: lint, existing unit tests, debug + release assemble) |
| `.\gradlew.bat clean build` after Phase 7 | Passed (6m 7s, 1582 tasks: lint, existing unit tests, debug + release assemble) |
| `:platform:android:lintDebug` after Phase 7 | Passed after adding the notification permission check and fixing resource/plurals issues |
| `:feature:settings:lintDebug` after Phase 9 | Passed after replacing `Context.getString` in Compose with `stringResource`/`rememberUpdatedState` |
| `.\gradlew.bat clean build` after Phase 9 | Passed (5m 51s, 1590 tasks: lint, existing unit tests, debug + release assemble) |
| `.\gradlew.bat build` after Phase 9 review fixes | Passed (2m 13s, 1572 tasks: lint, existing unit tests, debug + release assemble) |
| `.\gradlew.bat :app:assembleDebug :app:assembleRelease` with Phase 10 release config | Passed (8m 48s, 1031 tasks; R8 minifyReleaseWithR8 and resource shrinking ran; debug APK 14,738,842 bytes, release APK 2,366,101 bytes before final polish) |
| English/Bangla string key parity after About strings | Passed (all module `values/strings.xml` and `values-bn/strings.xml` keys match) |
| Merged release manifest permission review | No `INTERNET` permission; declarations match privacy policy |
| `.\gradlew.bat clean build` after Phase 10 and top-bar removal | Passed (9m 12s, 1589 tasks: lint, existing unit tests, debug + minified release assemble; debug APK 14,738,842 bytes, unsigned release APK 2,349,717 bytes, R8 mapping generated). An earlier incremental `build` hit a transient KSP snapshot mismatch; stopping the daemon, clearing the configuration cache and running `clean build` resolved it. |
| English/Bangla string key parity after follow-up Batch A | Passed (all six feature modules match; Home 45, Progress 46, Schedule 36, Settings 69, Task 53, Tracker 40 keys) |
| `.\gradlew.bat build` after follow-up Batch A | Passed (21s incremental, 18 tasks executed, 1571 actionable tasks: lint, existing tests, debug + minified release assemble all up to date/successful) |

The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

## Known limitations

- Runtime verification on a device/emulator is left to the user.
- Screenshot-based design verification is not automated yet.
- Settings covers appearance, schedule, notifications and optional prayer
  times. Google Drive sync and backup controls remain pending with Phase 8,
  which is deferred for now.
- Localization ships English and Bangla resources with locale-aware date/time
  formatting; layouts use flexible rows/scrollable choices so translated labels
  can grow without breaking structure.
- Prayer times use standard offline solar calculations; high-latitude fallback
  uses angle-based night portions rather than a separate high-latitude rule
  set, and times are informational rather than an authoritative religious
  schedule.
- Home and Progress follow local midnight and Schedule re-reads the local date,
  so an open screen moves to the new day without a restart.
- Reminders use `AlarmManager.setAndAllowWhileIdle` rather than exact alarms, so
  Android may delay delivery during Doze; exact alarms are intentionally not
  requested.
- Notifications require the runtime `POST_NOTIFICATIONS` permission. If it is
  denied, reminders are skipped silently while every other feature keeps
  working.
- Recurring tasks materialize a 14-day horizon; later occurrences appear when
  Home opens the app or the daily maintenance worker runs. A definition whose
  `startDate` is in the past begins materializing from today rather than
  backfilling an unbounded history.
- The home-screen widget shows at most five tasks because of RemoteViews
  background limits and also relies on a 30-minute platform update fallback.
- Recurrence supports daily, weekly and selected weekdays only, as scoped by the
  roadmap.
- `SyncRepository` has no implementation until Phase 8.
- Automated tests are out of scope by project decision; verification relies on
  the build, lint and user runtime checks. No tests are added in any phase.
- Module boundary rules are enforced by review, not by an automated dependency
  check.
- Release signing secrets are intentionally not in the repository: a release
  APK/AAB is signed only when the release owner supplies a local
  `keystore.properties` and keystore. Without them the build produces an
  unsigned release artifact for inspection.
- Play Store phone screenshots are not stored in the repository because they
  must show the running release build; capture them using the shot list in
  `docs/PLAY_STORE_LISTING.md`.
- Crash reporting is intentionally not included in this release to keep the
  app free of third-party SDKs and network data flow; see `docs/RELEASE.md` for
  the privacy disclosure required if it is added later.
- AGP 9.2 reports `android.r8.gradual.support=true` as an experimental opt-in
  flag; the minified release build should be part of the project owner's
  runtime smoke test.
- Phase 8 (Google Drive sync, backup and restore) remains deferred, so the
  corresponding roadmap Phase 10 integration tests and acceptance criterion
  are out of scope for this release.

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

## Phase 7 acceptance criteria

| Criterion | Status |
| --- | --- |
| Notifications work within Android platform restrictions | Met (`setAndAllowWhileIdle`, permission check, channels; exact alarms deliberately avoided) |
| Editing tasks updates reminders | Met (`ReminderSync` runs inside every repository mutation) |
| Recurring tasks do not create duplicates | Met (unique `(recurrence_id, recurrence_date)` index + `insertTaskIfAbsent`) |
| Rollover does not lose original task information | Met (identity preserved; `originalDate` records the first date) |
| All new features remain optional | Met (reminders default off, notifications permission optional, recurrence defaults to None, rollover requires confirmation, widget is opt-in by placement) |

## Phase 9 acceptance criteria

| Criterion | Status |
| --- | --- |
| Light, dark and system-default themes are available | Met (`ThemeMode` + Settings selector + `AppViewModel` wiring) |
| Theme preference survives restarts | Met (DataStore-backed preferences observed at the activity root) |
| Custom priority colors, theme presets, optional accent and schedule hours are configurable | Met (Settings appearance/schedule sections; design-system presets and overrides) |
| All user-facing strings are externalized with Bangla support | Met (per-module English + `values-bn` resources, locale config, translated weekday arrays) |
| Date and time formatting respects locale and device clock setting | Met (`DateTimeFormat` uses locale-aware platform patterns and 12/24-hour setting) |
| Localization does not break layouts | Implemented with scrollable/wrapping choice rows and flexible text containers; runtime layout check left to user |
| Location permission is requested only when needed with a clear explanation | Met (coarse permission declared; requested only from prayer-times location action; explanation shown in Settings) |
| Calculation method is configurable and results are cached locally | Met (method selector; DataStore cache of last times and coordinates) |
| Offline/graceful failures do not affect core workflows | Met (prayer failures only show a Settings message; Home card is optional; calculator works offline) |

## Phase 10 acceptance criteria

Roadmap test steps 1-5 are skipped by the project's no-new-tests decision;
their criteria are recorded as out of scope rather than claimed as met.

| Criterion | Status |
| --- | --- |
| Critical business logic has automated tests | Out of scope by project decision (no new tests; existing unit tests still pass) |
| No known data-loss defects | Met by design (explicit Room migration, tombstone deletes, transactional log upsert, DataStore defaults); upgrade runtime check left to user |
| No major navigation or lifecycle defects | Met by review (no navigation changes; lifecycle-aware collection and tickers); runtime check left to user |
| Release build installs and runs | Minified release APK and AAB build configuration verified; install/run check on a device left to user (requires local signing for distribution) |
| Backup and restore have been tested | Out of scope: Phase 8 sync/backup remains deferred |
| Performance is acceptable on low-end devices | Structural optimizations applied (duplicate top-bar header removed, month-cached tracker labels, hourly-only progress state updates, lifecycle-bound tickers, indexed queries, non-blocking startup scheduling); low-end device profiling left to user |
| App icon and splash screen prepared | Met (adaptive/monochrome vectors, legacy PNG launchers, pre-31 layer-list splash, Android 12+ splash attributes, light/night launch themes) |
| Duplicate top-bar titles removed | Met (top-level shell top app bar removed; bottom navigation already labels the selected tab; task editor keeps its own header) |
| Versioning and release signing configured | Met (`appVersionCode`/`appVersionName` in catalog; About version via `AppInfoProvider`; optional local keystore signing with example and gitignore rules) |
| ProGuard/R8 configured | Met (`optimization { enable = true }`, default optimize rules + project keep rules, mapping output verified) |
| Privacy policy prepared | Met (`docs/PRIVACY_POLICY.md`, honest permission and deferred-scope disclosure) |
| Play Store assets prepared | Met (listing copy EN/BN, shot list, `store/icon-512.png`, `store/feature-graphic.png`; device screenshots left to release owner) |
| Crash reporting decision | Met: intentionally omitted and documented as privacy-first; future addition requires policy/Data safety update |

## Phase 8 status and roadmap completion

Phases 1-7, 9 and 10 are complete. Phase 8 (Google Drive synchronization and
backup/restore) remains deferred by request; Settings keeps space for its
controls once added. Remaining follow-up work is release-owner activity rather
than new product scope:

1. Supply a release keystore locally and build the signed APK/AAB.
2. Run the device smoke-test and migration checklist in `docs/RELEASE.md`.
3. Capture Play Store screenshots using `docs/PLAY_STORE_LISTING.md`.
4. Host `docs/PRIVACY_POLICY.md` at a public HTTPS URL and complete the Play
   Console listing and Data safety forms.
5. If desired later, implement Phase 8 behind the existing `SyncRepository`
   contract and update the privacy policy and Data safety disclosure together.
