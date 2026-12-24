package com.hatemgalaal.walletledger.di

import com.hatemgalaal.walletledger.core.domain.time.Clock
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Instant

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    /** Real time for the app; tests pass a fixed [Clock] instead. */
    @Provides
    fun clock(): Clock = Clock { Instant.now() }
}
