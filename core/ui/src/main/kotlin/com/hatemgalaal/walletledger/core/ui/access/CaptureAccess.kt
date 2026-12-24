package com.hatemgalaal.walletledger.core.ui.access

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

/** The two system permissions the collector needs (FR-CAP-1, FR-CAP-2). */
@Immutable
data class CaptureAccess(val smsAllowed: Boolean, val notificationsAllowed: Boolean) {
    val complete: Boolean get() = smsAllowed && notificationsAllowed

    companion object {
        fun of(context: Context) = CaptureAccess(
            smsAllowed = ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) ==
                PackageManager.PERMISSION_GRANTED,
            notificationsAllowed = context.packageName in NotificationManagerCompat.getEnabledListenerPackages(context),
        )
    }
}

/**
 * Current [CaptureAccess], read again every time the screen comes back to the front, because the user grants
 * notification access in a system screen outside the app.
 */
@Composable
fun rememberCaptureAccess(): CaptureAccess {
    val context = LocalContext.current
    var access by remember { mutableStateOf(CaptureAccess.of(context)) }
    LifecycleResumeEffect(context) {
        access = CaptureAccess.of(context)
        onPauseOrDispose { }
    }
    return access
}
