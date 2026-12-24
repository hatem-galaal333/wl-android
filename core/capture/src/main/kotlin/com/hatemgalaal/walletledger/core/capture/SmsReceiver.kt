package com.hatemgalaal.walletledger.core.capture

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.hatemgalaal.walletledger.core.domain.sample.MessageSource

/**
 * FR-CAP-1: receives every incoming SMS, even when the app is closed. Long SMS arrive in parts; parts from the
 * same sender are joined before the rules run.
 */
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val parts = Telephony.Sms.Intents.getMessagesFromIntent(intent).orEmpty().filterNotNull()
        if (parts.isEmpty()) return
        val bySender = parts.groupBy { it.displayOriginatingAddress.orEmpty() }
            .mapValues { (_, messages) -> messages.joinToString("") { it.displayMessageBody.orEmpty() } }
        val recorder = CaptureEntryPoint.from(context).recorder()
        CaptureScope.launch(goAsync()) {
            bySender.forEach { (sender, body) -> recorder.record(MessageSource.SMS, sender, body) }
        }
    }
}
