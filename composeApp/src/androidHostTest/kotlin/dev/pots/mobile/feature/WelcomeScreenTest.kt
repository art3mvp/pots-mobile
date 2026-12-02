package dev.pots.mobile.feature

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.pots.mobile.ComposeHostRule
import dev.pots.mobile.designsystem.theme.PotsTheme
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.feature.welcome.WelcomeScreen
import dev.pots.mobile.feature.welcome.WelcomeUiState
import dev.pots.mobile.ui.Failure
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WelcomeScreenTest {
    @get:Rule
    val host = ComposeHostRule()

    @Test
    fun choosingAnAccountTypeSelectsItAndOpeningAsksForIt() {
        var state by mutableStateOf(WelcomeUiState())
        var opened = 0
        host.compose.setContent {
            PotsTheme {
                WelcomeScreen(
                    state = state,
                    onSelect = { state = state.copy(selectedType = it) },
                    onOpenAccount = { opened++ },
                    onOpenSettings = {},
                )
            }
        }

        host.compose.onNodeWithText("Stocks and Shares ISA", useUnmergedTree = false).assertIsSelected()
        host.compose
            .onNodeWithText("General Investment Account")
            .performScrollTo()
            .performClick()

        host.compose.onNodeWithText("General Investment Account").assertIsSelected()
        host.compose.onNodeWithText("Stocks and Shares ISA").assertIsNotSelected()
        assertEquals(AccountType.GIA, state.selectedType)

        host.compose
            .onNodeWithText("Open demo account")
            .performScrollTo()
            .performClick()
        assertEquals(1, opened)
    }

    @Test
    fun aFailureIsExplainedInWords() {
        host.compose.setContent {
            PotsTheme {
                WelcomeScreen(
                    state = WelcomeUiState(failure = Failure.Offline),
                    onSelect = {},
                    onOpenAccount = {},
                    onOpenSettings = {},
                )
            }
        }

        host.compose
            .onNodeWithText("We could not reach the server. Check your connection and try again.")
            .assertExists()
    }
}
