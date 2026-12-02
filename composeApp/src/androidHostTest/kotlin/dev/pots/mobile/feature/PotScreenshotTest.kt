package dev.pots.mobile.feature

import androidx.compose.runtime.Composable
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.feature.createpot.CreatePotScreen
import dev.pots.mobile.feature.createpot.CreatePotUiState
import dev.pots.mobile.feature.potdetail.PotDetailScreen
import dev.pots.mobile.feature.potdetail.PotDetailUiState
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The create-pot form and the pot screen in their main states. See [capture]. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xhdpi")
class PotScreenshotTest {
    @Test
    fun createPot() =
        capture("create_pot_light") {
            CreatePot(CreatePotUiState(name = "House deposit", goal = "25000", style = InvestmentStyle.BALANCED))
        }

    @Test
    fun createPotWithMistakes() =
        capture("create_pot_errors_dark", darkTheme = true) {
            CreatePot(CreatePotUiState(nameMissing = true, goalInvalid = true))
        }

    @Test
    fun potDetail() = capture("pot_detail_light") { PotDetail(Samples.potDetail) }

    @Test
    fun potDetailInTheDarkTheme() = capture("pot_detail_dark", darkTheme = true) { PotDetail(Samples.potDetail) }

    @Test
    fun potDetailWithTheLargestText() =
        capture("pot_detail_large_text", fontScale = 2f) { PotDetail(Samples.potDetail) }

    @Test
    fun potDetailOfANewPot() = capture("pot_detail_new_light") { PotDetail(Samples.newPotDetail) }

    @Composable
    private fun CreatePot(state: CreatePotUiState) {
        CreatePotScreen(
            state = state,
            onNameChange = {},
            onGoalChange = {},
            onStyleChange = {},
            onSubmit = {},
            onBack = {},
        )
    }

    @Composable
    private fun PotDetail(state: PotDetailUiState) {
        PotDetailScreen(state = state, onRetry = {}, onBack = {}, onAddMoney = {}, onInvest = {})
    }
}
