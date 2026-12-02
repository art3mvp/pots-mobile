package dev.pots.mobile.feature

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import dev.pots.mobile.ComposeHostRule
import dev.pots.mobile.designsystem.theme.PotsTheme
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.feature.invest.InvestScreen
import dev.pots.mobile.feature.invest.InvestUiState
import dev.pots.mobile.feature.invest.QuantityError
import dev.pots.mobile.ui.Failure
import dev.pots.mobile.ui.TestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class InvestScreenTest {
    @get:Rule
    val host = ComposeHostRule()

    private var state: InvestUiState by mutableStateOf(Samples.investForm)
    private val events = mutableListOf<String>()

    @Test
    fun theFormSaysWhatThePotHasAndWhatTheOrderWouldBe() {
        show()

        host.compose.onNodeWithText("Cash to invest: £1,250.00").assertExists()
        host.compose.onNodeWithText("Buy").assertIsSelected()
        host.compose.onNodeWithText("Global Equity ETF").assertIsSelected()
        host.compose.onNodeWithText("About £82.14 a unit. You hold 75 units.").assertExists()
        host.compose.onNodeWithText("About £104.55 a unit").assertExists()
        host.compose
            .onNodeWithText("About £821.40 at the latest price. The final price is set when the order deals.")
            .assertExists()
        host.compose
            .onNodeWithText("Deals on 3 Dec 2026. Orders placed before 2 pm UK time on a working day deal that day.")
            .assertExists()
    }

    @Test
    fun everyChoiceReachesTheViewModel() {
        state = Samples.investForm.copy(quantity = "")
        show()

        host.compose.onNodeWithText("Sell").performClick()
        host.compose
            .onNodeWithText("UK Gilts ETF")
            .performScrollTo()
            .performClick()
        host.compose
            .onNodeWithTag(TestTags.ORDER_QUANTITY)
            .performScrollTo()
            .performTextInput("2.5")
        host.compose
            .onNodeWithText("Place order")
            .performScrollTo()
            .performClick()

        assertEquals(listOf("side SELL", "instrument IE00B1FZS798", "quantity 2.5", "submit"), events)
    }

    @Test
    fun aQuantityThePotCannotCoverIsExplainedUnderTheField() {
        state = Samples.investForm.copy(quantity = "20", error = QuantityError.NOT_ENOUGH_CASH)
        show()
        host.compose.onNodeWithText("That costs about £1,642.80, more than the cash in your pot.").assertExists()

        state = Samples.investForm.copy(side = OrderSide.SELL, quantity = "80", error = QuantityError.NOT_ENOUGH_UNITS)
        host.compose.onNodeWithText("You hold 75 units of this fund.").assertExists()
    }

    @Test
    fun aPlacedOrderIsConfirmedAndLeadsBackToThePot() {
        state = Samples.orderPlaced
        show()

        host.compose.onNodeWithText("Your order to buy 10 × Global Equity ETF deals on 3 Dec 2026.").assertExists()
        host.compose.onNodeWithText("Back to your pot").performClick()

        assertEquals(listOf("close"), events)
    }

    @Test
    fun aFailedLoadOffersToTryAgain() {
        state = InvestUiState.Error(Failure.Offline)
        show()

        host.compose.onNodeWithText("Try again").performClick()

        assertEquals(listOf("retry"), events)
    }

    private fun show() {
        host.compose.setContent {
            PotsTheme {
                InvestScreen(
                    state = state,
                    onSideChange = { events += "side $it" },
                    onInstrumentChange = { events += "instrument $it" },
                    onQuantityChange = { events += "quantity $it" },
                    onSubmit = { events += "submit" },
                    onRetry = { events += "retry" },
                    onClose = { events += "close" },
                )
            }
        }
    }
}
