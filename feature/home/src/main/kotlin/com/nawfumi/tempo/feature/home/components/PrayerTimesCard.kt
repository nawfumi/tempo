package com.nawfumi.tempo.feature.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nawfumi.tempo.core.designsystem.component.TempoCard
import com.nawfumi.tempo.core.designsystem.theme.TempoSpacing
import com.nawfumi.tempo.core.designsystem.theme.tabularNumerals
import com.nawfumi.tempo.core.model.prayer.PrayerName
import com.nawfumi.tempo.core.model.prayer.PrayerTimes
import com.nawfumi.tempo.core.model.prayer.timeFor
import com.nawfumi.tempo.core.ui.format.formatTimeOfDay
import com.nawfumi.tempo.feature.home.R

/** Optional card showing today's locally calculated prayer times. */
@Composable
fun PrayerTimesCard(
    prayerTimes: PrayerTimes,
    modifier: Modifier = Modifier,
) {
    TempoCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.home_prayer_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TempoSpacing.xxs),
        ) {
            PrayerName.entries.forEach { name ->
                val label = when (name) {
                    PrayerName.FAJR -> stringResource(R.string.home_prayer_fajr)
                    PrayerName.SUNRISE -> stringResource(R.string.home_prayer_sunrise)
                    PrayerName.DHUHR -> stringResource(R.string.home_prayer_dhuhr)
                    PrayerName.ASR -> stringResource(R.string.home_prayer_asr)
                    PrayerName.MAGHRIB -> stringResource(R.string.home_prayer_maghrib)
                    PrayerName.ISHA -> stringResource(R.string.home_prayer_isha)
                }
                val time = prayerTimes.timeFor(name)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = formatTimeOfDay(time.hour, time.minute),
                        style = MaterialTheme.typography.bodyMedium.tabularNumerals(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
