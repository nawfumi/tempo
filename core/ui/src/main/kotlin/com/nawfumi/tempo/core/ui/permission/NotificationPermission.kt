package com.nawfumi.tempo.core.ui.permission

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Returns an action that requests the runtime notification permission when the
 * platform requires it.
 *
 * Call it only when the user opts into a feature that actually posts
 * notifications, so the prompt stays contextual instead of greeting the user at
 * launch. On older platforms, or when the permission is already granted, the
 * action is a no-op.
 */
@Composable
fun rememberNotificationPermissionRequest(): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* The reminder remains saved even if the user declines. */ },
    )
    val currentLauncher by rememberUpdatedState(launcher)

    return {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) currentLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
