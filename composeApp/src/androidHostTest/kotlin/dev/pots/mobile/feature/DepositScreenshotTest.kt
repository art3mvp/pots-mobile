package dev.pots.mobile.feature

import androidx.compose.runtime.Composable
import dev.pots.mobile.feature.Samples.gbp
import dev.pots.mobile.feature.deposit.DepositOutcome
import dev.pots.mobile.feature.deposit.DepositScreen
import dev.pots.mobile.feature.deposit.DepositUiState
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The steps of a deposit. The waiting steps are left out: their spinner never stands still. See [capture]. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xhdpi")
class DepositScreenshotTest {
    @Test
    fun amount() =
        capture("deposit_amount_light") {
            Deposit(DepositUiState.Form(amount = "250", allowance = Samples.allowance))
        }

    @Test
    fun bank() = capture("deposit_bank_light") { Deposit(DepositUiState.Bank(gbp("250.00"))) }

    @Test
    fun bankInTheDarkTheme() =
        capture("deposit_bank_dark", darkTheme = true) { Deposit(DepositUiState.Bank(gbp("250.00"))) }

    @Test
    fun settled() =
        capture("deposit_settled_light") {
            Deposit(DepositUiState.Finished(gbp("250.00"), DepositOutcome.SETTLED))
        }

    @Composable
    private fun Deposit(state: DepositUiState) {
        DepositScreen(
            state = state,
            onAmountChange = {},
            onSubmit = {},
            onApprove = {},
            onDecline = {},
            onClose = {},
        )
    }
}
