package com.hatemgalaal.walletledger.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.hatemgalaal.walletledger.R
import com.hatemgalaal.walletledger.core.ui.R as UiR
import com.hatemgalaal.walletledger.feature.dashboard.DASHBOARD_ROUTE
import com.hatemgalaal.walletledger.feature.reports.REPORTS_ROUTE
import com.hatemgalaal.walletledger.feature.settings.SETTINGS_ROUTE
import com.hatemgalaal.walletledger.feature.transactions.TRANSACTIONS_ROUTE
import com.hatemgalaal.walletledger.feature.wallets.WALLETS_ROUTE

/** The five bottom-bar tabs (spec §8). Adding a tab = one new entry here + one line in [AppNavHost]. */
enum class TopLevelDestination(
    val route: String,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    @param:DrawableRes val selectedIcon: Int,
) {
    HOME(DASHBOARD_ROUTE, R.string.nav_home, UiR.drawable.ic_home, UiR.drawable.ic_home_filled),
    TRANSACTIONS(
        TRANSACTIONS_ROUTE,
        R.string.nav_transactions,
        UiR.drawable.ic_transactions,
        UiR.drawable.ic_transactions_filled,
    ),
    WALLETS(WALLETS_ROUTE, R.string.nav_wallets, UiR.drawable.ic_wallets, UiR.drawable.ic_wallets_filled),
    REPORTS(REPORTS_ROUTE, R.string.nav_reports, UiR.drawable.ic_reports, UiR.drawable.ic_reports_filled),
    SETTINGS(SETTINGS_ROUTE, R.string.nav_settings, UiR.drawable.ic_settings, UiR.drawable.ic_settings_filled),
}
