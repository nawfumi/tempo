Day Tracker — Revised Development Roadmap

Project: Day Tracker
Platform: Android first
Primary language: Kotlin
UI: Jetpack Compose + Material 3
Architecture: Modular MVVM + Clean Architecture principles
Database: Room (behind repository abstractions)
Synchronization: Google Drive App Data Folder
Development approach: Offline-first, feature-oriented, test-driven
Future expansion: Kotlin Multiplatform (KMP) + Compose Multiplatform (CMP)

---

1. Project Vision

1.1 Objective

Build a modern, minimal, offline-first personal day-management application that combines:

1. Daily task management.
2. Unfinished task tracking.
3. Hourly day scheduling.
4. Monthly habit tracking.
5. Personal productivity analytics.
6. Cross-device synchronization through Google Drive.

The application should make daily planning effortless without overwhelming users with excessive information, complicated navigation, or unnecessary interactions.

1.2 Core product principles

- Simplicity: Show the most relevant information first.
- Fast interaction: Common operations should require as few taps as possible.
- Offline-first: All primary features must work without internet.
- Modular: Features should be independently maintainable and extendable.
- Maintainable: Keep business logic independent of UI and platform-specific APIs.
- Scalable: New features should not require rewriting existing features.
- Private: User data should remain locally stored and synchronized only through the user's private storage.
- Consistent UX: Use Material 3 design principles with a restrained, modern visual language.
- Reliable: Never silently lose user data during editing, deletion, migration, or synchronization.

1.3 Target architecture

The initial application will use:

- Kotlin
- Jetpack Compose
- Material 3
- MVVM
- Repository pattern
- Use-case-based domain logic
- Room
- Kotlin Coroutines and Flow
- Hilt or another dependency injection solution
- WorkManager
- Google Sign-In / supported Google authentication
- Google Drive API

Future architecture:

- Kotlin Multiplatform for shared business logic.
- Compose Multiplatform for shared UI where appropriate.
- Platform-specific implementations for Android, iOS, desktop, and other supported targets.

Important: Do not introduce KMP or CMP dependencies into the initial Android project just for the sake of future compatibility. Instead, establish platform-independent boundaries from the beginning.

---

2. Product Scope and Feature Requirements

2.1 Main navigation

Use a single-activity architecture with five primary destinations:

1. Home
2. Tracker
3. Schedule
4. Progress
5. Settings

Navigation must be handled through Navigation Compose, with each feature owning its own screen and navigation-related implementation.

A floating action button should be available on Home and Schedule when contextually appropriate.

2.2 Home — Daily dashboard

Features

A. Unfinished tasks

- Display tasks from previous dates that remain incomplete.
- Display their original due dates.
- Allow users to complete, edit, delete, or reschedule them.
- Provide a convenient action to move an unfinished task to today.
- Avoid automatically duplicating tasks when moving them.

B. Today's tasks

- Display today's tasks.
- Sort by priority: High, Medium, Low.
- Provide a completion checkbox.
- Show priority through subtle visual indicators.
- Allow editing and deletion.
- Support tasks without an assigned hour.

C. Daily progress

- Display completed tasks versus total tasks.
- Show a progress bar.
- Update immediately after task changes.
- Handle days with zero tasks without division errors.

D. Task creation

Fields:

- Task title (required).
- Priority (Low, Medium, High).
- Date (default: today).
- Optional hour slot (06:00–23:00).

E. Task editing

- Edit title.
- Change priority.
- Change date.
- Change hour slot.
- Preserve task ID and creation metadata.

2.3 Monthly Tracker — Habit management

Features

- Display habits as rows.
- Display days of the selected month as columns.
- Support horizontal and vertical scrolling.
- Add and delete habits.
- Maintain daily habit logs.
- Display three states:
  - Blank: Not recorded.
  - Completed: ✓
  - Missed: ✗
- Cycle states when a cell is tapped.
- Allow switching between previous and next months.
- Preserve historical habit records when a habit is deleted.

UX requirements

- Make individual cells large enough to tap comfortably.
- Keep habit names visible when horizontally scrolling where feasible.
- Highlight the current date.
- Distinguish completed and missed states without relying on color alone.
- Avoid loading the entire historical dataset unnecessarily.

2.4 Schedule — Hourly timetable

Features

- Display hourly slots from 06:00 to 23:00.
- Display tasks assigned to each slot.
- Highlight the current hour.
- Display remaining time in the current hour.
- Update the countdown approximately every 30 seconds while the screen is active.
- Tap an empty slot to create a task for that time.
- Tap an occupied slot to inspect or manage its tasks.
- Allow editing and moving tasks between slots.
- Support multiple tasks in the same hour unless a future product decision changes this behavior.

Important

The schedule must derive its information from the same task repository as Home. Do not create a separate schedule database or duplicate task records.

2.5 Progress — Productivity analytics

Features

- Display remaining hours in the current day.
- Display daily task completion progress.
- Show completed tasks per day across a selected month.
- Provide bar and line chart visualization.
- Allow switching between months.
- Show completion percentages.
- Display weekly summaries.
- Identify the user's most productive and least productive days.
- Show completion patterns by scheduled hour.

Future analytics

- Habit completion percentages.
- Habit streaks.
- Weekly and monthly comparisons.
- Productivity trends.
- Task completion by priority.

Analytics should be calculated from stored data rather than maintaining redundant counters that can become inconsistent.

2.6 Settings

Initial features

- Theme selection.
- Sync now.
- Automatic synchronization toggle.
- Last synchronization time.
- Synchronization status.
- Manual backup export.
- Manual backup import.
- App information.

Future features

- Custom theme colors.
- Custom priority colors.
- Schedule start/end hours.
- Language selection.
- Optional prayer-time integration.
- Notification preferences.

---

3. Architecture and Module Structure

3.1 Architecture overview

Use feature-oriented modularization with MVVM and Clean Architecture principles.

The application should follow this dependency direction:

              APP MODULE
                  |
        ----------------------
        |         |          |
      HOME     TRACKER    SCHEDULE
        |         |          |
        ----------------------
                  |
               DOMAIN
                  |
               DATA
                  |
        ----------------------
        |                   |
   LOCAL STORAGE       SYNC PROVIDER
        |                   |
      ROOM             GOOGLE DRIVE

The diagram represents conceptual dependencies, not permission to create circular module dependencies.

Layer responsibilities

Presentation layer

- Compose screens.
- UI components.
- ViewModels.
- UI state.
- User events.
- Navigation integration.

Domain layer

- Business entities.
- Repository contracts.
- Use cases.
- Business validation.
- Core application rules.

Data layer

- Repository implementations.
- Database entities and DAOs.
- Data mapping.
- Data sources.
- Backup and synchronization implementation.

Platform layer

- Android-specific integrations.
- Notifications.
- WorkManager.
- Google authentication.
- Google Drive implementation.
- Android lifecycle and system APIs.

Business logic must never depend on Compose, Activity, Context, or Android-specific classes.

3.2 Recommended Gradle modules

Start with the following structure:

DayTracker/
│
├── app/
│
├── core/
│   ├── common/
│   ├── model/
│   ├── domain/
│   ├── database/
│   ├── datastore/
│   ├── designsystem/
│   ├── ui/
│   ├── navigation/
│   ├── testing/
│   └── sync/
│
├── feature/
│   ├── home/
│   ├── task/
│   ├── tracker/
│   ├── schedule/
│   ├── progress/
│   └── settings/
│
├── data/
│   ├── task/
│   ├── habit/
│   ├── schedule/
│   ├── analytics/
│   └── sync/
│
├── platform/
│   └── android/
│       ├── notifications/
│       ├── worker/
│       ├── auth/
│       └── drive/
│
├── build-logic/
│
├── gradle/
│   └── libs.versions.toml
│
└── docs/
    ├── ARCHITECTURE.md
    ├── DATABASE.md
    ├── SYNC.md
    ├── DESIGN_SYSTEM.md
    └── DEVELOPMENT.md

Module responsibilities

Module| Responsibility
":app"| Application entry point, dependency composition, navigation host
":core:common"| Common utilities, dispatchers, clock abstractions, shared result types
":core:model"| Shared domain models and enums
":core:domain"| Repository interfaces and use cases
":core:database"| Room database configuration and shared persistence contracts
":core:datastore"| User preferences and settings storage
":core:designsystem"| Material 3 theme, colors, typography, shapes
":core:ui"| Reusable UI components and shared presentation utilities
":core:navigation"| Navigation contracts and destination definitions
":core:testing"| Shared test utilities and fakes
":core:sync"| Platform-independent synchronization contracts and merge logic
":feature:home"| Home dashboard
":feature:task"| Task creation, editing and task-related presentation
":feature:tracker"| Monthly habit tracker
":feature:schedule"| Hourly timetable
":feature:progress"| Analytics and progress presentation
":feature:settings"| Settings and synchronization controls
":data:*"| Feature-specific repository implementations and data mapping
":platform:android:*"| Android-only integrations

Module dependency rules

1. Features may depend on ":core:domain", ":core:model", ":core:ui", and ":core:designsystem".
2. Features must not directly access Room DAOs.
3. Features must not depend on Google Drive APIs.
4. Domain must not depend on Data, Presentation, or Platform.
5. Data implementations may depend on Domain contracts.
6. Platform-specific implementations must be injected through interfaces.
7. ":app" is responsible for assembling the application graph.
8. Avoid dependencies between unrelated features.
9. Shared UI components must not contain feature-specific business logic.
10. Never create circular dependencies.

Implementation flexibility: The agent may initially combine closely related data implementations into fewer Gradle modules if that reduces unnecessary complexity. The architectural boundaries must still be maintained. Extract modules when independent development, build performance, or future platform sharing justifies it.

3.3 MVVM implementation pattern

Every feature should follow a consistent structure.

Example:

feature/home/
│
├── HomeScreen.kt
├── HomeViewModel.kt
├── HomeUiState.kt
├── HomeUiEvent.kt
├── HomeUiEffect.kt
│
└── components/
    ├── UnfinishedTaskSection.kt
    ├── DailyTaskSection.kt
    ├── TaskItem.kt
    └── DailyProgressCard.kt

ViewModel responsibilities

- Receive user events.
- Invoke domain use cases.
- Observe data using Flow.
- Expose immutable UI state.
- Handle loading, success, and error states.
- Coordinate screen-specific presentation logic.

UI state

Use a single immutable state object.

Example:

data class HomeUiState(
    val isLoading: Boolean = true,
    val unfinishedTasks: List<TaskUiModel> = emptyList(),
    val todayTasks: List<TaskUiModel> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val error: String? = null
) {
    val progress: Float
        get() = if (totalCount == 0) {
            0f
        } else {
            completedCount.toFloat() / totalCount
        }
}

UI events

Example:

sealed interface HomeUiEvent {
    data object AddTask : HomeUiEvent
    data class CompleteTask(val id: String) : HomeUiEvent
    data class DeleteTask(val id: String) : HomeUiEvent
    data class EditTask(val id: String) : HomeUiEvent
    data class OpenTask(val id: String) : HomeUiEvent
}

One-way data flow

User Interaction
       |
       v
Compose Screen
       |
       v
ViewModel Event
       |
       v
Use Case
       |
       v
Repository
       |
       v
Local Database
       |
       v
Flow / State Update
       |
       v
Compose Recomposition

Use:

- "StateFlow" for observable screen state.
- "SharedFlow" or an appropriately managed channel for one-time UI effects.
- "collectAsStateWithLifecycle()" for Android lifecycle-aware collection.
- Coroutines for asynchronous operations.

Do not put database queries, business rules, or synchronization algorithms directly inside composables or ViewModels.

---

4. Database and Data Model Design

4.1 Database principles

- Use UUIDs for stable record identifiers.
- Store timestamps consistently in UTC.
- Store task dates as local calendar dates.
- Store hour slots using a clear, documented time representation.
- Preserve historical records.
- Use database transactions for related changes.
- Support database migrations.
- Include synchronization metadata.
- Avoid storing values that can be reliably derived from other records.

For future multiplatform migration, isolate Room-specific entities, DAOs, and configuration from shared domain models.

4.2 Task model

Recommended conceptual model:

data class Task(
    val id: String,
    val title: String,
    val priority: TaskPriority,
    val scheduledDate: LocalDate,
    val hourSlot: Int?,
    val isCompleted: Boolean,
    val completedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
    val syncStatus: SyncStatus
)

Priority:

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH
}

Validation:

- Title cannot be blank.
- Hour slot must be within the configured schedule range.
- Completion must be reversible.
- Editing a task must preserve its ID.
- Deletion must be represented by a tombstone for synchronization.

4.3 Habit model

data class Habit(
    val id: String,
    val name: String,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?
)

4.4 Habit log model

data class HabitLog(
    val id: String,
    val habitId: String,
    val date: LocalDate,
    val status: HabitStatus,
    val updatedAt: Instant
)

enum class HabitStatus {
    NONE,
    COMPLETED,
    MISSED
}

Use a unique database constraint on "(habitId, date)" to prevent duplicate daily logs.

Deleting a habit must not silently destroy its historical logs.

4.5 Additional future-ready models

Do not implement all these immediately, but keep the schema extensible:

- "RecurringTask"
- "Reminder"
- "TaskRecurrence"
- "UserPreferences"
- "SyncMetadata"
- "BackupMetadata"

Avoid speculative database fields that have no current use.

4.6 Database migration policy

Every schema change must include:

1. Updated database version.
2. Explicit migration.
3. Migration tests.
4. Validation that existing user data survives.
5. No destructive migration in production unless explicitly authorized and safely backed up.

---

5. Material 3 Design System and UX

5.1 Design direction

Use a modern, minimal, productivity-focused interface.

The design should feel lightweight rather than like a complicated project-management dashboard.

Visual characteristics:

- Clean surfaces.
- Soft neutral backgrounds.
- Rounded but restrained cards.
- Clear typography hierarchy.
- Consistent spacing.
- Subtle shadows or tonal elevation.
- Minimal borders.
- Meaningful iconography.
- Short and understandable labels.
- Smooth but restrained animations.

5.2 Material 3 foundation

Create the design system before implementing individual feature screens.

Centralize:

- Color tokens.
- Typography.
- Shapes.
- Spacing.
- Elevation.
- Component styles.
- Light and dark color schemes.

Suggested design files:

core/designsystem/
└── src/main/
    └── kotlin/
        └── theme/
            ├── Color.kt
            ├── ColorScheme.kt
            ├── Type.kt
            ├── Shape.kt
            ├── Spacing.kt
            └── DayTrackerTheme.kt

5.3 Semantic priority colors

Use semantic colors instead of hardcoding colors in individual screens.

Priority| Suggested visual
High| Soft green
Medium| Soft amber/yellow
Low| Soft cyan/blue
Overdue| Muted red
Completed| Green indicator
Current time| Soft highlighted surface

Priority must also be represented by text or an icon, not color alone.

5.4 UX guidelines

The agent must follow these rules:

1. Common task operations should require minimal interaction.
2. Avoid unnecessary confirmation dialogs.
3. Use undo for reversible destructive operations where possible.
4. Provide confirmation for irreversible operations.
5. Never block the entire screen for a small operation.
6. Use skeleton/loading indicators only where useful.
7. Every screen needs an appropriate empty state.
8. Show actionable error messages.
9. Preserve scroll position when navigating back.
10. Use accessible touch targets, contrast, and content descriptions.
11. Support system font scaling.
12. Avoid excessive animations.
13. Use adaptive layouts where appropriate.

5.5 Screen-specific UX

Home

- Unfinished tasks should be visible but not overpower today's tasks.
- Today's tasks should be the visual focus.
- Progress should be visible without scrolling excessively.

Tracker

- Optimize for repeated daily tapping.
- Avoid tiny habit cells.
- Support months with different numbers of days.

Schedule

- Current hour should be immediately recognizable.
- Empty slots should provide a clear add-task action.

Progress

- Charts must have readable labels and useful summaries.
- Avoid presenting analytics without explaining what they represent.

Settings

- Group related settings.
- Make synchronization status understandable.
- Clearly communicate whether local data is safe when synchronization fails.

---

6. Development Roadmap — Agent Execution Plan

The development agent must follow these phases sequentially.

Each phase should produce working code, documentation, and tests before moving to the next phase.

Phase 0 — Repository Audit and Project Foundation

Objective: Understand the existing implementation before changing anything.

Step 1: Inspect the repository

- Inspect all existing source files.
- Review the current Gradle configuration.
- Review dependencies and plugin versions.
- Inspect existing screens.
- Inspect the Room database and entities.
- Inspect synchronization implementation.
- Identify incomplete features.
- Identify existing bugs and architectural problems.
- Identify duplicated business logic.

Step 2: Establish a baseline

- Build the current project.
- Run existing tests.
- Record current build failures.
- Document existing functionality.
- Identify which roadmap features are already implemented and which are only partially implemented.

Do not assume the original Phase 1 is production-ready simply because it is marked as built.

Step 3: Create documentation

Create:

- "README.md"
- "docs/ARCHITECTURE.md"
- "docs/DEVELOPMENT.md"
- "docs/DATABASE.md"
- "docs/DESIGN_SYSTEM.md"
- "docs/IMPLEMENTATION_STATUS.md"

Step 4: Establish project conventions

- Kotlin coding conventions.
- Package naming.
- Naming conventions.
- Dependency management.
- Git commit conventions.
- Test organization.
- Module dependency rules.

Acceptance criteria

- Existing functionality has been audited.
- Current build status is documented.
- No existing user data is modified or discarded.
- Architecture decisions are documented.
- A clear implementation backlog exists.

---

Phase 1 — Modular Architecture and Design System

Objective: Establish a stable foundation before adding features.

Step 1: Configure Gradle

- Introduce a version catalog.
- Centralize dependency versions.
- Configure Kotlin and Compose plugins.
- Establish module-specific build configurations.
- Introduce convention plugins only where they reduce duplication.

Step 2: Establish modules

Create the initial modules:

- ":app"
- ":core:common"
- ":core:model"
- ":core:domain"
- ":core:designsystem"
- ":core:ui"
- ":core:navigation"
- ":core:testing"
- ":core:database"
- ":core:datastore"
- ":feature:home"
- ":feature:task"
- ":feature:tracker"
- ":feature:schedule"
- ":feature:progress"
- ":feature:settings"
- ":data"
- ":platform:android"

Further split ":data" and ":platform:android" into independent modules when justified by their responsibilities.

Step 3: Implement dependency injection

- Select and configure Hilt for the Android application.
- Define repository bindings.
- Separate interface declarations from implementations.
- Avoid service locators and global mutable state.

Keep Android DI configuration at the application/platform boundary so a different DI implementation can be used by future multiplatform targets.

Step 4: Build Material 3 design system

Implement:

- Light theme.
- Dark theme foundation.
- Semantic colors.
- Typography.
- Shapes.
- Spacing.
- Reusable buttons.
- Reusable cards.
- Reusable dialogs.
- Loading components.
- Empty-state components.
- Error components.

Step 5: Establish navigation

Implement the five main navigation destinations.

Ensure:

- Navigation state restoration.
- Correct back navigation.
- Independent feature navigation contracts.
- Consistent bottom navigation.
- No business logic inside the navigation host.

Acceptance criteria

- All modules compile.
- Dependency boundaries are respected.
- App launches successfully.
- Navigation works.
- Design system is reusable.
- Light and dark themes render correctly.
- A new feature can be added without modifying unrelated feature implementations.

---

Phase 2 — Core Domain and Persistence

Objective: Build the data foundation and business rules.

Step 1: Define domain models

Implement:

- Task.
- Habit.
- HabitLog.
- TaskPriority.
- HabitStatus.
- SyncStatus.

Use platform-independent types for business logic wherever practical.

Step 2: Define repository contracts

Example:

interface TaskRepository {
    fun observeTasks(date: LocalDate): Flow<List<Task>>

    fun observeUnfinishedTasks(
        before: LocalDate
    ): Flow<List<Task>>

    suspend fun getTask(id: String): Task?

    suspend fun addTask(task: Task)

    suspend fun updateTask(task: Task)

    suspend fun deleteTask(id: String)

    suspend fun completeTask(id: String)
}

Similarly create:

- "HabitRepository"
- "HabitLogRepository"
- "PreferencesRepository"
- "SyncRepository"

Step 3: Implement use cases

Task use cases:

- "AddTaskUseCase"
- "UpdateTaskUseCase"
- "DeleteTaskUseCase"
- "CompleteTaskUseCase"
- "ObserveDailyTasksUseCase"
- "ObserveUnfinishedTasksUseCase"
- "MoveTaskUseCase"
- "GetTaskUseCase"

Habit use cases:

- "AddHabitUseCase"
- "DeleteHabitUseCase"
- "ObserveHabitsUseCase"
- "UpdateHabitStatusUseCase"
- "ObserveMonthlyHabitLogsUseCase"

Analytics use cases:

- "GetDailyProgressUseCase"
- "GetMonthlyProgressUseCase"
- "GetWeeklySummaryUseCase"

Step 4: Implement Room

- Create entities.
- Create DAOs.
- Configure database.
- Implement repository implementations.
- Add type converters where required.
- Add indexes.
- Add unique constraints.
- Add migration framework.

Step 5: Implement local preferences

Use DataStore for:

- Theme.
- Auto-sync preference.
- Schedule configuration.
- Notification preferences.
- Other lightweight user settings.

Step 6: Test persistence

Test:

- Task creation.
- Task updates.
- Task completion.
- Task deletion.
- Habit creation.
- Habit status updates.
- Date-based queries.
- Duplicate habit-log prevention.
- Historical data preservation.

Acceptance criteria

- All CRUD operations work.
- Data survives app restarts.
- Repository interfaces are independent of Room.
- Domain models do not expose database entities.
- Database tests pass.
- Existing data is preserved through migrations.

---

Phase 3 — Task Management and Home

Objective: Deliver a complete and reliable daily task workflow.

Step 1: Task creation

Implement:

- Task title input.
- Priority selection.
- Date selection.
- Optional hour selection.
- Validation.
- Save and cancel actions.

Step 2: Task editing

Implement:

- Edit task title.
- Change priority.
- Change date.
- Change scheduled hour.
- Preserve metadata.

Step 3: Task completion

- Toggle completion.
- Store completion timestamp.
- Support uncompleting.
- Update progress automatically.

Step 4: Task deletion

- Implement deletion with tombstone metadata.
- Provide an undo mechanism.
- Ensure deleted records do not reappear after sync.

Step 5: Unfinished task handling

- Query incomplete tasks from earlier dates.
- Display original dates.
- Allow rescheduling.
- Support moving tasks to today.
- Avoid duplicate task creation.

Step 6: Home ViewModel and UI

Implement:

- "HomeViewModel"
- "HomeUiState"
- "HomeUiEvent"
- "HomeUiEffect"
- Home composables.

Acceptance criteria

- Task creation and editing work.
- Previous unfinished tasks appear correctly.
- Priority sorting is correct.
- Completion updates the UI immediately.
- Progress percentage is accurate.
- Empty states work.
- The entire workflow works offline.

---

Phase 4 — Monthly Habit Tracker

Objective: Implement a reliable, efficient habit-tracking experience.

Step 1: Habit management

- Add habit.
- Rename habit.
- Delete habit.
- Preserve historical logs.

Step 2: Monthly data handling

- Calculate month length.
- Handle leap years.
- Load only relevant monthly records.
- Support month switching.
- Handle historical months.

Step 3: Habit status interaction

Implement the cycle:

Blank → Completed → Missed → Blank

Each update must persist immediately.

Step 4: Tracker UI

Implement:

- Horizontal scrolling for dates.
- Vertical scrolling for habits.
- Current-day highlight.
- Month navigation.
- Add habit action.
- Empty state.
- Accessible cell interactions.

Step 5: Performance

- Avoid unnecessary recomposition of the entire tracker.
- Use stable keys.
- Optimize large habit lists.
- Observe only relevant data where practical.

Acceptance criteria

- All three states work.
- Month switching works.
- Historical records remain intact.
- Multiple habits can be tracked independently.
- UI remains responsive with a large number of habits.

---

Phase 5 — Hourly Schedule

Objective: Build an interactive daily timetable.

Step 1: Schedule data

Use TaskRepository as the single source of truth.

Implement queries for tasks grouped by hour.

Step 2: Schedule ViewModel

Expose:

- Selected date.
- Hourly task groups.
- Current hour.
- Remaining time.
- Loading/error state.

Step 3: Timer handling

- Implement a lifecycle-aware time observation mechanism.
- Update remaining time every 30 seconds while active.
- Stop unnecessary updates when the screen is not visible.
- Handle midnight and time-zone changes.

Step 4: Schedule UI

- Hourly slots.
- Current-hour highlight.
- Task cards.
- Empty slots.
- Add-task action.
- Edit/move task actions.

Step 5: Schedule interaction

- Tap empty slot to create task with the selected hour.
- Tap task to edit.
- Move task between hours.
- Support multiple tasks per slot.

Acceptance criteria

- All 18 hourly slots are displayed.
- Current-hour highlight is accurate.
- Countdown is accurate.
- Changes are reflected in Home.
- No duplicate schedule-specific task records exist.
- Time updates do not waste resources in the background.

---

Phase 6 — Progress and Analytics

Objective: Provide useful insights without compromising performance.

Step 1: Define analytics rules

Document precisely what constitutes:

- Total tasks.
- Completed tasks.
- Completion percentage.
- Daily productivity.
- Weekly productivity.
- Habit completion.
- Best and worst days.

Decide how deleted tasks and tasks moved between dates affect historical analytics.

Step 2: Implement analytics use cases

- Daily completion.
- Monthly completion.
- Weekly summaries.
- Hour-based completion statistics.
- Habit completion percentage.

Step 3: Implement charts

- Monthly bar chart.
- Completion trend line.
- Day labels.
- Month navigation.
- Accessible descriptions.
- No-data states.

Step 4: Optimize

- Aggregate data in the repository/database where appropriate.
- Avoid querying every historical record on each recomposition.
- Cache only when there is a demonstrated performance benefit.

Acceptance criteria

- Analytics match underlying records.
- Past months can be viewed.
- Empty months are handled.
- Charts display accurate labels.
- Large datasets do not cause noticeable UI lag.

---

Phase 7 — Reminders and Recurring Tasks

Objective: Add convenience features while keeping the core application reliable.

Step 1: Notification architecture

Create a platform-independent reminder model and scheduling contract.

Android implementation:

- WorkManager for deferrable background work.
- AlarmManager where exact timing is genuinely required and permitted.
- Notification channels.
- Runtime notification permission handling.

Step 2: Task reminders

- Schedule reminders for tasks with assigned hours.
- Allow reminder configuration.
- Reschedule after task edits.
- Cancel after completion or deletion.

Step 3: Habit reminders

- Optional reminders per habit.
- User-configurable time.
- Enable/disable reminders.

Step 4: Recurring tasks

Support:

- Daily.
- Weekly.
- Selected weekdays.

Use a recurrence definition rather than generating unlimited future task records.

Step 5: Rollover

- Move unfinished tasks to today.
- Provide a preview.
- Avoid duplicate operations.
- Preserve the original task identity or maintain an explicit history model.

Step 6: Home screen widget

- Today's task summary.
- Quick completion action where supported.
- Refresh after task changes.
- Respect widget update and background execution limits.

Acceptance criteria

- Notifications work within Android platform restrictions.
- Editing tasks updates reminders.
- Recurring tasks do not create duplicates.
- Rollover does not lose original task information.
- All new features remain optional.

---

Phase 8 — Google Drive Synchronization and Backup

Objective: Provide reliable multi-device synchronization without sacrificing local-first functionality.

This phase should receive special attention because synchronization is a data-integrity feature, not merely an upload/download feature.

Step 1: Define synchronization contracts

Create platform-independent interfaces:

interface SyncRepository {
    suspend fun sync(): SyncResult
    suspend fun getSyncStatus(): SyncStatus
}

interface RemoteStorageDataSource {
    suspend fun download(): RemoteBackup?
    suspend fun upload(backup: RemoteBackup)
}

interface BackupSerializer {
    fun serialize(data: SyncSnapshot): ByteArray
    fun deserialize(data: ByteArray): SyncSnapshot
}

The actual API may be adjusted, but these responsibilities must remain separated.

Step 2: Define backup format

Use a versioned format.

Example:

{
  "schemaVersion": 1,
  "lastModified": "2026-12-04T10:00:00Z",
  "tasks": [],
  "habits": [],
  "habitLogs": [],
  "metadata": {}
}

Requirements:

- Schema version.
- Stable record IDs.
- Updated timestamps.
- Deletion markers.
- Validation before importing.
- Safe handling of malformed files.

Step 3: Implement conflict resolution

The original roadmap proposes newest-edit-wins synchronization.

Retain that as the initial strategy, but implement it explicitly and test it.

Rules:

1. Compare records using stable IDs.
2. Compare their update timestamps.
3. Select the newer valid version.
4. Preserve tombstones.
5. Avoid resurrecting deleted records.
6. Resolve equal timestamps deterministically.
7. Never replace the entire local database with an unvalidated remote backup.

Important limitation: Last-write-wins is a simple conflict strategy, not a complete distributed database solution. Device clock differences can cause incorrect conflict outcomes. Consider adding a logical revision or server-side version mechanism if synchronization becomes more complex.

Step 4: Implement Google authentication

- Configure Google Cloud project.
- Configure OAuth consent and scopes.
- Configure Android package identity.
- Configure signing fingerprints for debug and release.
- Test account selection.
- Handle sign-out and permission revocation.

Use the minimum necessary Drive access, preferably the app-specific "appDataFolder" scope.

Step 5: Implement Google Drive storage

- Create or locate the private application folder.
- Upload versioned backup.
- Download backup.
- Handle expired credentials.
- Handle unavailable internet.
- Handle API errors.
- Avoid duplicate remote backup files.

Step 6: Implement synchronization orchestration

Recommended flow:

User or Worker triggers sync
          |
          v
Check network and authentication
          |
          v
Download remote backup
          |
          v
Validate backup
          |
          v
Read local snapshot
          |
          v
Merge records
          |
          v
Commit merged local data
          |
          v
Upload merged backup
          |
          v
Update sync metadata

Use appropriate transactional behavior and preserve recovery data if a sync operation fails midway.

Step 7: Automatic synchronization

- Sync on app open if enabled.
- Sync after relevant changes using debounced scheduling.
- Use WorkManager for reliable deferred synchronization.
- Provide manual sync.
- Avoid launching multiple simultaneous sync operations.
- Track last successful synchronization.

Step 8: Conflict and status UI

Display:

- Last successful sync.
- Sync in progress.
- Sync completed.
- Authentication required.
- Network unavailable.
- Sync failed.
- Recovery required.

Step 9: Backup and restore

Implement:

- Export backup file.
- Import backup file.
- Validate backup schema.
- Preview restore where appropriate.
- Create a recovery backup before destructive restore.
- Never silently overwrite local user data.

Acceptance criteria

- Local functionality remains available when offline.
- Sync works across two independently installed devices.
- Simultaneous edits are resolved deterministically.
- Deletions propagate.
- Interrupted sync does not corrupt local data.
- Authentication failures are recoverable.
- Backup import/export works independently of Google Drive.

---

Phase 9 — Personalization

Objective: Make the application adaptable without introducing unnecessary complexity.

Step 1: Theme support

- Light.
- Dark.
- System default.

Step 2: Customization

- Custom priority colors.
- Theme presets.
- Optional accent color.
- User-configurable schedule hours.

Step 3: Localization

- Externalize all user-facing strings.
- Support English first.
- Add Bangla.
- Use locale-aware date and time formatting.
- Avoid hardcoded date formats.

Step 4: Prayer-time integration (optional)

- Location permission only when needed.
- Clear explanation of location usage.
- Configurable calculation method.
- Local caching.
- Graceful offline behavior.

Acceptance criteria

- Theme preference survives restarts.
- Localization does not break layouts.
- Date and time formatting respects locale.
- Optional features do not interfere with core workflows.

---

Phase 10 — Testing, Optimization and Release

Objective: Ensure the application is dependable on real devices.

Step 1: Unit tests

Test:

- Use cases.
- Business rules.
- Validation.
- Task priority sorting.
- Habit status transitions.
- Date calculations.
- Analytics.
- Synchronization merging.
- Recurrence calculations.

Step 2: Database tests

Test:

- CRUD.
- Constraints.
- Transactions.
- Migrations.
- Historical data.
- Deletion markers.

Step 3: ViewModel tests

Test:

- Initial UI state.
- State updates.
- User events.
- Loading state.
- Error state.
- Empty state.

Step 4: Compose UI tests

Test:

- Navigation.
- Task creation.
- Task editing.
- Completion.
- Habit status changes.
- Month switching.
- Schedule interaction.
- Settings.

Step 5: Integration tests

Test:

- Repository/database integration.
- Google authentication.
- Drive upload/download.
- Multi-device merge scenarios.
- Backup recovery.

Step 6: Performance

Test on:

- Low-end Android devices.
- Small screens.
- Large screens.
- Large historical datasets.
- Slow storage.
- Poor network connections.

Step 7: Release preparation

- App icon.
- Splash screen.
- Versioning.
- Release signing.
- ProGuard/R8 configuration.
- Privacy policy.
- Play Store assets.
- Crash reporting, if desired and privacy-compatible.

Acceptance criteria

- Critical business logic has automated tests.
- No known data-loss defects.
- No major navigation or lifecycle defects.
- Release build installs and runs.
- Backup and restore have been tested.
- Performance is acceptable on low-end devices.

---

7. Future Expansion — KMP and CMP

Objective: Enable future platform expansion without rewriting the entire application.

This is an architectural preparation phase, not a requirement to implement multiple platforms in the first release.

7.1 What should become shared

Potential shared modules:

shared/
├── common/
├── model/
├── domain/
├── data/
├── sync/
├── analytics/
└── designsystem/

Candidates for sharing:

- Domain models.
- Use cases.
- Business validation.
- Task management rules.
- Habit tracking rules.
- Analytics calculations.
- Synchronization merge logic.
- Serialization.
- Repository contracts.
- Selected Compose UI components.

7.2 What should remain platform-specific

Responsibility| Android| iOS
Database| Room or compatible implementation| SQLite/compatible implementation
Notifications| Android notification APIs| Apple notification APIs
Background jobs| WorkManager| BackgroundTasks
Authentication| Android Google authentication| Appropriate iOS authentication
Drive API| Android-compatible implementation| iOS-compatible implementation
App lifecycle| Android lifecycle| iOS lifecycle

The shared domain layer must not know which platform is executing it.

7.3 CMP migration strategy

When the need for additional platforms becomes real:

1. Introduce Kotlin Multiplatform gradually.
2. Move "common", "model", and "domain" into shared source sets.
3. Move synchronization merge logic into shared code.
4. Introduce a multiplatform database implementation or compatible Room KMP setup.
5. Evaluate shared Compose UI components.
6. Keep platform-specific services behind interfaces.
7. Add iOS-specific authentication and notification implementations.
8. Reuse the shared feature logic.
9. Validate Android behavior after every migration step.

Do not rewrite all screens or database infrastructure simultaneously.

7.4 Avoid premature multiplatform abstractions

The following are not necessary in the initial release:

- A custom cross-platform UI framework.
- Multiple database implementations.
- Platform-specific dependency injection frameworks.
- Complex service abstractions without actual use cases.
- Duplicate Android and shared implementations.

Prepare boundaries now; introduce cross-platform implementations when required.

---

8. Engineering Standards for the AI Development Agent

These rules are mandatory throughout the project.

8.1 Development workflow

For every task:

1. Read the relevant architecture documentation.
2. Inspect the existing implementation.
3. Identify affected modules.
4. Explain the planned changes.
5. Implement the smallest complete solution.
6. Write or update tests.
7. Run relevant tests.
8. Run a Gradle build.
9. Fix regressions.
10. Update documentation.
11. Update implementation status.
12. Report completion and remaining limitations.

Do not implement several unrelated features in one large change.

8.2 Rules against bad architecture

The agent must never:

- Put business logic inside Composables.
- Access DAOs directly from ViewModels.
- Put Google Drive API calls inside feature modules.
- Use Android Context in domain models or use cases.
- Create global mutable state for application data.
- Duplicate task data for different screens.
- Hardcode theme colors throughout the project.
- Ignore database migration requirements.
- Swallow exceptions silently.
- Perform blocking database/network operations on the main thread.
- Use destructive database migrations in production.
- Introduce dependencies without a clear reason.
- Rewrite working modules unnecessarily.

8.3 Dependency management

- Use a centralized version catalog.
- Pin dependency versions.
- Avoid unnecessary libraries.
- Check compatibility before upgrading Kotlin, Compose, AGP, or other foundational dependencies.
- Avoid adding experimental APIs without documenting the reason.
- Keep dependency injection and platform-specific libraries out of shared business logic.

8.4 Code quality

- Prefer immutable models.
- Prefer small, focused functions.
- Use meaningful names.
- Keep files reasonably sized.
- Separate UI state from domain models.
- Use structured concurrency.
- Handle cancellation correctly.
- Provide explicit error handling.
- Use stable keys in lazy lists.
- Add KDoc to non-obvious public APIs.

8.5 Git workflow

Recommended commit pattern:

feat(home): implement daily task dashboard
feat(task): add task editing
feat(tracker): implement monthly habit grid
fix(sync): prevent deleted tasks from reappearing
refactor(domain): separate task business rules
test(database): add migration tests
docs: update architecture roadmap

Each logical feature should be independently reviewable.

---

9. Agent Milestone Tracking

The agent must maintain:

"docs/IMPLEMENTATION_STATUS.md"

Example:

Milestone| Status| Evidence
Repository audit| Pending| Audit report
Module foundation| Pending| Successful Gradle build
Material 3 design system| Pending| Theme preview/screenshots
Domain layer| Pending| Unit tests
Local database| Pending| Database tests
Home| Pending| UI and ViewModel tests
Habit tracker| Pending| Interaction tests
Schedule| Pending| Timer and UI tests
Analytics| Pending| Calculation tests
Reminders| Pending| Notification tests
Google Drive sync| Pending| Integration tests
Personalization| Pending| UI tests
Release| Pending| Signed release build
KMP/CMP preparation| Pending| Architecture review

Allowed status values:

- Pending
- In Progress
- Blocked
- Completed
- Needs Review

A milestone must not be marked Completed simply because its code was generated. Its acceptance criteria must be satisfied.

---

10. Recommended Implementation Priority

The recommended development order is:

Priority| Phase| Reason
P0| Repository audit| Prevent breaking existing functionality
P0| Architecture and design system| Establish maintainable foundations
P0| Domain and database| Establish reliable data management
P1| Home and task management| Core daily workflow
P1| Habit tracker| Core product functionality
P1| Schedule| Core product functionality
P1| Progress| Completes the core experience
P2| Reliable synchronization| Cross-device reliability
P2| Reminders and recurring tasks| Convenience
P3| Personalization| Customization
P3| Release quality| Production readiness
P4| KMP/CMP| Additional platform support

Recommended MVP: Complete Phases 0–6, then implement reliable backup and synchronization before considering the first stable public release.

Reminders, advanced insights, and extensive personalization can follow after the core application is stable.

---

11. Definition of Done

A feature is complete only when:

- [ ] Its responsibilities are properly separated.
- [ ] Its ViewModel exposes a predictable UI state.
- [ ] Its business logic is in the domain layer.
- [ ] Its data access uses repository abstractions.
- [ ] Loading, empty, success, and error states are handled.
- [ ] Relevant unit tests pass.
- [ ] Relevant integration/UI tests pass.
- [ ] It works offline where applicable.
- [ ] It follows the Material 3 design system.
- [ ] It works with appropriate screen sizes and font scaling.
- [ ] It does not break existing features.
- [ ] Documentation is updated.
- [ ] The implementation status is updated.

---

12. Final Instruction to the Development Agent

Build Day Tracker as a production-quality, modular Android application using Kotlin, Jetpack Compose, Material 3, MVVM, and Clean Architecture principles.

Work incrementally, starting with an audit of the existing repository. Preserve existing functionality and user data. Establish a consistent architecture and design system before implementing or refactoring individual features.

Prioritize usability, performance, offline reliability, maintainability, and data integrity over unnecessary abstraction.

The application must have a single source of truth for tasks, habits, and their records. Home, Tracker, Schedule, and Progress must observe the same underlying data rather than maintaining independent copies.

Keep platform-dependent integrations isolated. Design domain logic and synchronization algorithms so that they can eventually be moved into Kotlin Multiplatform shared code.

Do not implement all phases at once. Complete one milestone, validate its acceptance criteria, update the documentation, and then proceed to the next milestone.

When a requirement is ambiguous, document the ambiguity and make the smallest reasonable decision. Do not silently introduce major product changes.

The final objective is not simply to make the app work. It is to build a simple, elegant, reliable productivity application whose architecture can accommodate years of future development without requiring a complete rewrite.