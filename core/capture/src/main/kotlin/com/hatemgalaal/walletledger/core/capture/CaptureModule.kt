package com.hatemgalaal.walletledger.core.capture

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class CaptureModule {
    @Binds
    abstract fun captureSettings(impl: DataStoreCaptureSettings): CaptureSettings
}
