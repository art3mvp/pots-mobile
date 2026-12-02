package dev.pots.mobile.feature

import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.pots.mobile.ComposeHostRule
import dev.pots.mobile.designsystem.theme.PotsTheme
import dev.pots.mobile.feature.potdetail.PotDetailScreen
import dev.pots.mobile.feature.potdetail.PotDetailUiState
import dev.pots.mobile.ui.Failure
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h1600dp-xhdpi")
class PotDetailScreenTest {
    @get:Rule
    val host = ComposeHostRule()

    private val events = mutableListOf<String>()

    @Test
    fun showsValueProgressInvestmentsAndActivity() {
        show(Samples.potDetail)

        host.compose.onNodeWithText("House deposit").assertExists()
        host.compose.onNodeWithText("£9,480.00").assertExists()
        host.compose.onNodeWithText("38% of your £25,000.00 goal").assertExists()
        host.compose.onNodeWithText("Global Equity ETF").assertExists()
        host.compose.onNodeWithText("75 units").assertExists()
        host.compose.onNodeWithText("Sell 12.5 × UK Gilts ETF").assertExists()
        host.compose.onNodeWithText("Waiting for the dealing window. Deals on 3 Dec 2026").assertExists()
        host.compose.onNodeWithText("Waiting for your bank").assertExists()
    }

    @Test
    fun theActionsAndTheWayBackWork() {
        show(Samples.newPotDetail)

        host.compose.onNodeWithText("Nothing invested yet. Add money, then choose a fund.").assertExists()
        host.compose.onNodeWithText("Add money").performClick()
        host.compose.onNodeWithText("Invest").performClick()
        host.compose.onNodeWithText("Back").performClick()

        assertEquals(listOf("add money", "invest", "back"), events)
    }

    @Test
    fun aFailureKeepsTheWayBackAndOffersToTryAgain() {
        show(PotDetailUiState.Error(Failure.Offline))

        host.compose.onNodeWithText("Try again").performClick()
        host.compose.onNodeWithText("Back").performClick()

        assertEquals(listOf("retry", "back"), events)
    }

    private fun show(state: PotDetailUiState) {
        host.compose.setContent {
            PotsTheme {
                PotDetailScreen(
                    state = state,
                    onRetry = { events += "retry" },
                    onBack = { events += "back" },
                    onAddMoney = { events += "add money" },
                    onInvest = { events += "invest" },
                )
            }
        }
    }
}
