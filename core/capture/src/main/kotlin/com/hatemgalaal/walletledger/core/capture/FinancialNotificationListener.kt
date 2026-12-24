package com.hatemgalaal.walletledger.core.capture

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.hatemgalaal.walletledger.core.domain.sample.MessageSource

/**
 * FR-CAP-2: reads notifications, but only from apps the user picked. Everything else is ignored before any text
 * is even read. Ongoing notifications and group summaries are skipped (they repeat other notifications).
 */
class FinancialNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val notification = sbn.notification ?: return
        if (sbn.isOngoing || notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val entryPoint = CaptureEntryPoint.from(this)
        val packageName = sbn.packageName
        CaptureScope.launch {
            if (!entryPoint.settings().isAppSelected(packageName)) return@launch
            val text = notificationText(notification) ?: return@launch
            entryPoint.recorder().record(MessageSource.NOTIFICATION, packageName, text)
        }
    }

    private fun notificationText(notification: Notification): String? {
        val extras = notification.extras ?: return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val body = (
            extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
                ?: extras.getCharSequence(Notification.EXTRA_TEXT)
            )
            ?.toString()
        return listOfNotNull(title, body).filter { it.isNotBlank() }.joinToString("\n").ifBlank { null }
    }
}
