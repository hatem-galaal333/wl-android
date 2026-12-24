package com.hatemgalaal.walletledger.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.hatemgalaal.walletledger.core.database.sample.RoomSampleRepository
import com.hatemgalaal.walletledger.core.domain.sample.MessageSource
import com.hatemgalaal.walletledger.core.domain.sample.SamplePolicyLimits
import com.hatemgalaal.walletledger.core.domain.sample.SampleStats
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Repository rules on an in-memory (unencrypted) database; encryption itself is tested on a device. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoomSampleRepositoryTest {
    private val db = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        WalletLedgerDatabase::class.java,
    ).allowMainThreadQueries().build()
    private val repo = RoomSampleRepository { db.sampleDao() }
    private val t0 = Instant.parse("2026-12-24T10:00:00Z")

    @After
    fun close() = db.close()

    @Test
    fun `same text from the same sender within two minutes is stored once`() = runTest {
        assertTrue(repo.add(MessageSource.NOTIFICATION, "com.bank", "تم 5 جنيه", t0))
        assertFalse(repo.add(MessageSource.NOTIFICATION, "com.bank", "تم 5 جنيه", t0.plusSeconds(119)))
        assertTrue(repo.add(MessageSource.NOTIFICATION, "com.bank", "تم 5 جنيه", t0.plusSeconds(121 + 119)))
        assertTrue(repo.add(MessageSource.SMS, "com.bank", "تم 5 جنيه", t0.plusSeconds(1)))
        assertEquals(3, repo.all().size)
    }

    @Test
    fun `samples older than the age limit are removed`() = runTest {
        repo.add(MessageSource.SMS, "VF-Cash", "old", t0)
        repo.add(MessageSource.SMS, "VF-Cash", "new", t0.plus(SamplePolicyLimits.MAX_AGE).plusSeconds(1))
        assertEquals(listOf("new"), repo.all().map { it.maskedText })
    }

    @Test
    fun `only the newest samples are kept above the size limit`() = runTest {
        repeat(SamplePolicyLimits.MAX_SAMPLES + 3) { i ->
            repo.add(MessageSource.SMS, "VF-Cash", "s$i", t0.plusSeconds(i.toLong()))
        }
        val all = repo.all()
        assertEquals(SamplePolicyLimits.MAX_SAMPLES, all.size)
        assertEquals("s3", all.first().maskedText)
    }

    @Test
    fun `stats count each source and blocked texts, delete all resets everything`() = runTest {
        repo.add(MessageSource.SMS, "VF-Cash", "a", t0)
        repo.add(MessageSource.NOTIFICATION, "com.bank", "b", t0)
        repo.add(MessageSource.NOTIFICATION, "com.bank", "c", t0)
        repo.countBlockedSensitive()
        repo.countBlockedSensitive()
        assertEquals(
            SampleStats(total = 3, sms = 1, notifications = 2, blockedSensitive = 2),
            repo.observeStats().first(),
        )
        repo.deleteAll()
        assertEquals(SampleStats.EMPTY, repo.observeStats().first())
        assertTrue(repo.all().isEmpty())
    }

    @Test
    fun `latest list is newest first`() = runTest {
        repo.add(MessageSource.SMS, "VF-Cash", "first", t0)
        repo.add(MessageSource.SMS, "VF-Cash", "second", t0.plusSeconds(5))
        assertEquals(listOf("second", "first"), repo.observeLatest(10).first().map { it.maskedText })
    }
}
