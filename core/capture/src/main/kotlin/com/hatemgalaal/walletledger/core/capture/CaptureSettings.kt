package com.hatemgalaal.walletledger.core.capture

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.captureStore: DataStore<Preferences> by preferencesDataStore(name = "capture_settings")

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

@Singleton
internal class DataStoreCaptureSettings @Inject constructor(@param:ApplicationContext private val context: Context) :
    CaptureSettings {
    override val collectorEnabled: Flow<Boolean> = context.captureStore.data.map { it[COLLECTOR_ENABLED] ?: true }
    override val selectedApps: Flow<Set<String>> = context.captureStore.data.map { it[SELECTED_APPS].orEmpty() }
    override val appsConfirmed: Flow<Boolean> = context.captureStore.data.map { it[APPS_CONFIRMED] ?: false }

    override suspend fun setCollectorEnabled(enabled: Boolean) {
        context.captureStore.edit { it[COLLECTOR_ENABLED] = enabled }
    }

    override suspend fun setSelectedApps(packages: Set<String>) {
        context.captureStore.edit {
            it[SELECTED_APPS] = packages
            it[APPS_CONFIRMED] = true
        }
    }

    private companion object {
        val COLLECTOR_ENABLED = booleanPreferencesKey("collector_enabled")
        val SELECTED_APPS = stringSetPreferencesKey("selected_apps")
        val APPS_CONFIRMED = booleanPreferencesKey("apps_confirmed")
    }
}
