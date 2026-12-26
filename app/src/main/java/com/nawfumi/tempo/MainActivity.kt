package com.nawfumi.tempo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nawfumi.tempo.core.designsystem.theme.TempoPaletteColor
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme
import com.nawfumi.tempo.core.designsystem.theme.TempoThemePreset
import com.nawfumi.tempo.core.model.preferences.ColorChoice
import com.nawfumi.tempo.core.model.preferences.ThemeMode
import com.nawfumi.tempo.core.model.preferences.ThemePreset
import com.nawfumi.tempo.ui.TempoApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // The manifest launches with the splash theme; switch to the regular
        // window theme before the Compose content is created.
        setTheme(R.style.Theme_Tempo)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val darkTheme = when (preferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
            TempoTheme(
                darkTheme = darkTheme,
                dynamicColor = preferences.dynamicColor,
                preset = preferences.themePreset.toDesign(),
                accentColor = preferences.accentColor.toDesign(),
                priorityHighColor = preferences.priorityHighColor.toDesign(),
                priorityMediumColor = preferences.priorityMediumColor.toDesign(),
                priorityLowColor = preferences.priorityLowColor.toDesign(),
            ) {
                TempoApp()
            }
        }
    }
}

private fun ThemePreset.toDesign(): TempoThemePreset = when (this) {
    ThemePreset.TEMPO -> TempoThemePreset.TEMPO
    ThemePreset.OCEAN -> TempoThemePreset.OCEAN
    ThemePreset.FOREST -> TempoThemePreset.FOREST
    ThemePreset.SUNSET -> TempoThemePreset.SUNSET
    ThemePreset.VIOLET -> TempoThemePreset.VIOLET
}

private fun ColorChoice.toDesign(): TempoPaletteColor = when (this) {
    ColorChoice.DEFAULT -> TempoPaletteColor.DEFAULT
    ColorChoice.GREEN -> TempoPaletteColor.GREEN
    ColorChoice.BLUE -> TempoPaletteColor.BLUE
    ColorChoice.PURPLE -> TempoPaletteColor.PURPLE
    ColorChoice.ORANGE -> TempoPaletteColor.ORANGE
    ColorChoice.RED -> TempoPaletteColor.RED
    ColorChoice.TEAL -> TempoPaletteColor.TEAL
    ColorChoice.PINK -> TempoPaletteColor.PINK
}
