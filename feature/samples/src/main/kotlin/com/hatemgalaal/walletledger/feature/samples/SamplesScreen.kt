package com.hatemgalaal.walletledger.feature.samples

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hatemgalaal.walletledger.core.domain.sample.MessageSource
import com.hatemgalaal.walletledger.core.domain.sample.Sample
import com.hatemgalaal.walletledger.core.domain.sample.SampleStats
import com.hatemgalaal.walletledger.core.ui.R as UiR
import com.hatemgalaal.walletledger.core.ui.access.rememberCaptureAccess
import com.hatemgalaal.walletledger.core.ui.components.AppTopBar
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle

/** G5-4: the sample collector (v0.1). Shows only masked text; the clear text was never stored. */
@Composable
internal fun SamplesScreen(
    onBack: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenApps: () -> Unit,
    viewModel: SamplesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val shareTitle = stringResource(R.string.samples_share_title)
    val exportFailed = stringResource(R.string.samples_export_failed)
    val deleted = stringResource(R.string.samples_deleted)
    LaunchedEffect(viewModel) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is SamplesEvent.Share -> {
                    val send = Intent(Intent.ACTION_SEND)
                        .setType("text/plain")
                        .putExtra(Intent.EXTRA_STREAM, event.uri)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    context.startActivity(Intent.createChooser(send, shareTitle))
                }
                SamplesEvent.ExportFailed -> snackbar.showSnackbar(exportFailed)
                SamplesEvent.Deleted -> snackbar.showSnackbar(deleted)
            }
        }
    }
    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.samples_title), help = SamplesHelp, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        SamplesContent(
            state = state,
            actions = SamplesActions(
                setEnabled = viewModel::setEnabled,
                export = viewModel::export,
                deleteAll = viewModel::deleteAll,
                openPermissions = onOpenPermissions,
                openApps = onOpenApps,
            ),
            contentPadding = padding,
        )
    }
}

internal class SamplesActions(
    val setEnabled: (Boolean) -> Unit,
    val export: () -> Unit,
    val deleteAll: () -> Unit,
    val openPermissions: () -> Unit,
    val openApps: () -> Unit,
)

@Composable
internal fun SamplesContent(state: SamplesUiState, actions: SamplesActions, contentPadding: PaddingValues) {
    val access = rememberCaptureAccess()
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { CollectorSwitchCard(state.enabled, active = state.enabled && access.complete, actions.setEnabled) }
        if (!access.complete) item { MissingAccessCard(actions.openPermissions) }
        item { AppsRow(state.selectedApps, actions.openApps) }
        item { Counters(state.stats) }
        item { ActionButtons(hasSamples = state.stats.total > 0, busy = state.busy, actions) }
        item {
            Text(
                stringResource(R.string.samples_latest),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp).semantics { heading() },
            )
        }
        if (state.latest.isEmpty() && !state.loading) {
            item { Text(stringResource(R.string.samples_none), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(state.latest, key = { it.id }) { SampleCard(it) }
        item { PrivacyNote() }
    }
}

@Composable
private fun CollectorSwitchCard(enabled: Boolean, active: Boolean, onChange: (Boolean) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.samples_switch_title), style = MaterialTheme.typography.titleMedium)
                val status = when {
                    !enabled -> R.string.samples_status_off
                    active -> R.string.samples_status_on
                    else -> R.string.samples_status_waiting
                }
                Text(stringResource(status), style = MaterialTheme.typography.bodyMedium)
            }
            Switch(checked = enabled, onCheckedChange = onChange)
        }
    }
}

@Composable
private fun MissingAccessCard(onOpen: () -> Unit) {
    // Text and button are stacked, so the message keeps the full width even with the largest system font.
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(UiR.drawable.ic_warning), contentDescription = null)
                Text(
                    stringResource(R.string.samples_missing_access),
                    modifier = Modifier.padding(start = 12.dp, end = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            TextButton(onClick = onOpen, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.samples_grant))
            }
        }
    }
}

@Composable
private fun AppsRow(count: Int, onOpen: () -> Unit) {
    Card {
        ListItem(
            onClick = onOpen,
            leadingContent = { Icon(painterResource(UiR.drawable.ic_apps), contentDescription = null) },
            supportingContent = {
                Text(
                    if (count == 0) {
                        stringResource(R.string.samples_apps_none)
                    } else {
                        pluralStringResource(R.plurals.samples_apps_count, count, count.toString())
                    },
                )
            },
            trailingContent = { Icon(painterResource(UiR.drawable.ic_chevron), contentDescription = null) },
        ) { Text(stringResource(R.string.samples_apps_title)) }
    }
}

@Composable
private fun Counters(stats: SampleStats) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CounterTile(R.string.samples_count_total, stats.total, Modifier.weight(1f))
            CounterTile(R.string.samples_count_blocked, stats.blockedSensitive, Modifier.weight(1f), warn = true)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CounterTile(R.string.samples_count_sms, stats.sms, Modifier.weight(1f))
            CounterTile(R.string.samples_count_notifications, stats.notifications, Modifier.weight(1f))
        }
    }
}

@Composable
private fun CounterTile(label: Int, value: Int, modifier: Modifier, warn: Boolean = false) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(
                value.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = if (warn) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
            )
            Text(stringResource(label), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ActionButtons(hasSamples: Boolean, busy: Boolean, actions: SamplesActions) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = actions.export, enabled = hasSamples && !busy, modifier = Modifier.fillMaxWidth()) {
            Icon(painterResource(UiR.drawable.ic_export), contentDescription = null, Modifier.size(18.dp))
            Text(stringResource(R.string.samples_export), Modifier.padding(start = 8.dp))
        }
        OutlinedButton(
            onClick = { confirmDelete = true },
            enabled = hasSamples && !busy,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Icon(painterResource(UiR.drawable.ic_delete), contentDescription = null, Modifier.size(18.dp))
            Text(stringResource(R.string.samples_delete_all), Modifier.padding(start = 8.dp))
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.samples_delete_title)) },
            text = { Text(stringResource(R.string.samples_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    actions.deleteAll()
                }) { Text(stringResource(R.string.samples_delete_confirm), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(UiR.string.ui_cancel)) }
            },
        )
    }
}

@Composable
private fun SampleCard(sample: Sample) {
    val locale = LocalLocale.current.platformLocale
    // Western digits always (project rule), month names in the app language.
    val formatter = remember(locale) {
        DateTimeFormatter.ofPattern("d MMM  HH:mm", locale).withDecimalStyle(DecimalStyle.STANDARD)
    }
    val sender = rememberSenderName(sample)
    val sourceIcon = if (sample.source == MessageSource.SMS) UiR.drawable.ic_sms else UiR.drawable.ic_notification
    val sourceLabel = if (sample.source ==
        MessageSource.SMS
    ) {
        R.string.samples_source_sms
    } else {
        R.string.samples_source_app
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(sourceIcon),
                    contentDescription = stringResource(sourceLabel),
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    sender,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    formatter.format(sample.receivedAt.atZone(ZoneId.systemDefault())),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                sample.maskedText,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = MAX_TEXT_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Notifications are stored by package name; people know the app by its name, so show that when installed. */
@Composable
private fun rememberSenderName(sample: Sample): String {
    val context = LocalContext.current
    return remember(sample.sender, sample.source) {
        if (sample.source != MessageSource.NOTIFICATION) return@remember sample.sender
        runCatching {
            val pm = context.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(sample.sender, 0)).toString()
        }.getOrDefault(sample.sender)
    }
}

@Composable
private fun PrivacyNote() {
    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.Top) {
        Icon(
            painterResource(UiR.drawable.ic_shield),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            stringResource(R.string.samples_privacy_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

private const val MAX_TEXT_LINES = 4
