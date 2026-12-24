package com.hatemgalaal.walletledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hatemgalaal.walletledger.core.ui.theme.WalletLedgerTheme
import com.hatemgalaal.walletledger.navigation.AppShell
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { WalletLedgerTheme { AppShell() } }
    }
}
