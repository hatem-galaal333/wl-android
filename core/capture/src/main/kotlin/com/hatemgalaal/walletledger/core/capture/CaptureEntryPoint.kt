package com.hatemgalaal.walletledger.core.capture

import android.content.Context
import com.hatemgalaal.walletledger.core.domain.sample.CaptureSettings
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/** Lets the system-created receiver and service reach Hilt objects without the Hilt Gradle plugin in this library. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface CaptureEntryPoint {
    fun recorder(): SampleRecorder

    fun settings(): CaptureSettings

    companion object {
        fun from(context: Context): CaptureEntryPoint =
            EntryPointAccessors.fromApplication(context.applicationContext, CaptureEntryPoint::class.java)
    }
}
