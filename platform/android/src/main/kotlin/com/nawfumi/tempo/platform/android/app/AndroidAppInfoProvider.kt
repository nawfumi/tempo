package com.nawfumi.tempo.platform.android.app

import android.content.Context
import android.os.Build
import com.nawfumi.tempo.core.domain.app.AppInfoProvider
import com.nawfumi.tempo.core.model.app.AppInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Reads the app version from [PackageManager] for the About section. */
@Singleton
class AndroidAppInfoProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppInfoProvider {

    override fun appInfo(): AppInfo {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }
        return AppInfo(
            versionName = packageInfo.versionName.orEmpty(),
            versionCode = versionCode,
        )
    }
}
