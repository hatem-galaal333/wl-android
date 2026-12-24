package com.hatemgalaal.walletledger.core.database

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class RawKeyPassphraseTest {
    @Test
    fun formatsKeyAsSqlCipherRawKeyAndClearsTheInput() {
        val key = ByteArray(32) { it.toByte() }.also { it[31] = 0xFF.toByte() }
        val passphrase = String(DatabaseModule.rawKeyPassphrase(key), Charsets.US_ASCII)
        assertEquals("x'000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1EFF'", passphrase)
        assertTrue(key.all { it == 0.toByte() }, "the key copy must be wiped")
    }
}
