package com.example.xendertalent.ui.main

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.xendertalent.R
import com.example.xendertalent.domain.model.Account
import com.example.xendertalent.ui.home.HomeRoute
import com.example.xendertalent.ui.navigation.CardsTab
import com.example.xendertalent.ui.navigation.HomeTab
import com.example.xendertalent.ui.navigation.PaymentsTab
import com.example.xendertalent.ui.navigation.ProfileTab
import com.example.xendertalent.ui.placeholder.CardsScreen
import com.example.xendertalent.ui.placeholder.PaymentsScreen
import com.example.xendertalent.ui.profile.ProfileRoute
import kotlin.reflect.KClass

enum class TopLevelTab(
    val route: Any,
    val routeClass: KClass<*>,
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(HomeTab, HomeTab::class, R.string.tab_home, Icons.Filled.Home, Icons.Outlined.Home),
    PAYMENTS(PaymentsTab, PaymentsTab::class, R.string.tab_payments, Icons.Filled.Payments, Icons.Outlined.Payments),
    CARDS(CardsTab, CardsTab::class, R.string.tab_cards, Icons.Filled.CreditCard, Icons.Outlined.CreditCard),
    PROFILE(ProfileTab, ProfileTab::class, R.string.tab_profile, Icons.Filled.Person, Icons.Outlined.Person),
}

private fun NavDestination?.isOnTab(tab: TopLevelTab): Boolean =
    this?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onAccountClick: (Account) -> Unit,
    onLoggedOut: () -> Unit,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentTab = TopLevelTab.entries.firstOrNull { currentDestination.isOnTab(it) } ?: TopLevelTab.HOME

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(if (currentTab == TopLevelTab.HOME) stringResource(R.string.app_name) else stringResource(currentTab.labelRes))
                },
            )
        },
        bottomBar = {
            NavigationBar {
                TopLevelTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navController.navigateToTab(tab) },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = null,
                            )
                        },
                        label = { Text(stringResource(tab.labelRes)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeTab,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<HomeTab> { HomeRoute(onAccountClick = onAccountClick) }
            composable<PaymentsTab> { PaymentsScreen() }
            composable<CardsTab> { CardsScreen() }
            composable<ProfileTab> { ProfileRoute(onLoggedOut = onLoggedOut) }
        }
    }
}

/**
 * Standard top-level navigation: keep a single copy of each tab, save/restore its state
 * (including its ViewModel) when switching, and let Back from any tab return to Home.
 */
private fun NavHostController.navigateToTab(tab: TopLevelTab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
