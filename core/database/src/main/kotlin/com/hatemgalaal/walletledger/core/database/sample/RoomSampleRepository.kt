package com.hatemgalaal.walletledger.core.database.sample

import com.hatemgalaal.walletledger.core.domain.sample.MessageSource
import com.hatemgalaal.walletledger.core.domain.sample.Sample
import com.hatemgalaal.walletledger.core.domain.sample.SamplePolicyLimits
import com.hatemgalaal.walletledger.core.domain.sample.SampleRepository
import com.hatemgalaal.walletledger.core.domain.sample.SampleStats
import dagger.Lazy
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * The database is opened lazily, on a background thread, the first time it is needed: loading SQLCipher and
 * unwrapping the key with the Keystore takes hundreds of milliseconds and must never run on the main thread
 * (it made the cold start 2.2 s instead of under 1 s).
 */
internal class RoomSampleRepository @Inject constructor(private val lazyDao: Lazy<SampleDao>) : SampleRepository {
    private suspend fun dao(): SampleDao = withContext(Dispatchers.IO) { lazyDao.get() }

    private fun <T> fromDao(query: (SampleDao) -> Flow<T>): Flow<T> = flow { emitAll(query(dao())) }

    override fun observeLatest(limit: Int): Flow<List<Sample>> = fromDao { it.observeLatest(limit) }.map { rows ->
        rows.map(::toDomain)
    }

    override fun observeStats(): Flow<SampleStats> = combine(
        fromDao { it.observeCount(MessageSource.SMS.name) },
        fromDao { it.observeCount(MessageSource.NOTIFICATION.name) },
        fromDao { it.observeCounter(BLOCKED_SENSITIVE) },
    ) { sms, notifications, blocked ->
        SampleStats(
            total = sms + notifications,
            sms = sms,
            notifications = notifications,
            blockedSensitive = (blocked ?: 0).toInt(),
        )
    }

    override suspend fun add(source: MessageSource, sender: String, maskedText: String, receivedAt: Instant): Boolean =
        dao().addWithLimits(
            sample = SampleEntity(
                source = source.name,
                sender = sender,
                maskedBody = maskedText,
                receivedAtUtc = receivedAt.toEpochMilli(),
            ),
            dedupeSince = receivedAt.minus(SamplePolicyLimits.DEDUPE_WINDOW).toEpochMilli(),
            oldestAllowed = receivedAt.minus(SamplePolicyLimits.MAX_AGE).toEpochMilli(),
            maxRows = SamplePolicyLimits.MAX_SAMPLES,
        )

    override suspend fun countBlockedSensitive() = dao().increment(BLOCKED_SENSITIVE)

    override suspend fun all(): List<Sample> = dao().all().map(::toDomain)

    override suspend fun deleteAll() = dao().deleteEverything()

    private fun toDomain(row: SampleEntity) = Sample(
        id = row.id,
        source = MessageSource.valueOf(row.source),
        sender = row.sender,
        maskedText = row.maskedBody,
        receivedAt = Instant.ofEpochMilli(row.receivedAtUtc),
    )

    private companion object {
        const val BLOCKED_SENSITIVE = "blocked_sensitive"
    }
}
