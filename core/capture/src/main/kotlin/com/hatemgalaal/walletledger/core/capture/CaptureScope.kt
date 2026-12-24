package com.hatemgalaal.walletledger.core.capture

import android.content.BroadcastReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber

/** Background work for receivers: bounded in time (standards §10) and never crashing the app on one bad message. */
internal object CaptureScope {
    private const val TIMEOUT_MS = 8_000L
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun launch(pending: BroadcastReceiver.PendingResult? = null, block: suspend () -> Unit) {
        scope.launch {
            try {
                withTimeoutOrNull(TIMEOUT_MS) { block() } ?: Timber.w("capture timed out")
            } catch (@Suppress("TooGenericExceptionCaught") e: Exception) {
                // Only the exception type is logged: messages could contain text from the SMS.
                Timber.e("capture failed: %s", e.javaClass.simpleName)
            } finally {
                pending?.finish()
            }
        }
    }
}
