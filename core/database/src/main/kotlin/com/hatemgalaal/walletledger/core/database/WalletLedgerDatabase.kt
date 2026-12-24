package com.hatemgalaal.walletledger.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.hatemgalaal.walletledger.core.database.sample.CaptureCounterEntity
import com.hatemgalaal.walletledger.core.database.sample.SampleDao
import com.hatemgalaal.walletledger.core.database.sample.SampleEntity

/**
 * The single encrypted database of the app. Version history (every change needs a migration + test):
 * - 1 (v0.1.0): `sample`, `capture_counter`.
 */
@Database(entities = [SampleEntity::class, CaptureCounterEntity::class], version = 1, exportSchema = true)
internal abstract class WalletLedgerDatabase : RoomDatabase() {
    abstract fun sampleDao(): SampleDao

    companion object {
        const val FILE_NAME = "ledger.db"
    }
}
