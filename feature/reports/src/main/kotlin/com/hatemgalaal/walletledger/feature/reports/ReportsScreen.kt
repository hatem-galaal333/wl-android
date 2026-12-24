package com.hatemgalaal.walletledger.feature.reports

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

/** Navigation route of this feature; the app shell only knows this constant and [reportsScreen]. */
const val REPORTS_ROUTE = "reports"

internal val ReportsHelp = HelpContent(
    screenTitle = R.string.reports_title,
    whatItShows = listOf(R.string.reports_help_what_1),
    howToUse = listOf(R.string.reports_help_how_1),
    note = UiR.string.ui_help_preview_note,
)

fun NavGraphBuilder.reportsScreen() {
    composable(REPORTS_ROUTE) { ReportsScreen() }
}

/** Phase 1 placeholder; real content arrives in its phase (spec §16). */
@Composable
internal fun ReportsScreen() {
    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.reports_title), help = ReportsHelp) },
    ) { padding ->
        EmptyState(
            title = stringResource(R.string.reports_title),
            message = stringResource(UiR.string.ui_coming_soon),
            modifier = Modifier.padding(padding),
            icon = UiR.drawable.ic_reports,
        )
    }
}
