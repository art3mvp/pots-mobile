package dev.pots.mobile.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.pots.mobile.feature.settings.SettingsRoute
import dev.pots.mobile.feature.welcome.WelcomeRoute

/**
 * The screens before an account is open: the welcome screen, and the settings, so a phone can be
 * pointed at its backend before the first request.
 */
@Composable
fun WelcomeNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = WelcomeRoute, modifier = modifier) {
        composable<WelcomeRoute> { WelcomeRoute(onOpenSettings = { navController.navigate(SettingsRoute) }) }
        composable<SettingsRoute> { SettingsRoute(onBack = navController::popBackStack) }
    }
}
