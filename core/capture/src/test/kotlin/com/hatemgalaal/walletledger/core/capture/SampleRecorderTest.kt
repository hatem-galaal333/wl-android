package com.hatemgalaal.walletledger.core.capture

import com.hatemgalaal.walletledger.core.capture.SampleRecorder.Outcome
import com.hatemgalaal.walletledger.core.domain.sample.CaptureSettings
import com.hatemgalaal.walletledger.core.domain.sample.MessageSource
import com.hatemgalaal.walletledger.core.domain.sample.Sample
import com.hatemgalaal.walletledger.core.domain.sample.SampleRepository
import com.hatemgalaal.walletledger.core.domain.sample.SampleStats
import com.hatemgalaal.walletledger.core.domain.time.Clock
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SampleRecorderTest {
    private class FakeRepository : SampleRepository {
        val stored = mutableListOf<String>()
        var blocked = 0
        override fun observeLatest(limit: Int): Flow<List<Sample>> = emptyFlow()
        override fun observeStats(): Flow<SampleStats> = emptyFlow()
        override suspend fun add(
            source: MessageSource,
            sender: String,
            maskedText: String,
            receivedAt: Instant,
        ): Boolean {
            if (maskedText in stored) return false
            stored += maskedText
            return true
        }
        override suspend fun countBlockedSensitive() {
            blocked++
        }
        override suspend fun all(): List<Sample> = emptyList()
        override suspend fun deleteAll() = stored.clear()
    }

    private class FakeSettings(enabled: Boolean = true) : CaptureSettings {
        override val collectorEnabled = MutableStateFlow(enabled)
        override val selectedApps = MutableStateFlow(setOf("com.bank"))
        override val appsConfirmed = MutableStateFlow(true)
        override suspend fun setCollectorEnabled(enabled: Boolean) {
            collectorEnabled.value = enabled
        }
        override suspend fun setSelectedApps(packages: Set<String>) {
            selectedApps.value = packages
        }
    }

    private val repo = FakeRepository()
    private val settings = FakeSettings()
    private val recorder = SampleRecorder(repo, settings, Clock { Instant.parse("2026-12-24T10:00:00Z") })

    @Test
    fun storesOnlyTheMaskedText() = runTest {
        val outcome = recorder.record(MessageSource.SMS, "VF-Cash", "تم تحويل 10 جنيه لرقم 01012345678")
        assertEquals(Outcome.STORED, outcome)
        assertEquals(listOf("تم تحويل 10 جنيه لرقم ••••••••678"), repo.stored)
    }

    @Test
    fun sensitiveIsCountedNeverStored() = runTest {
        assertEquals(Outcome.BLOCKED_SENSITIVE, recorder.record(MessageSource.SMS, "BanK-AlAhly", "Your OTP is 123456"))
        assertEquals(1, repo.blocked)
        assertTrue(repo.stored.isEmpty())
    }

    @Test
    fun personalSmsIsIgnored() = runTest {
        assertEquals(Outcome.NOT_FINANCIAL, recorder.record(MessageSource.SMS, "+201011112222", "هات 50 جنيه"))
        assertTrue(repo.stored.isEmpty())
    }

    @Test
    fun duplicateIsReported() = runTest {
        recorder.record(MessageSource.SMS, "VF-Cash", "رصيد 5 جنيه")
        assertEquals(Outcome.DUPLICATE, recorder.record(MessageSource.SMS, "VF-Cash", "رصيد 5 جنيه"))
    }

    @Test
    fun nothingHappensWhenTheCollectorIsOff() = runTest {
        settings.setCollectorEnabled(false)
        assertEquals(Outcome.COLLECTOR_OFF, recorder.record(MessageSource.SMS, "BanK-AlAhly", "Your OTP is 123456"))
        assertEquals(0, repo.blocked)
    }
}
