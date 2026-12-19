package com.example.xendertalent.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.xendertalent.ui.account.AccountDetailsRoute
import com.example.xendertalent.ui.login.LoginRoute
import com.example.xendertalent.ui.main.MainScreen

@Composable
fun BankingNavHost(startDestination: Any, modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {
        composable<LoginDestination> {
            LoginRoute(
                onLoggedIn = {
                    navController.navigate(MainDestination) {
                        popUpTo<LoginDestination> { inclusive = true }
                    }
                },
            )
        }

        composable<MainDestination> {
            MainScreen(
                onAccountClick = { account -> navController.navigate(AccountDetailsDestination(account.id)) },
                onLoggedOut = {
                    navController.navigate(LoginDestination) {
                        popUpTo<MainDestination> { inclusive = true }
                    }
                },
            )
        }

        composable<AccountDetailsDestination> {
            AccountDetailsRoute(onBack = { navController.popBackStack() })
        }
    }
}
