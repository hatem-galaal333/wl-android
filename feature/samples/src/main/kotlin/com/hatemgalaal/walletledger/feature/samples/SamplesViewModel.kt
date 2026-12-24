package com.hatemgalaal.walletledger.feature.samples

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hatemgalaal.walletledger.core.domain.sample.CaptureSettings
import com.hatemgalaal.walletledger.core.domain.sample.Sample
import com.hatemgalaal.walletledger.core.domain.sample.SampleRepository
import com.hatemgalaal.walletledger.core.domain.sample.SampleStats
import com.hatemgalaal.walletledger.core.domain.time.Clock
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class SamplesUiState(
    val loading: Boolean = true,
    val enabled: Boolean = true,
    val selectedApps: Int = 0,
    val stats: SampleStats = SampleStats.EMPTY,
    val latest: List<Sample> = emptyList(),
    val busy: Boolean = false,
)

internal sealed interface SamplesEvent {
    data class Share(val uri: Uri) : SamplesEvent
    data object ExportFailed : SamplesEvent
    data object Deleted : SamplesEvent
}

@HiltViewModel
internal class SamplesViewModel @Inject constructor(
    private val repository: SampleRepository,
    private val settings: CaptureSettings,
    private val exporter: SampleExporter,
    private val clock: Clock,
) : ViewModel() {
    private val busy = MutableStateFlow(false)
    private val events = Channel<SamplesEvent>(Channel.BUFFERED)
    val eventFlow: Flow<SamplesEvent> = events.receiveAsFlow()

    val state: StateFlow<SamplesUiState> = combine(
        settings.collectorEnabled,
        settings.selectedApps,
        repository.observeStats(),
        repository.observeLatest(LATEST_COUNT),
        busy,
    ) { enabled, apps, stats, latest, isBusy ->
        SamplesUiState(false, enabled, apps.size, stats, latest, isBusy)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), SamplesUiState())

    fun setEnabled(enabled: Boolean) {
        viewModelScope.launch { settings.setCollectorEnabled(enabled) }
    }

    fun export() = runBusy {
        val today = clock.now().atZone(ZoneId.systemDefault()).toLocalDate()
        val event = try {
            SamplesEvent.Share(exporter.export(repository.all(), today))
        } catch (_: IOException) {
            SamplesEvent.ExportFailed
        } catch (_: IllegalStateException) {
            SamplesEvent.ExportFailed
        }
        events.send(event)
    }

    fun deleteAll() = runBusy {
        repository.deleteAll()
        events.send(SamplesEvent.Deleted)
    }

    /** One action at a time: buttons are disabled while it runs (standards §7, no double export or delete). */
    private fun runBusy(block: suspend () -> Unit) {
        if (busy.value) return
        busy.value = true
        viewModelScope.launch {
            try {
                block()
            } finally {
                busy.value = false
            }
        }
    }

    private companion object {
        const val LATEST_COUNT = 30
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
