package com.hatemgalaal.walletledger.core.domain.time

import java.time.Instant

/** Source of the current time, injected so business rules can be tested with a fixed time. */
fun interface Clock {
    fun now(): Instant
}
