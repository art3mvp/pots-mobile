package dev.pots.mobile.feature

import androidx.compose.runtime.Composable
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.feature.home.HomeScreen
import dev.pots.mobile.feature.home.HomeUiState
import dev.pots.mobile.feature.welcome.WelcomeScreen
import dev.pots.mobile.feature.welcome.WelcomeUiState
import dev.pots.mobile.ui.Failure
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The welcome and home screens in their main states. See [capture]. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xhdpi")
class HomeScreenshotTest {
    @Test
    fun welcome() =
        capture("welcome_light") {
            WelcomeScreen(state = WelcomeUiState(), onSelect = {}, onOpenAccount = {}, onOpenSettings = {})
        }

    @Test
    fun welcomeAfterAFailure() =
        capture("welcome_failure_dark", darkTheme = true) {
            WelcomeScreen(
                state = WelcomeUiState(selectedType = AccountType.GIA, failure = Failure.Offline),
                onSelect = {},
                onOpenAccount = {},
                onOpenSettings = {},
            )
        }

    @Test
    fun homeWithoutPots() = capture("home_empty_light") { Home(Samples.homeWithoutPots) }

    @Test
    fun homeWithPots() = capture("home_pots_light") { Home(Samples.homeWithPots) }

    @Test
    fun homeWithPotsInTheDarkTheme() = capture("home_pots_dark", darkTheme = true) { Home(Samples.homeWithPots) }

    @Test
    fun homeWithTheLargestText() = capture("home_pots_large_text", fontScale = 2f) { Home(Samples.homeWithPots) }

    @Test
    fun homeAfterAFailure() = capture("home_failure_light") { Home(HomeUiState.Error(Failure.Unavailable)) }

    @Composable
    private fun Home(state: HomeUiState) {
        HomeScreen(state = state, onRetry = {}, onCreatePot = {}, onOpenPot = {}, onOpenSettings = {})
    }
}
