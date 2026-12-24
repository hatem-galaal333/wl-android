package com.hatemgalaal.walletledger.core.domain.sample

import java.time.Instant
import kotlinx.coroutines.flow.Flow

/** Storage of masked samples. Implemented by `:core:database` (encrypted). */
interface SampleRepository {
    fun observeLatest(limit: Int): Flow<List<Sample>>

    fun observeStats(): Flow<SampleStats>

    /**
     * Stores a sample unless the same text from the same sender arrived within [SamplePolicyLimits.DEDUPE_WINDOW].
     * Also applies the size and age limits. Returns false for a duplicate.
     */
    suspend fun add(source: MessageSource, sender: String, maskedText: String, receivedAt: Instant): Boolean

    suspend fun countBlockedSensitive()

    suspend fun all(): List<Sample>

    suspend fun deleteAll()
}

/** Limits of the collector (plan §4). */
object SamplePolicyLimits {
    const val MAX_SAMPLES = 5_000
    val MAX_AGE: java.time.Duration = java.time.Duration.ofDays(30)
    val DEDUPE_WINDOW: java.time.Duration = java.time.Duration.ofMinutes(2)
}
