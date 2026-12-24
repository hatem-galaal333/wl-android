package com.hatemgalaal.walletledger.core.capture

import com.hatemgalaal.walletledger.core.domain.sample.CaptureSettings
import com.hatemgalaal.walletledger.core.domain.sample.MessageSource
import com.hatemgalaal.walletledger.core.domain.sample.SampleRepository
import com.hatemgalaal.walletledger.core.domain.time.Clock
import com.hatemgalaal.walletledger.core.parsing.sample.SampleDecision
import com.hatemgalaal.walletledger.core.parsing.sample.SamplePolicy
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Runs the collector pipeline for one captured text (plan §4). The clear text lives only inside this call:
 * it is never logged and never stored; only [SampleDecision.Keep.maskedText] reaches the database.
 */
@Singleton
class SampleRecorder @Inject constructor(
    private val repository: SampleRepository,
    private val settings: CaptureSettings,
    private val clock: Clock,
) {
    /** What happened, for tests and counters. */
    enum class Outcome { STORED, DUPLICATE, BLOCKED_SENSITIVE, NOT_FINANCIAL, COLLECTOR_OFF }

    suspend fun record(source: MessageSource, sender: String, text: String): Outcome {
        if (!settings.isCollectorEnabled()) return Outcome.COLLECTOR_OFF
        return when (val decision = SamplePolicy.decide(source, sender, text)) {
            SampleDecision.DropSensitive -> {
                repository.countBlockedSensitive()
                Outcome.BLOCKED_SENSITIVE
            }
            SampleDecision.DropNotFinancial -> Outcome.NOT_FINANCIAL
            is SampleDecision.Keep ->
                if (repository.add(
                        source,
                        sender,
                        decision.maskedText,
                        clock.now(),
                    )
                ) {
                    Outcome.STORED
                } else {
                    Outcome.DUPLICATE
                }
        }
    }
}
