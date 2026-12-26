# Release guide

Phase 10 release preparation covers versioning, signing, R8 optimization,
branding, privacy documentation and Play Store assets. Automated test
expansion remains out of scope by project decision; verification relies on the
build, lint and device checks performed by the project owner.

## Versioning

The app version lives in `gradle/libs.versions.toml`:

```toml
appVersionCode = "1"
appVersionName = "1.0.0"
```

`versionCode` must increase for every Play Store upload. `versionName` is the
user-visible version shown in **Settings > About**.

## Release signing

Release signing secrets are never committed. `.gitignore` excludes
`keystore.properties`, `*.jks` and `*.keystore`.

1. Create a release keystore once (keep a secure backup of it and its
   passwords; losing it can prevent future Play Store updates):

   ```powershell
   keytool -genkeypair -v -keystore tempo-release.jks -alias tempo `
     -keyalg RSA -keysize 4096 -validity 10000
   ```

2. Copy `keystore.properties.example` to `keystore.properties` in the
   repository root and fill in `storeFile`, `storePassword`, `keyAlias` and
   `keyPassword`.

3. Build. When `keystore.properties` exists, the release build is signed with
   that keystore:

   ```powershell
   .\gradlew.bat :app:assembleRelease
   .\gradlew.bat :app:bundleRelease
   ```

   Without `keystore.properties`, `:app:assembleRelease` still succeeds and
   produces `app-release-unsigned.apk` for local inspection.

Outputs:

- APK: `app/build/outputs/apk/release/`
- AAB (Play upload): `app/build/outputs/bundle/release/`
- R8 mapping and reports: `app/build/outputs/mapping/release/`

Keep `mapping.txt` for every released version so deobfuscated stack traces
remain possible. `proguard-rules.pro` keeps enum constants stored by name in
DataStore and preserves source file/line information under a generic file
name.

## R8 and resource optimization

`app/build.gradle.kts` enables `optimization { enable = true }` for release,
which turns on R8 code shrinking, resource shrinking and the optimized
ProGuard rules. AGP 9.2 requires the opt-in flag
`android.r8.gradual.support=true` in `gradle.properties` for this DSL.

The debug build stays unminified for fast iteration and readable stack traces.

## Release checklist

1. Bump `appVersionCode` (and `appVersionName` for user-visible releases).
2. Confirm `keystore.properties` points to the release keystore.
3. Run a clean build and lint:

   ```powershell
   .\gradlew.bat clean build --console=plain
   ```

4. Install the release build on a device and smoke-test core flows:
   - Add, edit, complete, delete and undo a task.
   - Rollover preview and move-to-today.
   - Habit creation, status cycling, month switching and historical logs.
   - Schedule hour slots, countdown and moving tasks between hours.
   - Progress charts, month switching, weekly summary and empty months.
   - Reminders, recurring tasks, widget and notification permission flow.
   - Theme persistence across restart, Bangla locale layout and locale-aware
     date/time formatting.
   - Optional prayer-times enable, permission explanation/denial, method
     change, location refresh and offline cache.
   - Settings > About version string matches the build.
   - App icon, adaptive/monochrome icon and splash screen.
5. Test both a clean install and an upgrade over the previous version; Room
   migrations must preserve existing data.
6. Store screenshots are not in the repository because they need a real
   running build. Capture them from the release build using the shot list in
   [PLAY_STORE_LISTING.md](PLAY_STORE_LISTING.md).
7. Host [PRIVACY_POLICY.md](PRIVACY_POLICY.md) at a public HTTPS URL and use
   that URL in the Play Console.
8. Upload the AAB, complete the Data safety form (current build collects and
   shares no data), content rating and listing text.

## Play Store assets

| Asset | Requirement | Status |
| --- | --- | --- |
| App icon | 512x512 PNG, 32-bit | `store/icon-512.png` |
| Feature graphic | 1024x500 PNG/JPG | `store/feature-graphic.png` |
| Phone screenshots | 2-8 PNG/JPG, min 320px, max 3840px | Capture from release build |
| 7"/10" tablet screenshots | Optional | Capture if targeting tablets |
| Listing text | Title, short and full description | [PLAY_STORE_LISTING.md](PLAY_STORE_LISTING.md) |
| Privacy policy | Public URL | Host `docs/PRIVACY_POLICY.md` |

## Crash reporting

Crash reporting is intentionally not included. Tempo is privacy-first and adds
no third-party SDKs or network permission in this release. If crash reporting
is added later, choose a privacy-compatible option, disclose it in the privacy
policy and update the Play Data safety form.

## Deferred scope

Phase 8 (Google Drive synchronization and manual backup/restore) remains
deferred by request. The release build works fully offline and has no account
or cloud data flow. If Phase 8 is implemented later, update the privacy
policy, Data safety form, Settings copy and release checklist before shipping
it.
