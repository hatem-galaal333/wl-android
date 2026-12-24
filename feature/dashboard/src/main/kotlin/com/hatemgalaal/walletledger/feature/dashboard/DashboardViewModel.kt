package com.hatemgalaal.walletledger.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hatemgalaal.walletledger.core.domain.sample.CaptureSettings
import com.hatemgalaal.walletledger.core.domain.sample.SampleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Null while loading. */
internal data class CollectorStatus(val enabled: Boolean, val samples: Int)

@HiltViewModel
internal class DashboardViewModel @Inject constructor(settings: CaptureSettings, repository: SampleRepository) :
    ViewModel() {
    val collector: StateFlow<CollectorStatus?> =
        combine(settings.collectorEnabled, repository.observeStats()) { enabled, stats ->
            CollectorStatus(enabled, stats.total)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
