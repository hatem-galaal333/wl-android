package com.hatemgalaal.walletledger.feature.settings

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hatemgalaal.walletledger.core.ui.R as UiR
import com.hatemgalaal.walletledger.core.ui.components.AppTopBar
import com.hatemgalaal.walletledger.core.ui.components.HelpContent

/** Navigation route of this feature; the app shell only knows this constant and [settingsScreen]. */
const val SETTINGS_ROUTE = "settings"

internal val SettingsHelp = HelpContent(
    screenTitle = R.string.settings_title,
    whatItShows = listOf(R.string.settings_help_what_1),
    howToUse = listOf(R.string.settings_help_how_1),
)

/** Rows open screens of other features through callbacks, so this module depends on none of them (ADR-010). */
fun NavGraphBuilder.settingsScreen(onOpenSamples: () -> Unit, onOpenPermissions: () -> Unit) {
    composable(SETTINGS_ROUTE) { SettingsScreen(onOpenSamples, onOpenPermissions) }
}

@Composable
internal fun SettingsScreen(onOpenSamples: () -> Unit, onOpenPermissions: () -> Unit) {
    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.settings_title), help = SettingsHelp) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            SettingsRow(
                UiR.drawable.ic_science,
                R.string.settings_samples,
                R.string.settings_samples_hint,
                onOpenSamples,
            )
            HorizontalDivider()
            SettingsRow(
                UiR.drawable.ic_shield,
                R.string.settings_permissions,
                R.string.settings_permissions_hint,
                onOpenPermissions,
            )
            HorizontalDivider()
            Text(
                stringResource(R.string.settings_more_later),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Composable
private fun SettingsRow(@DrawableRes icon: Int, @StringRes title: Int, @StringRes hint: Int, onClick: () -> Unit) {
    ListItem(
        onClick = onClick,
        leadingContent = {
            Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        },
        supportingContent = { Text(stringResource(hint)) },
        trailingContent = { Icon(painterResource(UiR.drawable.ic_chevron), contentDescription = null) },
    ) { Text(stringResource(title)) }
}
