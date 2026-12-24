package com.hatemgalaal.walletledger.core.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hatemgalaal.walletledger.core.ui.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSheet(content: HelpContent, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = stringResource(R.string.ui_help_title, stringResource(content.screenTitle)),
                style = MaterialTheme.typography.titleLarge,
            )
            content.note?.let { note ->
                Text(
                    text = stringResource(note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            HelpSection(R.string.ui_help_what, content.whatItShows)
            HelpSection(R.string.ui_help_how, content.howToUse)
            if (content.colorsAndStates.isNotEmpty()) HelpSection(R.string.ui_help_states, content.colorsAndStates)
        }
    }
}

@Composable
private fun HelpSection(@StringRes title: Int, lines: List<Int>) {
    Spacer(Modifier.height(16.dp))
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
    lines.forEach { line ->
        Text(
            "• " + stringResource(line),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}
