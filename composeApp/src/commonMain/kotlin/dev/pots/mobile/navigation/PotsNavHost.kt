package dev.pots.mobile.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.feature.createpot.CreatePotRoute
import dev.pots.mobile.feature.deposit.DepositRoute
import dev.pots.mobile.feature.home.HomeRoute
import dev.pots.mobile.feature.invest.InvestRoute
import dev.pots.mobile.feature.potdetail.PotDetailRoute
import dev.pots.mobile.feature.settings.SettingsRoute
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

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
                onOpenSettings = { navController.navigate(SettingsRoute) },
            )
        }
        composable<SettingsRoute> { SettingsRoute(onBack = navController::popBackStack) }
        composable<CreatePotRoute> {
            CreatePotRoute(
                onBack = navController::popBackStack,
                onCreated = { potId ->
                    // The new pot replaces the form, so "back" from it leads home.
                    navController.navigate(PotDetailRoute(potId.value)) { popUpTo<HomeRoute>() }
                },
            )
        }
        composable<PotDetailRoute> { entry ->
            val potId = entry.toRoute<PotDetailRoute>().potId
            PotDetailRoute(
                viewModel = koinViewModel { parametersOf(PotId(potId)) },
                onBack = navController::popBackStack,
                onAddMoney = { navController.navigate(DepositRoute(potId)) },
                onInvest = { navController.navigate(InvestRoute(potId)) },
            )
        }
        composable<DepositRoute> { entry ->
            val potId = entry.toRoute<DepositRoute>().potId
            DepositRoute(
                viewModel = koinViewModel { parametersOf(PotId(potId)) },
                onClose = navController::popBackStack,
            )
        }
        composable<InvestRoute> { entry ->
            val potId = entry.toRoute<InvestRoute>().potId
            InvestRoute(
                viewModel = koinViewModel { parametersOf(PotId(potId)) },
                onClose = navController::popBackStack,
            )
        }
    }
}
