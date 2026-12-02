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
import dev.pots.mobile.feature.settings.SettingsScreen
import dev.pots.mobile.ui.TestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsScreenTest {
    @get:Rule
    val host = ComposeHostRule()

    private var state by mutableStateOf(Samples.settings)
    private val events = mutableListOf<String>()

    @Test
    fun aThemeAndABackendCanBeChosen() {
        show()

        host.compose.onNodeWithText("Same as this device").assertIsSelected()
        host.compose.onNodeWithText("This computer").assertIsSelected()
        host.compose.onNodeWithText("Dark").performClick()
        host.compose
            .onNodeWithText("Another address")
            .performScrollTo()
            .performClick()

        assertEquals(listOf("theme DARK", "another backend"), events)
    }

    @Test
    fun anotherAddressCanBeTypedAndSaved() {
        state = Samples.settings.copy(editingBackend = true)
        show()

        host.compose
            .onNodeWithTag(TestTags.BACKEND_URL)
            .performScrollTo()
            .performTextInput("192.168.1.20:8080")
        host.compose
            .onNodeWithText("Use this address")
            .performScrollTo()
            .performClick()

        assertEquals(listOf("url 192.168.1.20:8080", "save"), events)
    }

    @Test
    fun anAddressThatIsNotOneIsExplained() {
        state = Samples.settings.copy(editingBackend = true, backendUrl = "my computer", backendUrlInvalid = true)
        show()

        host.compose.onNodeWithText("Enter a host and a port, like 192.168.1.20:8080.").assertExists()
    }

    @Test
    fun startingOverTakesTwoSteps() {
        show()
        host.compose.onNodeWithText("Yes, forget this account").assertDoesNotExist()
        host.compose
            .onNodeWithText("Forget this account")
            .performScrollTo()
            .performClick()

        state = Samples.settings.copy(confirmingStartOver = true)
        host.compose
            .onNodeWithText("Yes, forget this account")
            .performScrollTo()
            .performClick()
        host.compose
            .onNodeWithText("Cancel")
            .performScrollTo()
            .performClick()

        assertEquals(listOf("ask", "start over", "cancel"), events)
    }

    @Test
    fun withoutAnAccountThereIsNothingToStartOver() {
        state = Samples.settings.copy(hasAccount = false)
        show()

        host.compose.onNodeWithText("Yes, forget this account").assertDoesNotExist()
        host.compose
            .onNodeWithText("Changing the backend starts over: your account stays on the backend you leave.")
            .assertDoesNotExist()
    }

    private fun show() {
        host.compose.setContent {
            PotsTheme {
                SettingsScreen(
                    state = state,
                    onThemeChange = { events += "theme $it" },
                    onUseLocalBackend = { events += "local backend" },
                    onUseAnotherBackend = { events += "another backend" },
                    onBackendUrlChange = { events += "url $it" },
                    onSaveBackendUrl = { events += "save" },
                    onAskToStartOver = { events += "ask" },
                    onCancelStartOver = { events += "cancel" },
                    onStartOver = { events += "start over" },
                    onBack = { events += "back" },
                )
            }
        }
    }
}
