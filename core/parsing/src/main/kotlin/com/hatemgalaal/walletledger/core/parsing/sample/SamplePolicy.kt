package com.hatemgalaal.walletledger.core.parsing.sample

import com.hatemgalaal.walletledger.core.domain.sample.MessageSource

/** Result of looking at one captured text. Only [Keep] is ever written to storage. */
sealed interface SampleDecision {
    /** Card data or a one-time code: count it, never store it (FR-CAP-4). */
    data object DropSensitive : SampleDecision

    /** Not financial: drop silently (FR-CAP-3). */
    data object DropNotFinancial : SampleDecision

    data class Keep(val maskedText: String) : SampleDecision
}

/** The sample-collector pipeline of spec §7 step 1: normalise → sensitive? → financial? → mask. */
object SamplePolicy {
    fun decide(source: MessageSource, sender: String, rawText: String): SampleDecision {
        val text = TextNormalizer.normalize(rawText).trim()
        return when {
            text.isEmpty() -> SampleDecision.DropNotFinancial
            SensitiveDetector.isSensitive(text) -> SampleDecision.DropSensitive
            !FinancialFilter.isFinancial(source, sender, text) -> SampleDecision.DropNotFinancial
            else -> SampleDecision.Keep(SampleMasker.mask(text))
        }
    }
}
