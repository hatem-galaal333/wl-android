package com.hatemgalaal.walletledger.core.database

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.hatemgalaal.walletledger.core.database.sample.RoomSampleRepository
import com.hatemgalaal.walletledger.core.domain.sample.MessageSource
import com.hatemgalaal.walletledger.core.security.KeystoreDatabaseKeyProvider
import java.time.Instant
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

/** Plan AC-7 on a real device: the file on disk is encrypted and the key survives a restart. */
@RunWith(AndroidJUnit4::class)
class EncryptedDatabaseTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun databaseFileContainsNoClearText() = runTest {
        context.deleteDatabase(WalletLedgerDatabase.FILE_NAME)
        val keys = KeystoreDatabaseKeyProvider(context)
        val db = DatabaseModule.database(context, keys)
        val marker = "MARKER-CLEAR-TEXT-تحويل-9F3A"
        RoomSampleRepository { db.sampleDao() }.add(MessageSource.SMS, "VF-Cash", marker, Instant.now())
        db.close()

        val bytes = context.getDatabasePath(WalletLedgerDatabase.FILE_NAME).readBytes()
        val text = String(bytes, Charsets.ISO_8859_1)
        assertFalse(text.startsWith("SQLite format 3"), "database header is in clear: file is not encrypted")
        assertFalse(text.contains("MARKER-CLEAR-TEXT"), "sample text found in clear in the database file")
        assertFalse(String(bytes, Charsets.UTF_8).contains("تحويل-9F3A"), "Arabic text found in clear")
    }

    @Test
    fun keyIsStableAcrossInstances() {
        assertContentEquals(
            KeystoreDatabaseKeyProvider(context).databaseKey(),
            KeystoreDatabaseKeyProvider(context).databaseKey(),
        )
    }
}
