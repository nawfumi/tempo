# Release R8 / ProGuard rules for Tempo.

# Keep line numbers and the original source file name so stack traces in user
# reports can be deobfuscated with build/outputs/mapping/release/mapping.txt.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preferences store several enums by their constant names in DataStore
# (ThemeMode, ColorChoice, PrayerCalculationMethod, ...). Keep the enum
# constants and their reflective valueOf/values members intact.
-keep enum com.nawfumi.tempo.core.model.** { *; }

# Room, Hilt, WorkManager, Compose and kotlinx.coroutines ship their own
# consumer rules, so no library-specific keeps are required here.
