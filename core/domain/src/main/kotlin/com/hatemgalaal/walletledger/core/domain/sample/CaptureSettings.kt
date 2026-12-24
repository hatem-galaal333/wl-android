package com.hatemgalaal.walletledger.core.domain.sample

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** Collector on/off and the apps whose notifications may be read (FR-CAP-2: the user picks them). */
interface CaptureSettings {
    val collectorEnabled: Flow<Boolean>
    val selectedApps: Flow<Set<String>>

    /** False until the user has confirmed the app list once (so pre-ticked suggestions are never used silently). */
    val appsConfirmed: Flow<Boolean>

    suspend fun isCollectorEnabled(): Boolean = collectorEnabled.first()

    suspend fun isAppSelected(packageName: String): Boolean = packageName in selectedApps.first()

    suspend fun setCollectorEnabled(enabled: Boolean)

    suspend fun setSelectedApps(packages: Set<String>)
}
