package dev.pots.mobile.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.pots.mobile.feature.home.HomeRoute
import dev.pots.mobile.ui.ComingSoonScreen

/** Every screen of an open account and how to get from one to another. */
@Composable
fun PotsNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = HomeRoute, modifier = modifier) {
        composable<HomeRoute> {
            HomeRoute(
                onCreatePot = { navController.navigate(CreatePotRoute) },
                onOpenPot = { potId -> navController.navigate(PotDetailRoute(potId.value)) },
            )
        }
        composable<CreatePotRoute> {
            ComingSoonScreen(onBack = navController::popBackStack)
        }
        composable<PotDetailRoute> {
            ComingSoonScreen(onBack = navController::popBackStack)
        }
    }
}
