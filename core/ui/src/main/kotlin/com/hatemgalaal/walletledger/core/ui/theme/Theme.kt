package com.hatemgalaal.walletledger.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/** The only theme of the app. Every screen is wrapped in it, so a colour change is made here once. */
@Composable
fun WalletLedgerTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalMoneyColors provides if (darkTheme) DarkMoneyColors else LightMoneyColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            content = content,
        )
    }
}

object WalletLedgerThemeExtras {
    val moneyColors: MoneyColors
        @Composable get() = LocalMoneyColors.current
}
