package com.nawfumi.tempo.core.domain.usecase.app

import com.nawfumi.tempo.core.domain.app.AppInfoProvider
import com.nawfumi.tempo.core.model.app.AppInfo
import javax.inject.Inject

/** Returns the installed app's version metadata for the About section. */
class GetAppInfoUseCase @Inject constructor(
    private val appInfoProvider: AppInfoProvider,
) {
    operator fun invoke(): AppInfo = appInfoProvider.appInfo()
}
