# Development guide

## Prerequisites

| Tool | Version |
| --- | --- |
| JDK | 17 or newer (AGP 9 requires 17) |
| Android Studio | Version compatible with AGP 9.2.x |
| Android SDK Platform | 37 |
| Android SDK Build-Tools | 37.0.0 (or the version bundled with Studio) |
| Gradle | Wrapper 9.4.1 (do not install separately) |

`local.properties` must point at the SDK (`sdk.dir=...`). It is not committed.

## Common commands

```powershell
# Build the debug APK (all app dependencies)
.\gradlew.bat :app:assembleDebug

# Compile every module, run lint and any existing tests
.\gradlew.bat build

# Run the existing JVM unit tests (no new tests are added)
.\gradlew.bat testDebugUnitTest

# Run existing tests for one module
.\gradlew.bat :core:common:testDebugUnitTest

# Static analysis
.\gradlew.bat lintDebug

# Minified release APK (signed when keystore.properties exists)
.\gradlew.bat :app:assembleRelease

# Play Store App Bundle (signed when keystore.properties exists)
.\gradlew.bat :app:bundleRelease

# Clean
.\gradlew.bat clean
```

Release signing, R8 mapping output, versioning and the Play Store checklist are
documented in [RELEASE.md](RELEASE.md).

On macOS/Linux use `./gradlew` instead of `.\gradlew.bat`.

The Gradle configuration cache is enabled in `gradle.properties`. If a build
script changes in an unexpected way, run with `--no-configuration-cache` to
isolate the problem.

## Project layout

```
app/                  application module
build-logic/          included build with convention plugins
core/                 shared foundation modules
feature/              independently owned screens
data/                 repository implementations
platform/android/     Android-only integrations
docs/                 architecture, database, design and status docs
gradle/
  libs.versions.toml  single source of dependency versions
```

## Dependency management

- **Every version lives in `gradle/libs.versions.toml`.** Do not hardcode
  dependency versions in module build files.
- Prefer catalog aliases (`libs.androidx.compose.ui`) over string coordinates.
- Add a library only when the module uses it. Do not add "just in case"
  dependencies.
- Check AGP/Kotlin/Compose/KSP compatibility before upgrading foundational
  versions. AGP 9.2.1 uses built-in Kotlin; the Compose compiler plugin must
  match KGP (2.2.10).
- KSP 2.3.x versions are no longer tied to a Kotlin version, but must remain
  compatible with the KGP version in use.
- Hilt Gradle plugin requires AGP 9 from Hilt 2.59 onward.

### Why there is no `kotlin-android` plugin

AGP 9 compiles Kotlin itself (built-in Kotlin). Applying
`org.jetbrains.kotlin.android` would fail. Only the Compose compiler plugin is
applied explicitly. See the AGP built-in Kotlin migration guide.

## Adding a module

1. Create the directory and a `build.gradle.kts`.
2. Add `include(":path:to:module")` to `settings.gradle.kts`.
3. Apply a convention plugin and set a namespace:

```kotlin
plugins {
    id("tempo.android.library.compose") // or tempo.android.library
}

android {
    namespace = "com.nawfumi.tempo.feature.example"
}

dependencies {
    implementation(project(":core:designsystem"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
}
```

4. Keep the dependency direction from `docs/ARCHITECTURE.md`.
5. Add the module to `docs/ARCHITECTURE.md` and the status document.

For a new top-level feature, also add a destination to `TopLevelDestination`
and register the feature's `NavGraphBuilder` extension in `TempoApp`.

## Package and file naming

- Base package: `com.nawfumi.tempo`.
- Module package: `com.nawfumi.tempo.<layer>.<name>` (for example
  `com.nawfumi.tempo.core.designsystem`, `com.nawfumi.tempo.feature.home`).
- One public top-level declaration per file; file name matches the declaration.
- Compose screens: `XxxScreen.kt`; ViewModels: `XxxViewModel.kt`; state:
  `XxxUiState.kt`; events: `XxxUiEvent.kt`; navigation: `XxxNavigation.kt`.
- Components live in a `component/` (design system) or `components/` (feature)
  package.
- Use `@Composable` functions in PascalCase, state holders in PascalCase,
  functions/properties in camelCase, constants in SCREAMING_SNAKE_CASE only for
  true compile-time constants.

## Kotlin conventions

- Official Kotlin style; 4-space indentation, max line length 120.
- Prefer `val` and immutable data classes.
- Keep functions small and focused; extract composables rather than nesting
  deeply.
- No wildcard imports.
- Explicit return types for public functions where it improves clarity.
- Handle cancellation correctly; do not catch `CancellationException`.
- Never swallow exceptions silently: map them to a user-visible error state and
  log with context.
- Add KDoc to public APIs whose purpose is not obvious.
- Use stable keys in lazy lists.
- Do not put business logic in composables or ViewModels; put it in use cases.

## UI conventions

- Use `MaterialTheme.colorScheme` and `MaterialTheme.tempoColors`; never
  hardcode colors in features.
- Use spacing tokens from `TempoSpacing`.
- Use the shared components from `core:designsystem` before creating new ones.
- Every screen handles loading, empty, content and error states.
- Use `@ThemePreviews` for previews and add at least one preview per screen.
- Ensure touch targets are at least 48dp and text supports font scaling.
- Meaning must never be conveyed by color alone.

## Persistence and migrations

- Room lives in `:core:database`; domain models never import Room types.
  Repository implementations in `:data` map entities to domain models.
- The schema is exported to `core/database/schemas/`. Commit the generated JSON
  whenever the schema changes.
- To change the schema:
  1. Update the entity.
  2. Increment `TempoDatabase.version`.
  3. Add an explicit `Migration(old, new)` to `DatabaseMigrations.ALL`.
  4. Verify existing rows survive via runtime checks on the emulator.
- Never use `fallbackToDestructiveMigration` in production.
- User preferences live in DataStore (`:core:datastore`), not Room.
- `DatabaseModule` lives in `:core:database` and `DataStoreModule` in
  `:core:datastore`, so `:app` never depends on Room or DataStore directly.
  Repository bindings (`DataModule`) stay in `:app`.

## Testing policy

Automated tests are out of scope by project decision; no new tests are added in
any phase. The pre-existing `:core:common` and `:core:navigation` unit tests and
the `:core:testing` utilities remain for reference, but feature, ViewModel,
database and UI work is verified through the build, lint and runtime checks on
the emulator.

## Commit conventions

Use Conventional Commits with a module scope:

```
feat(home): implement daily task dashboard
feat(task): add task editing
feat(tracker): implement monthly habit grid
fix(sync): prevent deleted tasks from reappearing
refactor(domain): separate task business rules
test(database): add migration tests
docs: update architecture roadmap
chore(build): add convention plugins
```

One logical change per commit. Do not mix refactors with feature work.

## Definition of done

A change is complete when:

- [ ] Responsibilities are separated (UI / domain / data).
- [ ] Business logic lives in the domain layer.
- [ ] Data access goes through repository abstractions.
- [ ] Loading, empty, success and error states are handled.
- [ ] Unit tests pass; relevant UI/integration tests pass.
- [ ] The build succeeds (`.\gradlew.bat build`).
- [ ] It works offline where applicable.
- [ ] It uses the design system and supports font scaling/accessibility.
- [ ] Existing features still work.
- [ ] Documentation and `docs/IMPLEMENTATION_STATUS.md` are updated.

## Troubleshooting

| Symptom | Cause / fix |
| --- | --- |
| `requires ... compile against version 37` | SDK 37 is not installed or `compileSdk` was lowered. Install Platform 37. |
| `Cannot add extension with name 'kotlin'` | A `kotlin-android` plugin was applied. Remove it; AGP 9 has built-in Kotlin. |
| Hilt "could not find the Android Gradle Plugin base extension" | Hilt < 2.59 with AGP 9. Upgrade Hilt to 2.59+. |
| KSP / Kotlin version mismatch | Keep KSP 2.3.x and KGP 2.2.10; check the KSP compatibility table. |
| KSP snapshot mismatch (`Number of loaded files in snapshots differs`) | Stop the daemon (`.\gradlew.bat --stop`), delete `.gradle/configuration-cache`, then run `.\gradlew.bat clean build --console=plain`. |
| Stale configuration cache | Run with `--no-configuration-cache` once. |
