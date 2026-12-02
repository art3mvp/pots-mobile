package dev.pots.mobile.feature

import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.pots.mobile.ComposeHostRule
import dev.pots.mobile.designsystem.theme.PotsTheme
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.feature.home.HomeScreen
import dev.pots.mobile.feature.home.HomeUiState
import dev.pots.mobile.ui.Failure
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HomeScreenTest {
    @get:Rule
    val host = ComposeHostRule()

    private var retried = 0
    private var created = 0
    private var settingsOpened = 0
    private val opened = mutableListOf<PotId>()

    @Test
    fun showsTheTotalAndOpensThePotThatIsTapped() {
        show(Samples.homeWithPots)

        host.compose.onNodeWithText("£12,480.00").assertExists()
        host.compose
            .onNodeWithContentDescription("Japan trip, Cautious, worth £3,000.00 of a £4,000.00 goal")
            .performClick()

        assertEquals(listOf(PotId("p2")), opened)
    }

    @Test
    fun anAccountWithoutPotsInvitesToCreateTheFirstOne() {
        show(Samples.homeWithoutPots)

        host.compose.onNodeWithText("No pots yet").assertExists()
        host.compose.onNodeWithText("Create your first pot").performClick()

        assertEquals(1, created)
    }

    @Test
    fun aFailureOffersToTryAgain() {
        show(HomeUiState.Error(Failure.Unavailable))

        host.compose.onNodeWithText("Try again").performClick()

        assertEquals(1, retried)
    }

    @Test
    fun theSettingsAreReachableEvenWhenTheBackendIsNot() {
        show(HomeUiState.Error(Failure.Offline))

        host.compose.onNodeWithText("Settings").performClick()

        assertEquals(1, settingsOpened)
    }

    private fun show(state: HomeUiState) {
        host.compose.setContent {
            PotsTheme {
                HomeScreen(
                    state = state,
                    onRetry = { retried++ },
                    onCreatePot = { created++ },
                    onOpenPot = { opened += it },
                    onOpenSettings = { settingsOpened++ },
                )
            }
        }
    }
}
