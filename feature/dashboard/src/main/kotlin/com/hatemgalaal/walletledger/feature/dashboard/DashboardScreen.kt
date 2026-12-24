package com.hatemgalaal.walletledger.feature.dashboard

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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

fun NavGraphBuilder.dashboardScreen() {
    composable(DASHBOARD_ROUTE) { DashboardScreen() }
}

/** Phase 1 placeholder; real content arrives in its phase (spec §16). */
@Composable
internal fun DashboardScreen() {
    Scaffold(topBar = {
        AppTopBar(title = stringResource(R.string.dashboard_title), help = DashboardHelp)
    }) { padding ->
        EmptyState(
            title = stringResource(R.string.dashboard_empty_title),
            message = stringResource(R.string.dashboard_empty_message),
            modifier = Modifier.padding(padding),
            icon = UiR.drawable.ic_home,
        )
    }
}
