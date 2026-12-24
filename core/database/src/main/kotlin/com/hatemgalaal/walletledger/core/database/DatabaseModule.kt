package com.hatemgalaal.walletledger.core.database

import android.content.Context
import androidx.room.Room
import com.hatemgalaal.walletledger.core.database.sample.RoomSampleRepository
import com.hatemgalaal.walletledger.core.database.sample.SampleDao
import com.hatemgalaal.walletledger.core.domain.sample.SampleRepository
import com.hatemgalaal.walletledger.core.security.DatabaseKeyProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DatabaseModule {
    @Binds
    abstract fun sampleRepository(impl: RoomSampleRepository): SampleRepository

    companion object {
        @Provides
        @Singleton
        fun database(@ApplicationContext context: Context, keys: DatabaseKeyProvider): WalletLedgerDatabase {
            System.loadLibrary("sqlcipher")
            // SupportOpenHelperFactory keeps its own copy of the key and clears it after the database opens.
            val factory = SupportOpenHelperFactory(rawKeyPassphrase(keys.databaseKey()))
            return Room.databaseBuilder(context, WalletLedgerDatabase::class.java, WalletLedgerDatabase.FILE_NAME)
                .openHelperFactory(factory)
                .build()
        }

        /**
         * The key is 32 random bytes, so SQLCipher's password stretching (PBKDF2, 256,000 rounds) adds nothing
         * but CPU time at every app start. SQLCipher's raw-key form `x'<64 hex>'` uses the bytes directly.
         */
        internal fun rawKeyPassphrase(key: ByteArray): ByteArray {
            val passphrase = ByteArray(RAW_KEY_OVERHEAD + key.size * 2)
            passphrase[0] = 'x'.code.toByte()
            passphrase[1] = '\''.code.toByte()
            key.forEachIndexed { i, byte ->
                val value = byte.toInt() and BYTE_MASK
                passphrase[2 + i * 2] = HEX[value ushr NIBBLE].code.toByte()
                passphrase[2 + i * 2 + 1] = HEX[value and NIBBLE_MASK].code.toByte()
            }
            passphrase[passphrase.size - 1] = '\''.code.toByte()
            key.fill(0)
            return passphrase
        }

        private const val HEX = "0123456789ABCDEF"
        private const val RAW_KEY_OVERHEAD = 3 // x ' and '
        private const val BYTE_MASK = 0xFF
        private const val NIBBLE = 4
        private const val NIBBLE_MASK = 0x0F

        @Provides
        fun sampleDao(database: WalletLedgerDatabase): SampleDao = database.sampleDao()
    }
}
