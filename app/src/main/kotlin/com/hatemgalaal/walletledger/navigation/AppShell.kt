package com.hatemgalaal.walletledger.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hatemgalaal.walletledger.feature.dashboard.DASHBOARD_ROUTE
import com.hatemgalaal.walletledger.feature.dashboard.dashboardScreen
import com.hatemgalaal.walletledger.feature.onboarding.CAPTURE_APPS_ROUTE
import com.hatemgalaal.walletledger.feature.onboarding.PERMISSIONS_ROUTE
import com.hatemgalaal.walletledger.feature.onboarding.onboardingScreens
import com.hatemgalaal.walletledger.feature.reports.reportsScreen
import com.hatemgalaal.walletledger.feature.samples.SAMPLES_ROUTE
import com.hatemgalaal.walletledger.feature.samples.samplesScreen
import com.hatemgalaal.walletledger.feature.settings.settingsScreen
import com.hatemgalaal.walletledger.feature.transactions.transactionsScreen
import com.hatemgalaal.walletledger.feature.wallets.walletsScreen

/** App frame: the bottom bar plus the navigation graph. Feature screens own their own top bars. */
@Composable
fun AppShell() {
    val navController = rememberNavController()
    Scaffold(bottomBar = { BottomBar(navController) }) { padding ->
        Box(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            AppNavHost(navController)
        }
    }
}

@Composable
private fun AppNavHost(navController: NavHostController) {
    // Features never call each other; the shell turns their callbacks into navigation (ADR-010).
    val back: () -> Unit = { navController.popBackStack() }
    val openSamples: () -> Unit = { navController.navigate(SAMPLES_ROUTE) { launchSingleTop = true } }
    val openPermissions: () -> Unit = { navController.navigate(PERMISSIONS_ROUTE) { launchSingleTop = true } }
    val openApps: () -> Unit = { navController.navigate(CAPTURE_APPS_ROUTE) { launchSingleTop = true } }
    NavHost(navController = navController, startDestination = DASHBOARD_ROUTE) {
        dashboardScreen(onOpenSamples = openSamples)
        transactionsScreen()
        walletsScreen()
        reportsScreen()
        settingsScreen(onOpenSamples = openSamples, onOpenPermissions = openPermissions)
        samplesScreen(onBack = back, onOpenPermissions = openPermissions, onOpenApps = openApps)
        onboardingScreens(onBack = back, onOpenApps = openApps)
    }
}

@Composable
private fun BottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = backStackEntry?.destination
    // With very large system fonts five labels cannot fit; show only the selected tab's label then.
    val showAllLabels = LocalDensity.current.fontScale < LARGE_FONT_SCALE
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val selected = current?.hierarchy?.any { it.route == destination.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(if (selected) destination.selectedIcon else destination.icon),
                        // The label names the tab; when it is hidden, the icon must name it for TalkBack.
                        contentDescription = if (showAllLabels || selected) null else stringResource(destination.label),
                    )
                },
                alwaysShowLabel = showAllLabels,
                label = {
                    // One line always: long labels (e.g. "Transactions") must not wrap under the icon.
                    Text(
                        text = stringResource(destination.label),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}

/** System font scale from which only the selected bottom-bar label is shown. */
private const val LARGE_FONT_SCALE = 1.3f
