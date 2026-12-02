package dev.pots.mobile.feature

import androidx.compose.runtime.Composable
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.feature.invest.InvestScreen
import dev.pots.mobile.feature.invest.InvestUiState
import dev.pots.mobile.feature.invest.QuantityError
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The order form and its confirmation. See [capture]. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xhdpi")
class InvestScreenshotTest {
    @Test
    fun buy() = capture("invest_buy_light") { Invest(Samples.investForm) }

    @Test
    fun sellMoreThanHeldInTheDarkTheme() =
        capture("invest_sell_error_dark", darkTheme = true) {
            Invest(
                Samples.investForm.copy(
                    side = OrderSide.SELL,
                    quantity = "80",
                    error = QuantityError.NOT_ENOUGH_UNITS,
                ),
            )
        }

    @Test
    fun buyWithTheLargestText() = capture("invest_buy_large_text", fontScale = 2f) { Invest(Samples.investForm) }

    @Test
    fun placed() = capture("invest_placed_light") { Invest(Samples.orderPlaced) }

    @Composable
    private fun Invest(state: InvestUiState) {
        InvestScreen(
            state = state,
            onSideChange = {},
            onInstrumentChange = {},
            onQuantityChange = {},
            onSubmit = {},
            onRetry = {},
            onClose = {},
        )
    }
}
