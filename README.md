# Tempo

Tempo is an offline-first personal day tracker for Android: daily tasks,
unfinished-task rollover, an hourly schedule, monthly habits and productivity
insights in one minimal app.

The project is built with Kotlin, Jetpack Compose, Material 3, MVVM and Clean
Architecture boundaries, with a modular Gradle setup designed to stay
maintainable and to remain ready for a future Kotlin Multiplatform migration.

## Status

**Phase 2 — Core domain and persistence: complete.**

The application still launches into a five-tab shell (Home, Tracker, Schedule,
Progress, Settings) with placeholder screens. The domain model, repository
contracts, use cases and Room/DataStore persistence are implemented and wired
through Hilt; feature screens consume them starting in Phase 3. See
[docs/IMPLEMENTATION_STATUS.md](docs/IMPLEMENTATION_STATUS.md).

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
| Sync (Phase 8) | Google Drive app data folder |
| SDK | minSdk 24, compileSdk/targetSdk 37 |

## Modules

```
app                         application shell, navigation host, Hilt graph
core/common                 dispatchers, time/id abstractions, TempoResult
core/model                  domain models
core/domain                 repository contracts, validators, use cases
core/database               Room database, entities, DAOs, converters
core/datastore              DataStore user preferences
core/designsystem           theme tokens and reusable components
core/ui                     shared presentation utilities and preview annotations
core/navigation             top-level destination contracts
core/testing                shared test rules and fakes
feature/home                Home dashboard
feature/task                task creation/editing
feature/tracker             monthly habit tracker
feature/schedule            hourly timetable
feature/progress            analytics
feature/settings            settings and sync controls
data                        repository implementations and mappers
platform/android            Android-only integrations (later phases)
build-logic                 Gradle convention plugins
```

Dependency rules and rationale are documented in
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Build and run

Requirements: JDK 17+, Android SDK Platform 37, and the Android SDK build
tools installed.

```powershell
# Windows
.\gradlew.bat :app:assembleDebug

# macOS / Linux
./gradlew :app:assembleDebug
```

Install the debug APK from `app/build/outputs/apk/debug/app-debug.apk`, or open
the project in Android Studio and run the `app` configuration.

Unit tests:

```powershell
.\gradlew.bat testDebugUnitTest
```

More commands and conventions are in [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md).

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Development guide](docs/DEVELOPMENT.md)
- [Database plan](docs/DATABASE.md)
- [Design system](docs/DESIGN_SYSTEM.md)
- [Implementation status](docs/IMPLEMENTATION_STATUS.md)
- [Product roadmap](docs/ROADMAP.md)

# tempo
