package com.nawfumi.tempo.feature.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.nawfumi.tempo.core.designsystem.component.TempoCard
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.tabularNumerals
import com.nawfumi.tempo.core.model.progress.DailyProgress
import com.nawfumi.tempo.core.ui.preview.ThemePreviews
import com.nawfumi.tempo.feature.home.R
import kotlin.math.roundToInt
import kotlinx.datetime.LocalDate

/** Summary card with the completion percentage for the current day. */
@Composable
fun DailyProgressCard(
    progress: DailyProgress,
    modifier: Modifier = Modifier,
) {
    TempoCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.home_progress_title),
            style = MaterialTheme.typography.titleMedium,
        )

        Spacer(Modifier.height(TempoSpacing.sm))

        if (progress.totalTasks == 0) {
            Text(
                text = stringResource(R.string.home_progress_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        R.string.home_progress_percent,
                        (progress.completionRate * 100).roundToInt(),
                    ),
                    style = MaterialTheme.typography.headlineSmall.tabularNumerals(),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = pluralStringResource(
                        R.plurals.home_progress_summary,
                        progress.totalTasks,
                        progress.completedTasks,
                        progress.totalTasks,
                    ),
                    style = MaterialTheme.typography.bodySmall.tabularNumerals(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(TempoSpacing.sm))

            LinearProgressIndicator(
                progress = { progress.completionRate },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun DailyProgressCardPreview() {
    com.nawfumi.tempo.core.designsystem.theme.TempoTheme {
        Column {
            DailyProgressCard(
                progress = DailyProgress(
                    date = LocalDate(2026, 1, 5),
                    totalTasks = 6,
                    completedTasks = 4,
                ),
            )
            Spacer(Modifier.height(TempoSpacing.lg))
            DailyProgressCard(
                progress = DailyProgress(
                    date = LocalDate(2026, 1, 5),
                    totalTasks = 0,
                    completedTasks = 0,
                ),
            )
        }
    }
}
