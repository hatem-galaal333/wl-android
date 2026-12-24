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
            val factory = SupportOpenHelperFactory(keys.databaseKey())
            return Room.databaseBuilder(context, WalletLedgerDatabase::class.java, WalletLedgerDatabase.FILE_NAME)
                .openHelperFactory(factory)
                .build()
        }

        @Provides
        fun sampleDao(database: WalletLedgerDatabase): SampleDao = database.sampleDao()
    }
}
