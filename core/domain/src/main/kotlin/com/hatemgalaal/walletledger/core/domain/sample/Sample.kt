package com.hatemgalaal.walletledger.core.domain.sample

import java.time.Instant

/** One masked financial text kept by the sample collector (spec FR-CAP-6). Never holds clear personal data. */
data class Sample(
    val id: Long,
    val source: MessageSource,
    /** SMS sender name, or the package name of the app that posted the notification. */
    val sender: String,
    val maskedText: String,
    val receivedAt: Instant,
)

/** Counters shown on the collector screen. [blockedSensitive] counts card/OTP texts that were never stored. */
data class SampleStats(val total: Int, val sms: Int, val notifications: Int, val blockedSensitive: Int) {
    companion object {
        val EMPTY = SampleStats(0, 0, 0, 0)
    }
}
