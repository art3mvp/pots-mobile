package dev.pots.mobile.feature

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import dev.pots.mobile.designsystem.theme.PotsTheme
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

/**
 * Renders every screen in its main states. `verifyRoborazziAndroidHostTest` compares the result
 * with the reference images under `src/androidHostTest/screenshots`, and
 * `recordRoborazziAndroidHostTest` replaces them.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xhdpi")
class ScreenScreenshotTest {
    @Test
    fun welcome() =
        capture("welcome_light") {
            WelcomeScreen(state = WelcomeUiState(), onSelect = {}, onOpenAccount = {})
        }

    @Test
    fun welcomeAfterAFailure() =
        capture("welcome_failure_dark", darkTheme = true) {
            WelcomeScreen(
                state = WelcomeUiState(selectedType = AccountType.GIA, failure = Failure.Offline),
                onSelect = {},
                onOpenAccount = {},
            )
        }

    @Test
    fun homeWithoutPots() = capture("home_empty_light") { Home(Samples.homeWithoutPots) }

    @Test
    fun homeWithPots() = capture("home_pots_light") { Home(Samples.homeWithPots) }

    @Test
    fun homeWithPotsInTheDarkTheme() = capture("home_pots_dark", darkTheme = true) { Home(Samples.homeWithPots) }

    @Test
    fun homeAfterAFailure() = capture("home_failure_light") { Home(HomeUiState.Error(Failure.Unavailable)) }

    @Composable
    private fun Home(state: HomeUiState) {
        HomeScreen(state = state, onRetry = {}, onCreatePot = {}, onOpenPot = {})
    }

    private fun capture(
        name: String,
        darkTheme: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        captureRoboImage(
            filePath = "src/androidHostTest/screenshots/$name.png",
            roborazziOptions = Options,
        ) {
            PotsTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    content()
                }
            }
        }
    }

    private companion object {
        /** Tolerates the small anti-aliasing differences between machines. */
        val Options =
            RoborazziOptions(
                compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.001f),
            )
    }
}
