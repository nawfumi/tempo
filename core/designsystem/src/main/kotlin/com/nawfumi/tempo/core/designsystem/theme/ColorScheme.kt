package com.nawfumi.tempo.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val TempoLightColorScheme = lightColorScheme(
    primary = Primary40,
    onPrimary = OnPrimary40,
    primaryContainer = PrimaryContainer40,
    onPrimaryContainer = OnPrimaryContainer40,
    secondary = Secondary40,
    onSecondary = OnSecondary40,
    secondaryContainer = SecondaryContainer40,
    onSecondaryContainer = OnSecondaryContainer40,
    tertiary = Tertiary40,
    onTertiary = OnTertiary40,
    tertiaryContainer = TertiaryContainer40,
    onTertiaryContainer = OnTertiaryContainer40,
    error = Error40,
    onError = OnError40,
    errorContainer = ErrorContainer40,
    onErrorContainer = OnErrorContainer40,
    background = Background40,
    onBackground = OnBackground40,
    surface = Surface40,
    onSurface = OnSurface40,
    surfaceVariant = SurfaceVariant40,
    onSurfaceVariant = OnSurfaceVariant40,
    outline = Outline40,
    outlineVariant = OutlineVariant40,
    inverseSurface = InverseSurface40,
    inverseOnSurface = InverseOnSurface40,
    inversePrimary = InversePrimary40,
    surfaceTint = Primary40,
)

internal val TempoDarkColorScheme = darkColorScheme(
    primary = Primary80,
    onPrimary = OnPrimary80,
    primaryContainer = PrimaryContainer80,
    onPrimaryContainer = OnPrimaryContainer80,
    secondary = Secondary80,
    onSecondary = OnSecondary80,
    secondaryContainer = SecondaryContainer80,
    onSecondaryContainer = OnSecondaryContainer80,
    tertiary = Tertiary80,
    onTertiary = OnTertiary80,
    tertiaryContainer = TertiaryContainer80,
    onTertiaryContainer = OnTertiaryContainer80,
    error = Error80,
    onError = OnError80,
    errorContainer = ErrorContainer80,
    onErrorContainer = OnErrorContainer80,
    background = Background80,
    onBackground = OnBackground80,
    surface = Surface80,
    onSurface = OnSurface80,
    surfaceVariant = SurfaceVariant80,
    onSurfaceVariant = OnSurfaceVariant80,
    outline = Outline80,
    outlineVariant = OutlineVariant80,
    inverseSurface = InverseSurface80,
    inverseOnSurface = InverseOnSurface80,
    inversePrimary = InversePrimary80,
    surfaceTint = Primary80,
)

/**
 * Semantic colors that are not part of the Material 3 [Color] scheme.
 *
 * Always pair these colors with a textual or iconographic signal so that
 * meaning is preserved for color-blind users and in grayscale.
 */
@Immutable
data class TempoExtendedColors(
    val priorityHigh: Color,
    val priorityMedium: Color,
    val priorityLow: Color,
    val overdue: Color,
    val completed: Color,
    val habitCompleted: Color,
    val habitMissed: Color,
    val currentHour: Color,
)

internal val LightExtendedColors = TempoExtendedColors(
    priorityHigh = PriorityHighLight,
    priorityMedium = PriorityMediumLight,
    priorityLow = PriorityLowLight,
    overdue = OverdueLight,
    completed = CompletedLight,
    habitCompleted = HabitCompletedLight,
    habitMissed = HabitMissedLight,
    currentHour = CurrentHourLight,
)

internal val DarkExtendedColors = TempoExtendedColors(
    priorityHigh = PriorityHighDark,
    priorityMedium = PriorityMediumDark,
    priorityLow = PriorityLowDark,
    overdue = OverdueDark,
    completed = CompletedDark,
    habitCompleted = HabitCompletedDark,
    habitMissed = HabitMissedDark,
    currentHour = CurrentHourDark,
)

internal val LocalTempoExtendedColors = staticCompositionLocalOf { LightExtendedColors }

/** Access point for the application's semantic colors. */
val MaterialTheme.tempoColors: TempoExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalTempoExtendedColors.current
