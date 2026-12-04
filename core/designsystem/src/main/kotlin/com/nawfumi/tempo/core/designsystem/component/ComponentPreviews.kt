package com.nawfumi.tempo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.TempoTheme

@Preview(name = "Components - Light", showBackground = true)
@Preview(
    name = "Components - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun DesignSystemComponentsPreview() {
    TempoTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(TempoSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TempoSpacing.lg),
            ) {
                TempoSectionHeader(title = "Today", subtitle = "3 of 5 tasks completed")

                TempoCard {
                    Text(
                        text = "Card content",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(TempoSpacing.sm)) {
                    TempoButton(text = "Primary", onClick = {})
                    TempoButton(
                        text = "Secondary",
                        onClick = {},
                        variant = TempoButtonVariant.Secondary,
                    )
                }

                TempoButton(
                    text = "Text action",
                    onClick = {},
                    variant = TempoButtonVariant.Text,
                )
            }
        }
    }
}

@Preview(name = "Empty state", showBackground = true, heightDp = 480)
@Composable
private fun EmptyStatePreview() {
    TempoTheme {
        TempoEmptyState(
            icon = Icons.Filled.Home,
            title = "No tasks yet",
            message = "Tasks you create will appear here, together with your daily progress.",
            modifier = Modifier.padding(vertical = 24.dp),
        )
    }
}

@Preview(name = "Error state", showBackground = true, heightDp = 480)
@Composable
private fun ErrorStatePreview() {
    TempoTheme {
        TempoErrorState(
            title = "Could not load tasks",
            message = "Check your storage and try again.",
            retryLabel = "Retry",
            onRetry = {},
            modifier = Modifier.padding(vertical = 24.dp),
        )
    }
}
