package com.hatemgalaal.walletledger.feature.samples

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hatemgalaal.walletledger.core.ui.components.HelpContent

/** Navigation route of this feature; the app shell only knows this constant and [samplesScreen]. */
const val SAMPLES_ROUTE = "samples"

internal val SamplesHelp = HelpContent(
    screenTitle = R.string.samples_title,
    whatItShows = listOf(R.string.samples_help_what_1, R.string.samples_help_what_2, R.string.samples_help_what_3),
    howToUse = listOf(R.string.samples_help_how_1, R.string.samples_help_how_2, R.string.samples_help_how_3),
)

/** Other screens are reached through callbacks so this module never depends on another feature (ADR-010). */
fun NavGraphBuilder.samplesScreen(onBack: () -> Unit, onOpenPermissions: () -> Unit, onOpenApps: () -> Unit) {
    composable(SAMPLES_ROUTE) {
        SamplesScreen(onBack = onBack, onOpenPermissions = onOpenPermissions, onOpenApps = onOpenApps)
    }
}
