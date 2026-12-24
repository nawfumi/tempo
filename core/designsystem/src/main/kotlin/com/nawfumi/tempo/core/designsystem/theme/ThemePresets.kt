package com.nawfumi.tempo.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Built-in color palette presets. */
enum class TempoThemePreset {
    TEMPO,
    OCEAN,
    FOREST,
    SUNSET,
    VIOLET,
}

/**
 * Palette overrides used for the optional accent color and custom task
 * priority colors. [DEFAULT] always falls back to the surrounding theme.
 */
enum class TempoPaletteColor {
    DEFAULT,
    GREEN,
    BLUE,
    PURPLE,
    ORANGE,
    RED,
    TEAL,
    PINK,
}

internal data class AccentPalette(
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightContainer: Color,
    val lightOnContainer: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkContainer: Color,
    val darkOnContainer: Color,
)

internal fun accentPalette(color: TempoPaletteColor): AccentPalette? = when (color) {
    TempoPaletteColor.DEFAULT -> null

    TempoPaletteColor.GREEN -> AccentPalette(
        lightPrimary = Color(0xFF006E1C),
        lightOnPrimary = Color.White,
        lightContainer = Color(0xFF94F990),
        lightOnContainer = Color(0xFF002204),
        darkPrimary = Color(0xFF79DC75),
        darkOnPrimary = Color(0xFF003910),
        darkContainer = Color(0xFF00531B),
        darkOnContainer = Color(0xFF94F990),
    )

    TempoPaletteColor.BLUE -> AccentPalette(
        lightPrimary = Color(0xFF1565C0),
        lightOnPrimary = Color.White,
        lightContainer = Color(0xFFD6E3FF),
        lightOnContainer = Color(0xFF001B3D),
        darkPrimary = Color(0xFFA9C7FF),
        darkOnPrimary = Color(0xFF00306B),
        darkContainer = Color(0xFF00458F),
        darkOnContainer = Color(0xFFD6E3FF),
    )

    TempoPaletteColor.PURPLE -> AccentPalette(
        lightPrimary = Color(0xFF6750A4),
        lightOnPrimary = Color.White,
        lightContainer = Color(0xFFEADDFF),
        lightOnContainer = Color(0xFF21005D),
        darkPrimary = Color(0xFFD0BCFF),
        darkOnPrimary = Color(0xFF381E72),
        darkContainer = Color(0xFF4F378B),
        darkOnContainer = Color(0xFFEADDFF),
    )

    TempoPaletteColor.ORANGE -> AccentPalette(
        lightPrimary = Color(0xFF8F4E00),
        lightOnPrimary = Color.White,
        lightContainer = Color(0xFFFFDCC0),
        lightOnContainer = Color(0xFF2E1500),
        darkPrimary = Color(0xFFFFB874),
        darkOnPrimary = Color(0xFF4C2700),
        darkContainer = Color(0xFF6D3A00),
        darkOnContainer = Color(0xFFFFDCC0),
    )

    TempoPaletteColor.RED -> AccentPalette(
        lightPrimary = Color(0xFFBA1A1A),
        lightOnPrimary = Color.White,
        lightContainer = Color(0xFFFFDAD6),
        lightOnContainer = Color(0xFF410002),
        darkPrimary = Color(0xFFFFB4AB),
        darkOnPrimary = Color(0xFF690005),
        darkContainer = Color(0xFF93000A),
        darkOnContainer = Color(0xFFFFDAD6),
    )

    TempoPaletteColor.TEAL -> AccentPalette(
        lightPrimary = Color(0xFF00696B),
        lightOnPrimary = Color.White,
        lightContainer = Color(0xFF9CF1F2),
        lightOnContainer = Color(0xFF002020),
        darkPrimary = Color(0xFF80D5D6),
        darkOnPrimary = Color(0xFF003738),
        darkContainer = Color(0xFF004F50),
        darkOnContainer = Color(0xFF9CF1F2),
    )

    TempoPaletteColor.PINK -> AccentPalette(
        lightPrimary = Color(0xFFA23E63),
        lightOnPrimary = Color.White,
        lightContainer = Color(0xFFFFD9E2),
        lightOnContainer = Color(0xFF3E001C),
        darkPrimary = Color(0xFFFFB1C8),
        darkOnPrimary = Color(0xFF5E1133),
        darkContainer = Color(0xFF7D294B),
        darkOnContainer = Color(0xFFFFD9E2),
    )
}

/** Preview swatch color for palette choices in settings. */
fun tempoPalettePreviewColor(color: TempoPaletteColor, darkTheme: Boolean): Color {
    val palette = accentPalette(color)
    if (palette != null) {
        return if (darkTheme) palette.darkPrimary else palette.lightPrimary
    }
    return if (darkTheme) Primary80 else Primary40
}

/** Custom task priority colors; `null` keeps the semantic default. */
internal fun priorityColorOverride(color: TempoPaletteColor, darkTheme: Boolean): Color? =
    when (color) {
        TempoPaletteColor.DEFAULT -> null
        TempoPaletteColor.GREEN -> if (darkTheme) Color(0xFF9CD69F) else Color(0xFF2E7D32)
        TempoPaletteColor.BLUE -> if (darkTheme) Color(0xFF8FCDFF) else Color(0xFF0061A4)
        TempoPaletteColor.PURPLE -> if (darkTheme) Color(0xFFD0BCFF) else Color(0xFF6750A4)
        TempoPaletteColor.ORANGE -> if (darkTheme) Color(0xFFFFB95C) else Color(0xFF9A5B00)
        TempoPaletteColor.RED -> if (darkTheme) Color(0xFFFFB4AB) else Color(0xFFB3261E)
        TempoPaletteColor.TEAL -> if (darkTheme) Color(0xFF80D5D6) else Color(0xFF00696B)
        TempoPaletteColor.PINK -> if (darkTheme) Color(0xFFFFB1C8) else Color(0xFFA23E63)
    }

internal fun tempoColorScheme(
    preset: TempoThemePreset,
    darkTheme: Boolean,
    accentColor: TempoPaletteColor,
): ColorScheme {
    val base = when (preset) {
        TempoThemePreset.TEMPO -> if (darkTheme) TempoDarkColorScheme else TempoLightColorScheme
        TempoThemePreset.OCEAN -> oceanScheme(darkTheme)
        TempoThemePreset.FOREST -> forestScheme(darkTheme)
        TempoThemePreset.SUNSET -> sunsetScheme(darkTheme)
        TempoThemePreset.VIOLET -> violetScheme(darkTheme)
    }
    val accent = accentPalette(accentColor) ?: return base
    return if (darkTheme) {
        base.withPrimary(
            darkTheme = true,
            primary = accent.darkPrimary,
            onPrimary = accent.darkOnPrimary,
            primaryContainer = accent.darkContainer,
            onPrimaryContainer = accent.darkOnContainer,
            inversePrimary = accent.lightPrimary,
        )
    } else {
        base.withPrimary(
            darkTheme = false,
            primary = accent.lightPrimary,
            onPrimary = accent.lightOnPrimary,
            primaryContainer = accent.lightContainer,
            onPrimaryContainer = accent.lightOnContainer,
            inversePrimary = accent.darkPrimary,
        )
    }
}

private fun oceanScheme(darkTheme: Boolean): ColorScheme = if (darkTheme) {
    buildScheme(
        darkTheme = true,
        base = TempoDarkColorScheme,
        primary = Color(0xFFA9C7FF),
        onPrimary = Color(0xFF00306B),
        primaryContainer = Color(0xFF00458F),
        onPrimaryContainer = Color(0xFFD6E3FF),
        inversePrimary = Color(0xFF1565C0),
        secondary = Color(0xFFBEC6DC),
        onSecondary = Color(0xFF283141),
        secondaryContainer = Color(0xFF3E4759),
        onSecondaryContainer = Color(0xFFDAE2F9),
        tertiary = Color(0xFFDDBCE0),
        onTertiary = Color(0xFF402843),
        tertiaryContainer = Color(0xFF583E5B),
        onTertiaryContainer = Color(0xFFFAD8FD),
    )
} else {
    buildScheme(
        darkTheme = false,
        base = TempoLightColorScheme,
        primary = Color(0xFF1565C0),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD6E3FF),
        onPrimaryContainer = Color(0xFF001B3D),
        inversePrimary = Color(0xFFA9C7FF),
        secondary = Color(0xFF565E71),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDAE2F9),
        onSecondaryContainer = Color(0xFF131C2B),
        tertiary = Color(0xFF705574),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFAD8FD),
        onTertiaryContainer = Color(0xFF28132C),
    )
}

private fun forestScheme(darkTheme: Boolean): ColorScheme = if (darkTheme) {
    buildScheme(
        darkTheme = true,
        base = TempoDarkColorScheme,
        primary = Color(0xFF79DC75),
        onPrimary = Color(0xFF003910),
        primaryContainer = Color(0xFF00531B),
        onPrimaryContainer = Color(0xFF94F990),
        inversePrimary = Color(0xFF006E1C),
        secondary = Color(0xFFB9CCB4),
        onSecondary = Color(0xFF253423),
        secondaryContainer = Color(0xFF3B4B38),
        onSecondaryContainer = Color(0xFFD5E8CF),
        tertiary = Color(0xFFA0CFD4),
        onTertiary = Color(0xFF00363A),
        tertiaryContainer = Color(0xFF1F4D52),
        onTertiaryContainer = Color(0xFFBCEBF0),
    )
} else {
    buildScheme(
        darkTheme = false,
        base = TempoLightColorScheme,
        primary = Color(0xFF006E1C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF94F990),
        onPrimaryContainer = Color(0xFF002204),
        inversePrimary = Color(0xFF79DC75),
        secondary = Color(0xFF52634F),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD5E8CF),
        onSecondaryContainer = Color(0xFF101F0E),
        tertiary = Color(0xFF38656A),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFBCEBF0),
        onTertiaryContainer = Color(0xFF002022),
    )
}

private fun sunsetScheme(darkTheme: Boolean): ColorScheme = if (darkTheme) {
    buildScheme(
        darkTheme = true,
        base = TempoDarkColorScheme,
        primary = Color(0xFFFFB4A6),
        onPrimary = Color(0xFF5D190D),
        primaryContainer = Color(0xFF7D2E20),
        onPrimaryContainer = Color(0xFFFFDAD3),
        inversePrimary = Color(0xFF9C4233),
        secondary = Color(0xFFE7BDB6),
        onSecondary = Color(0xFF442925),
        secondaryContainer = Color(0xFF5D3F3B),
        onSecondaryContainer = Color(0xFFFFDAD4),
        tertiary = Color(0xFFDEC48C),
        onTertiary = Color(0xFF3E2E04),
        tertiaryContainer = Color(0xFF564419),
        onTertiaryContainer = Color(0xFFFCDFA6),
    )
} else {
    buildScheme(
        darkTheme = false,
        base = TempoLightColorScheme,
        primary = Color(0xFF9C4233),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDAD3),
        onPrimaryContainer = Color(0xFF3F0400),
        inversePrimary = Color(0xFFFFB4A6),
        secondary = Color(0xFF775651),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFDAD4),
        onSecondaryContainer = Color(0xFF2C1511),
        tertiary = Color(0xFF705C2E),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFCDFA6),
        onTertiaryContainer = Color(0xFF251A00),
    )
}

private fun violetScheme(darkTheme: Boolean): ColorScheme = if (darkTheme) {
    buildScheme(
        darkTheme = true,
        base = TempoDarkColorScheme,
        primary = Color(0xFFD0BCFF),
        onPrimary = Color(0xFF381E72),
        primaryContainer = Color(0xFF4F378B),
        onPrimaryContainer = Color(0xFFEADDFF),
        inversePrimary = Color(0xFF6750A4),
        secondary = Color(0xFFCCC2DC),
        onSecondary = Color(0xFF332D41),
        secondaryContainer = Color(0xFF4A4458),
        onSecondaryContainer = Color(0xFFE8DEF8),
        tertiary = Color(0xFFEFB8C8),
        onTertiary = Color(0xFF492532),
        tertiaryContainer = Color(0xFF633B48),
        onTertiaryContainer = Color(0xFFFFD8E4),
    )
} else {
    buildScheme(
        darkTheme = false,
        base = TempoLightColorScheme,
        primary = Color(0xFF6750A4),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEADDFF),
        onPrimaryContainer = Color(0xFF21005D),
        inversePrimary = Color(0xFFD0BCFF),
        secondary = Color(0xFF625B71),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE8DEF8),
        onSecondaryContainer = Color(0xFF1D192B),
        tertiary = Color(0xFF7D5260),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFD8E4),
        onTertiaryContainer = Color(0xFF31111D),
    )
}

private fun ColorScheme.withPrimary(
    darkTheme: Boolean,
    primary: Color,
    onPrimary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    inversePrimary: Color,
): ColorScheme = buildScheme(
    darkTheme = darkTheme,
    base = this,
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    inversePrimary = inversePrimary,
)

private fun buildScheme(
    darkTheme: Boolean,
    base: ColorScheme,
    primary: Color = base.primary,
    onPrimary: Color = base.onPrimary,
    primaryContainer: Color = base.primaryContainer,
    onPrimaryContainer: Color = base.onPrimaryContainer,
    inversePrimary: Color = base.inversePrimary,
    secondary: Color = base.secondary,
    onSecondary: Color = base.onSecondary,
    secondaryContainer: Color = base.secondaryContainer,
    onSecondaryContainer: Color = base.onSecondaryContainer,
    tertiary: Color = base.tertiary,
    onTertiary: Color = base.onTertiary,
    tertiaryContainer: Color = base.tertiaryContainer,
    onTertiaryContainer: Color = base.onTertiaryContainer,
): ColorScheme = if (darkTheme) {
    darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        error = base.error,
        onError = base.onError,
        errorContainer = base.errorContainer,
        onErrorContainer = base.onErrorContainer,
        background = base.background,
        onBackground = base.onBackground,
        surface = base.surface,
        onSurface = base.onSurface,
        surfaceVariant = base.surfaceVariant,
        onSurfaceVariant = base.onSurfaceVariant,
        outline = base.outline,
        outlineVariant = base.outlineVariant,
        inverseSurface = base.inverseSurface,
        inverseOnSurface = base.inverseOnSurface,
        surfaceTint = primary,
    )
} else {
    lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        error = base.error,
        onError = base.onError,
        errorContainer = base.errorContainer,
        onErrorContainer = base.onErrorContainer,
        background = base.background,
        onBackground = base.onBackground,
        surface = base.surface,
        onSurface = base.onSurface,
        surfaceVariant = base.surfaceVariant,
        onSurfaceVariant = base.onSurfaceVariant,
        outline = base.outline,
        outlineVariant = base.outlineVariant,
        inverseSurface = base.inverseSurface,
        inverseOnSurface = base.inverseOnSurface,
        surfaceTint = primary,
    )
}
