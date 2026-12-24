package com.hatemgalaal.walletledger.feature.onboarding

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hatemgalaal.walletledger.core.ui.components.HelpContent

/** G4-2 permissions screen (only the parts the sample collector needs). */
const val PERMISSIONS_ROUTE = "onboarding/permissions"

/** App picker: the apps whose notifications may be read (FR-CAP-2). */
const val CAPTURE_APPS_ROUTE = "onboarding/apps"

internal val PermissionsHelp = HelpContent(
    screenTitle = R.string.permissions_title,
    whatItShows = listOf(R.string.permissions_help_what_1, R.string.permissions_help_what_2),
    howToUse = listOf(R.string.permissions_help_how_1, R.string.permissions_help_how_2),
)

internal val AppsHelp = HelpContent(
    screenTitle = R.string.apps_title,
    whatItShows = listOf(R.string.apps_help_what_1, R.string.apps_help_what_2),
    howToUse = listOf(R.string.apps_help_how_1, R.string.apps_help_how_2),
)

fun NavGraphBuilder.onboardingScreens(onBack: () -> Unit, onOpenApps: () -> Unit) {
    composable(PERMISSIONS_ROUTE) { PermissionsScreen(onBack = onBack, onOpenApps = onOpenApps) }
    composable(CAPTURE_APPS_ROUTE) { AppsScreen(onDone = onBack) }
}
