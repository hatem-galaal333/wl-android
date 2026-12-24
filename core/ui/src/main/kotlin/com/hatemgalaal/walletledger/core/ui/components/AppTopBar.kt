package com.hatemgalaal.walletledger.core.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.hatemgalaal.walletledger.core.ui.R

/**
 * Top bar used by every screen. Screens opened from another screen pass [onBack] to get the back arrow.
 * It always shows the help icon (؟) that opens the page help sheet (FR-HLP-1).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    help: HelpContent,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    var showHelp by rememberSaveable { mutableStateOf(false) }
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.ui_back),
                    )
                }
            }
        },
        actions = {
            actions()
            IconButton(onClick = { showHelp = true }) {
                Icon(
                    painter = painterResource(R.drawable.ic_help),
                    contentDescription = stringResource(R.string.ui_help),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        },
    )
    if (showHelp) HelpSheet(content = help, onDismiss = { showHelp = false })
}
