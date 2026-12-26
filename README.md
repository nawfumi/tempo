# Tempo

Tempo is an offline-first personal day tracker for Android: daily tasks,
unfinished-task rollover, an hourly schedule, monthly habits and productivity
insights in one minimal app.

The project is built with Kotlin, Jetpack Compose, Material 3, MVVM and Clean
Architecture boundaries, with a modular Gradle setup designed to stay
maintainable and to remain ready for a future Kotlin Multiplatform migration.

## Status

**Phase 10 - Testing, optimization and release preparation: complete.**
Phases 1-7, 9 and 10 are implemented. Phase 8 (Google Drive synchronization and
backup/restore) remains deferred by request; Settings leaves room for its
controls. The Phase 10 roadmap test steps are skipped by the project's
no-new-tests decision; see
[docs/IMPLEMENTATION_STATUS.md](docs/IMPLEMENTATION_STATUS.md).

Implemented features:

- **Home**: today's tasks sorted by priority, daily progress, unfinished tasks
  from earlier days with rollover preview, and optional prayer times.
- **Tasks**: create, edit, complete/reopen, delete with undo, and reschedule.
- **Tracker**: monthly habit grid with completed/missed/blank states, multiple
  habits and preserved history.
- **Schedule**: hourly slots within configurable hours, current-hour highlight,
  countdown, anytime tasks and inline add/move actions.
- **Progress**: today, weekly and monthly summaries, completion charts, hourly
  patterns and habit completion.
- **Reliability**: optional reminders, recurring tasks (daily, weekly or
  selected weekdays), rollover with original-date history and a home-screen
  widget.
- **Personalization**: light/dark/system themes, five presets, optional accent
  and priority colors, dynamic color on Android 12+, configurable schedule
  hours, English and Bangla localization, and optional offline prayer times.
- **Release**: custom adaptive/monochrome icon, splash screen, version catalog
  versioning, optional release signing, R8 shrinking/resource optimization,
  privacy policy, Play Store listing copy and generated store graphics.

## Tech stack

| Area | Choice |
| --- | --- |
| Language | Kotlin 2.2.10 |
| Build | Gradle 9.4.1, AGP 9.2.1 (built-in Kotlin), version catalog |
| UI | Jetpack Compose (BOM 2026.02.01), Material 3 |
| Architecture | MVVM + Clean Architecture boundaries, feature modules |
| DI | Hilt 2.61 + KSP 2.3.15 |
| Async | Coroutines / Flow |
| Dates | kotlinx-datetime 0.6.2 |
| Persistence | Room 2.8.5 + DataStore 1.3.0 |
| Background | WorkManager 2.12.0 + AlarmManager reminders |
| Sync (Phase 8, deferred) | Google Drive app data folder |
| SDK | minSdk 24, compileSdk/targetSdk 37 |

## Modules

```
app                         application shell, navigation host, Hilt graph
core/common                 dispatchers, time/id abstractions, TempoResult
core/model                  domain models
core/domain                 repository contracts, validators, use cases
core/database               Room database, entities, DAOs, converters
core/datastore              DataStore user preferences
core/designsystem           theme tokens, presets and reusable components
core/ui                     shared presentation utilities and formatting
core/navigation             top-level destination contracts
core/testing                shared test rules and fakes
feature/home                Home dashboard and optional prayer card
feature/task                task creation/editing
feature/tracker             monthly habit tracker
feature/schedule            hourly timetable
feature/progress            analytics and charts
feature/settings            appearance, schedule, notifications, prayer, About
data                        repository implementations and mappers
platform/android            Android integrations: reminders, WorkManager,
                            widget and approximate location for prayer times
build-logic                 Gradle convention plugins
```

Dependency rules and rationale are documented in
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Build and run

Requirements: JDK 17+, Android SDK Platform 37, and the Android SDK build
tools installed.

```powershell
# Windows - debug APK
.\gradlew.bat :app:assembleDebug

# macOS / Linux
./gradlew :app:assembleDebug
```

Install the debug APK from `app/build/outputs/apk/debug/app-debug.apk`, or open
the project in Android Studio and run the `app` configuration.

Full build (all modules, lint and existing unit tests):

```powershell
.\gradlew.bat build
```

Release builds:

```powershell
.\gradlew.bat :app:assembleRelease
.\gradlew.bat :app:bundleRelease
```

Release builds are minified with R8 and shrink resources. Signing is read from
a gitignored `keystore.properties` in the repository root (copy
`keystore.properties.example`); without it, the release APK stays unsigned and
the build still succeeds for local inspection. The release version is defined
in `gradle/libs.versions.toml` (`appVersionCode` / `appVersionName`). See
[docs/RELEASE.md](docs/RELEASE.md) for signing, verification and Play Store
steps.

Existing unit tests (no new tests are added by project decision):

```powershell
.\gradlew.bat testDebugUnitTest
```

More commands and conventions are in [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md).

## Privacy and release

- [Privacy policy](docs/PRIVACY_POLICY.md)
- [Release guide](docs/RELEASE.md)
- [Play Store listing copy](docs/PLAY_STORE_LISTING.md)
- Store graphics: `store/icon-512.png`, `store/feature-graphic.png`

Tempo has no account, ads, analytics, crash reporting or `INTERNET`
permission in this version. All user data stays on the device; optional
prayer times use an approximate location only on-device.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Development guide](docs/DEVELOPMENT.md)
- [Database plan](docs/DATABASE.md)
- [Design system](docs/DESIGN_SYSTEM.md)
- [Implementation status](docs/IMPLEMENTATION_STATUS.md)
- [Product roadmap](docs/ROADMAP.md)
