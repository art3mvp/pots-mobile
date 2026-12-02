package dev.pots.mobile.data.repository

import dev.pots.mobile.domain.model.Settings
import dev.pots.mobile.domain.model.ThemeChoice
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DataStoreSettingsRepositoryTest {
    private val settings = newStorage().settings

    @Test
    fun aNewDeviceFollowsTheSystemThemeAndTalksToTheLocalBackend() =
        runTest {
            assertEquals(Settings(theme = ThemeChoice.SYSTEM, backendUrl = null), settings.settings.first())
        }

    @Test
    fun choicesAreRemembered() =
        runTest {
            settings.setTheme(ThemeChoice.DARK)
            settings.setBackendUrl("http://192.168.1.20:8080")

            assertEquals(Settings(ThemeChoice.DARK, "http://192.168.1.20:8080"), settings.settings.first())
        }

    @Test
    fun theBackendCanBeSetBackToTheLocalOne() =
        runTest {
            settings.setBackendUrl("http://192.168.1.20:8080")

            settings.setBackendUrl(null)

            assertEquals(null, settings.settings.first().backendUrl)
        }
}
