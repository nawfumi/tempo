package com.nawfumi.tempo.core.designsystem.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/** Visual hierarchy for [TempoButton]. */
enum class TempoButtonVariant {
    /** Filled button for the primary action on a screen. */
    Primary,

    /** Tonal button for secondary actions. */
    Secondary,

    /** Text-only button for low-emphasis actions. */
    Text,
}

/**
 * Reusable button with a consistent height, shape and icon spacing.
 *
 * @param leadingIcon optional decorative icon; the text always carries the meaning.
 */
@Composable
fun TempoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: TempoButtonVariant = TempoButtonVariant.Primary,
    leadingIcon: ImageVector? = null,
) {
    val content: @Composable RowScope.() -> Unit = {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize),
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        }
        Text(text = text)
    }

    when (variant) {
        TempoButtonVariant.Primary -> Button(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            content = content,
        )

        TempoButtonVariant.Secondary -> FilledTonalButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            content = content,
        )

        TempoButtonVariant.Text -> TextButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            content = content,
        )
    }
}
