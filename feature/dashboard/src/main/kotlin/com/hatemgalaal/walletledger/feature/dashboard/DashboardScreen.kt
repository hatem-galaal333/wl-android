package com.hatemgalaal.walletledger.feature.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hatemgalaal.walletledger.core.ui.R as UiR
import com.hatemgalaal.walletledger.core.ui.components.AppTopBar
import com.hatemgalaal.walletledger.core.ui.components.EmptyState
import com.hatemgalaal.walletledger.core.ui.components.HelpContent

/** Navigation route of this feature; the app shell only knows this constant and [dashboardScreen]. */
const val DASHBOARD_ROUTE = "dashboard"

internal val DashboardHelp = HelpContent(
    screenTitle = R.string.dashboard_title,
    whatItShows = listOf(R.string.dashboard_help_what_1, R.string.dashboard_help_what_2),
    howToUse = listOf(R.string.dashboard_help_how_1, R.string.dashboard_help_how_2),
    note = UiR.string.ui_help_preview_note,
)

fun NavGraphBuilder.dashboardScreen(onOpenSamples: () -> Unit) {
    composable(DASHBOARD_ROUTE) { DashboardScreen(onOpenSamples) }
}

/** v0.1: the collector status card; balances and transactions arrive in their phase (spec §16). */
@Composable
internal fun DashboardScreen(onOpenSamples: () -> Unit) {
    // Home is the first screen at app start. The card opens the encrypted database, which costs CPU, so it is
    // composed only after the first frame is drawn (the emulator test measured +0.5 s cold start otherwise).
    var firstFrameDrawn by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        firstFrameDrawn = true
    }
    Scaffold(topBar = {
        AppTopBar(title = stringResource(R.string.dashboard_title), help = DashboardHelp)
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (firstFrameDrawn) CollectorStatusCard(onOpenSamples)
            EmptyState(
                title = stringResource(R.string.dashboard_empty_title),
                message = stringResource(R.string.dashboard_empty_message),
                modifier = Modifier.weight(1f),
                icon = UiR.drawable.ic_home,
            )
        }
    }
}

@Composable
private fun CollectorStatusCard(onOpen: () -> Unit, viewModel: DashboardViewModel = hiltViewModel()) {
    val collector by viewModel.collector.collectAsStateWithLifecycle()
    collector?.let { CollectorCard(it, onOpen) }
}

@Composable
private fun CollectorCard(status: CollectorStatus, onOpen: () -> Unit) {
    val container = if (status.enabled) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    Card(
        onClick = onOpen,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = container),
            leadingContent = { Icon(painterResource(UiR.drawable.ic_science), contentDescription = null) },
            supportingContent = {
                Text(
                    pluralStringResource(
                        R.plurals.dashboard_collector_samples,
                        status.samples,
                        status.samples.toString(),
                    ),
                )
            },
            trailingContent = { Icon(painterResource(UiR.drawable.ic_chevron), contentDescription = null) },
        ) {
            Text(
                stringResource(
                    if (status.enabled) R.string.dashboard_collector_on else R.string.dashboard_collector_off,
                ),
            )
        }
    }
}
