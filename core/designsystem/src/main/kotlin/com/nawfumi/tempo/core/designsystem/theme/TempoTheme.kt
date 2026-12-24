package com.nawfumi.tempo.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext

/**
 * Application theme.
 *
 * Dynamic color is opt-in (and off by default) because the product relies on a
 * restrained, consistent visual language and on semantic priority colors that
 * should not be replaced by wallpaper-derived hues. Theme presets and the
 * optional accent color remain available even when dynamic color is off.
 */
@Composable
fun TempoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    preset: TempoThemePreset = TempoThemePreset.TEMPO,
    accentColor: TempoPaletteColor = TempoPaletteColor.DEFAULT,
    priorityHighColor: TempoPaletteColor = TempoPaletteColor.DEFAULT,
    priorityMediumColor: TempoPaletteColor = TempoPaletteColor.DEFAULT,
    priorityLowColor: TempoPaletteColor = TempoPaletteColor.DEFAULT,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        tempoColorScheme(
            preset = preset,
            darkTheme = darkTheme,
            accentColor = accentColor,
        )
    }

    val baseExtendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val extendedColors = baseExtendedColors.copy(
        priorityHigh = priorityColorOverride(priorityHighColor, darkTheme)
            ?: baseExtendedColors.priorityHigh,
        priorityMedium = priorityColorOverride(priorityMediumColor, darkTheme)
            ?: baseExtendedColors.priorityMedium,
        priorityLow = priorityColorOverride(priorityLowColor, darkTheme)
            ?: baseExtendedColors.priorityLow,
    )

    CompositionLocalProvider(LocalTempoExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TempoTypography,
            shapes = TempoShapes,
            content = content,
        )
    }
}
