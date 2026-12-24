package com.nawfumi.tempo.core.domain.usecase.preferences

import com.nawfumi.tempo.core.common.result.TempoResult
import com.nawfumi.tempo.core.common.result.tempoCatching
import com.nawfumi.tempo.core.domain.repository.PreferencesRepository
import com.nawfumi.tempo.core.model.preferences.ColorChoice
import com.nawfumi.tempo.core.model.task.TaskPriority
import javax.inject.Inject

/** Persists a custom color for one task priority level. */
class SetPriorityColorUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) {
    suspend operator fun invoke(
        priority: TaskPriority,
        color: ColorChoice,
    ): TempoResult<Unit> = tempoCatching {
        preferencesRepository.setPriorityColor(priority, color)
    }
}
