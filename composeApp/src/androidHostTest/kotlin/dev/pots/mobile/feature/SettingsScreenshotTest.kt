package dev.pots.mobile.feature

import androidx.compose.runtime.Composable
import dev.pots.mobile.domain.model.ThemeChoice
import dev.pots.mobile.feature.settings.SettingsScreen
import dev.pots.mobile.feature.settings.SettingsUiState
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The settings with the local backend and with another one. See [capture]. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xhdpi")
class SettingsScreenshotTest {
    @Test
    fun settings() = capture("settings_light") { Settings(Samples.settings) }

    @Test
    fun anotherBackendInTheDarkTheme() =
        capture("settings_backend_dark", darkTheme = true) {
            Settings(
                Samples.settings.copy(
                    theme = ThemeChoice.DARK,
                    savedBackendUrl = "http://192.168.1.20:8080",
                    backendUrl = "192.168.1.20:8080",
                ),
            )
        }

    @Composable
    private fun Settings(state: SettingsUiState) {
        SettingsScreen(
            state = state,
            onThemeChange = {},
            onUseLocalBackend = {},
            onUseAnotherBackend = {},
            onBackendUrlChange = {},
            onSaveBackendUrl = {},
            onAskToStartOver = {},
            onCancelStartOver = {},
            onStartOver = {},
            onBack = {},
        )
    }
}
