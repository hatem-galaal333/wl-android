package com.hatemgalaal.walletledger.feature.settings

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

/** Navigation route of this feature; the app shell only knows this constant and [settingsScreen]. */
const val SETTINGS_ROUTE = "settings"

internal val SettingsHelp = HelpContent(
    screenTitle = R.string.settings_title,
    whatItShows = listOf(R.string.settings_help_what_1),
    howToUse = listOf(R.string.settings_help_how_1),
    note = UiR.string.ui_help_preview_note,
)

fun NavGraphBuilder.settingsScreen() {
    composable(SETTINGS_ROUTE) { SettingsScreen() }
}

/** Phase 1 placeholder; real content arrives in its phase (spec §16). */
@Composable
internal fun SettingsScreen() {
    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.settings_title), help = SettingsHelp) },
    ) { padding ->
        EmptyState(
            title = stringResource(R.string.settings_title),
            message = stringResource(UiR.string.ui_coming_soon),
            modifier = Modifier.padding(padding),
            icon = UiR.drawable.ic_settings,
        )
    }
}
