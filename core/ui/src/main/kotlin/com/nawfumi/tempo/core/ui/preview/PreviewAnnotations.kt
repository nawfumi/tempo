package com.nawfumi.tempo.core.ui.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/**
 * Previews a composable in both the light and dark theme.
 *
 * Feature previews should use this annotation instead of repeating the same
 * pair of `@Preview` declarations.
 */
@Preview(name = "Light", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
annotation class ThemePreviews

/**
 * Previews a composable on a phone and a tablet sized surface.
 */
@Preview(name = "Phone", device = "spec:width=411dp,height=891dp")
@Preview(name = "Tablet", device = "spec:width=800dp,height=1280dp")
annotation class DevicePreviews
