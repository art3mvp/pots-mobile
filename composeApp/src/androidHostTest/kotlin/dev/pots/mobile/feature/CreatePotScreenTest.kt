package dev.pots.mobile.feature

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import dev.pots.mobile.ComposeHostRule
import dev.pots.mobile.designsystem.theme.PotsTheme
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.feature.createpot.CreatePotScreen
import dev.pots.mobile.feature.createpot.CreatePotUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CreatePotScreenTest {
    @get:Rule
    val host = ComposeHostRule()

    private var state by mutableStateOf(CreatePotUiState())
    private var submitted = 0

    @Test
    fun theFormCanBeFilledInAndSent() {
        show()

        host.compose.onNodeWithText("What are you saving for?").assertExists()
        host.compose
            .onNodeWithText(
                "Mostly shares. Bigger ups and downs, higher expected growth.",
            ).performScrollTo()
            .performClick()
        host.compose.onNodeWithText("Adventurous").assertIsSelected()
        host.compose
            .onNodeWithText("Create pot")
            .performScrollTo()
            .performClick()

        assertEquals(InvestmentStyle.ADVENTUROUS, state.style)
        assertEquals(1, submitted)
    }

    @Test
    fun typingReachesTheForm() {
        show()

        // The two text fields have no text of their own yet, so they are found in order.
        val fields =
            host.compose.onAllNodes(
                androidx.compose.ui.test
                    .hasSetTextAction(),
            )
        fields[0].performTextInput("Japan trip")
        fields[1].performTextInput("4000")

        assertEquals("Japan trip", state.name)
        assertEquals("4000", state.goal)
    }

    @Test
    fun mistakesAreExplainedNextToTheirField() {
        state = CreatePotUiState(nameMissing = true, goalInvalid = true)
        show()

        host.compose.onNodeWithText("Give your pot a name.").assertExists()
        host.compose.onNodeWithText("Enter an amount greater than zero, like 2500 or 2500.50.").assertExists()
    }

    private fun show() {
        host.compose.setContent {
            PotsTheme {
                CreatePotScreen(
                    state = state,
                    onNameChange = { state = state.copy(name = it) },
                    onGoalChange = { state = state.copy(goal = it) },
                    onStyleChange = { state = state.copy(style = it) },
                    onSubmit = { submitted++ },
                    onBack = {},
                )
            }
        }
    }
}
