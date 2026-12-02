package dev.pots.mobile.feature

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import dev.pots.mobile.ComposeHostRule
import dev.pots.mobile.designsystem.theme.PotsTheme
import dev.pots.mobile.feature.Samples.gbp
import dev.pots.mobile.feature.deposit.AmountError
import dev.pots.mobile.feature.deposit.DepositOutcome
import dev.pots.mobile.feature.deposit.DepositScreen
import dev.pots.mobile.feature.deposit.DepositUiState
import dev.pots.mobile.ui.TestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DepositScreenTest {
    @get:Rule
    val host = ComposeHostRule()

    private var state: DepositUiState by mutableStateOf(DepositUiState.Form())
    private val events = mutableListOf<String>()

    @Test
    fun theAmountCanBeTypedAndSent() {
        show()

        host.compose.onNodeWithTag(TestTags.DEPOSIT_AMOUNT).performTextInput("250")
        host.compose.onNodeWithText("Continue to your bank").performClick()

        assertEquals(listOf("amount 250", "submit"), events)
    }

    @Test
    fun anIsaSaysWhatIsLeftAndWhenTheAmountIsOverIt() {
        state = DepositUiState.Form(amount = "900", allowance = Samples.allowance, error = AmountError.OVER_ALLOWANCE)
        show()

        host.compose.onNodeWithText("You can still pay in £750.00 this tax year (2026/27).").assertExists()
        host.compose.onNodeWithText("That is more than your ISA allowance has left.").assertExists()
    }

    @Test
    fun theBankStepOffersToApproveOrDecline() {
        state = DepositUiState.Bank(gbp("250.00"))
        show()

        host.compose.onNodeWithText("Pots asks to take £250.00 from your current account.").assertExists()
        host.compose.onNodeWithText("Approve payment").performClick()
        host.compose.onNodeWithText("Decline").performClick()

        assertEquals(listOf("approve", "decline"), events)
    }

    @Test
    fun waitingSaysWhatIsHappening() {
        state = DepositUiState.Tracking(gbp("250.00"))
        show()

        host.compose.onNodeWithText("Waiting for your money").assertExists()
    }

    @Test
    fun everyOutcomeIsExplainedAndLeadsBackToThePot() {
        show()
        val titles =
            mapOf(
                DepositOutcome.SETTLED to "Money added",
                DepositOutcome.FAILED to "Payment did not go through",
                DepositOutcome.STILL_PENDING to "Still on its way",
            )

        titles.forEach { (outcome, title) ->
            state = DepositUiState.Finished(gbp("250.00"), outcome)
            host.compose.onNodeWithText(title).assertExists()
        }
        host.compose.onNodeWithText("Back to your pot").performClick()

        assertEquals(listOf("close"), events)
    }

    private fun show() {
        host.compose.setContent {
            PotsTheme {
                DepositScreen(
                    state = state,
                    onAmountChange = { events += "amount $it" },
                    onSubmit = { events += "submit" },
                    onApprove = { events += "approve" },
                    onDecline = { events += "decline" },
                    onClose = { events += "close" },
                )
            }
        }
    }
}
