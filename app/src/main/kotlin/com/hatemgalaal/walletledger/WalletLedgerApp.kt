package com.hatemgalaal.walletledger

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class WalletLedgerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Logs only in debug builds; release builds plant no tree, so nothing sensitive is ever logged.
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
    }
}
