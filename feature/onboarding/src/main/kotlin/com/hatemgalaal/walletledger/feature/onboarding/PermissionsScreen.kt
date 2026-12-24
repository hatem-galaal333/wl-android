package com.hatemgalaal.walletledger.feature.onboarding

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hatemgalaal.walletledger.core.ui.R as UiR
import com.hatemgalaal.walletledger.core.ui.access.rememberCaptureAccess
import com.hatemgalaal.walletledger.core.ui.components.AppTopBar

/** Asks only for what the collector needs, each with its reason (spec §12.3). */
@Composable
internal fun PermissionsScreen(onBack: () -> Unit, onOpenApps: () -> Unit) {
    val context = LocalContext.current
    val access = rememberCaptureAccess()
    // After one refusal Android may stop showing its dialog, so the button then opens the app's settings.
    var askedSms by rememberSaveable { mutableStateOf(false) }
    val smsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        askedSms = true
    }
    Scaffold(
        topBar = {
            AppTopBar(title = stringResource(R.string.permissions_title), help = PermissionsHelp, onBack = onBack)
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.permissions_intro), style = MaterialTheme.typography.bodyMedium)
            PermissionCard(
                item = SmsPermission,
                allowed = access.smsAllowed,
                buttonText = if (askedSms) R.string.permissions_open_app_settings else R.string.permissions_allow,
                onClick = {
                    if (askedSms) context.openAppDetails() else smsLauncher.launch(Manifest.permission.RECEIVE_SMS)
                },
            )
            PermissionCard(
                item = NotificationPermission,
                allowed = access.notificationsAllowed,
                buttonText = R.string.permissions_open_settings,
                onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
            )
            if (!access.complete) RestrictedSettingsGuide(onOpen = { context.openAppDetails() })
            OutlinedButton(onClick = onOpenApps, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.permissions_choose_apps))
            }
            NotAskedNote()
        }
    }
}

/** What one permission is and why it is asked. */
private class PermissionItem(
    @param:DrawableRes val icon: Int,
    @param:StringRes val title: Int,
    @param:StringRes val reason: Int,
)

private val SmsPermission =
    PermissionItem(UiR.drawable.ic_sms, R.string.permissions_sms_title, R.string.permissions_sms_reason)
private val NotificationPermission = PermissionItem(
    UiR.drawable.ic_notification,
    R.string.permissions_notifications_title,
    R.string.permissions_notifications_reason,
)

@Composable
private fun NotAskedNote() {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            painterResource(UiR.drawable.ic_shield),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            stringResource(R.string.permissions_not_asked),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun PermissionCard(item: PermissionItem, allowed: Boolean, @StringRes buttonText: Int, onClick: () -> Unit) {
    Card {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(item.icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    stringResource(item.title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                )
            }
            Text(stringResource(item.reason), style = MaterialTheme.typography.bodyMedium)
            if (allowed) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(UiR.drawable.ic_check_circle),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        stringResource(UiR.string.ui_allowed),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            } else {
                Button(onClick = onClick) { Text(stringResource(buttonText)) }
            }
        }
    }
}

@Composable
private fun RestrictedSettingsGuide(onOpen: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(UiR.drawable.ic_info), contentDescription = null)
                Text(
                    stringResource(R.string.permissions_restricted_title),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
            listOf(
                R.string.permissions_restricted_step_1,
                R.string.permissions_restricted_step_2,
                R.string.permissions_restricted_step_3,
            ).forEach { Text(stringResource(it), style = MaterialTheme.typography.bodyMedium) }
            OutlinedButton(onClick = onOpen) { Text(stringResource(R.string.permissions_open_app_info)) }
        }
    }
}

private fun Context.openAppDetails() {
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
}
