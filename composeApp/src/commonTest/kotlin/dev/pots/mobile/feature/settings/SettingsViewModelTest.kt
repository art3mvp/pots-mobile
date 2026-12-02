package dev.pots.mobile.feature.settings

import dev.pots.mobile.MainDispatcherTest
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.model.Settings
import dev.pots.mobile.domain.model.ThemeChoice
import dev.pots.mobile.fake.FakeSessionRepository
import dev.pots.mobile.fake.FakeSettingsRepository
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SettingsViewModelTest : MainDispatcherTest() {
    private val local = "http://10.0.2.2:8080"
    private val other = "http://192.168.1.20:8080"
    private val settings = FakeSettingsRepository()
    private val sessions = FakeSessionRepository(Session(CustomerId("c1"), AccountId("a1")))

    @Test
    fun showsWhatIsSaved() =
        runTest(dispatcher) {
            settings.settings.value = Settings(ThemeChoice.DARK, other)

            val state = loaded().state.value

            assertEquals(ThemeChoice.DARK, state.theme)
            assertEquals(local, state.localBackendUrl)
            assertTrue(state.usesAnotherBackend)
            assertEquals(other, state.backendUrl)
            assertTrue(state.backendUrlInUse)
            assertTrue(state.hasAccount)
        }

    @Test
    fun aThemeIsSavedAsSoonAsItIsChosen() =
        runTest(dispatcher) {
            val viewModel = loaded()

            viewModel.onThemeChange(ThemeChoice.LIGHT)
            advanceUntilIdle()

            assertEquals(ThemeChoice.LIGHT, settings.settings.value.theme)
            assertEquals(ThemeChoice.LIGHT, viewModel.state.value.theme)
            assertNotNull(sessions.session.value)
        }

    @Test
    fun anotherBackendIsUsedOnceItsAddressIsSavedAndTheAccountIsForgotten() =
        runTest(dispatcher) {
            val viewModel = loaded()

            viewModel.useAnotherBackend()
            assertTrue(viewModel.state.value.usesAnotherBackend)
            assertNull(settings.settings.value.backendUrl)

            viewModel.onBackendUrlChange(" 192.168.1.20:8080/")
            viewModel.saveBackendUrl()
            advanceUntilIdle()

            assertEquals(other, settings.settings.value.backendUrl)
            assertTrue(viewModel.state.value.backendUrlInUse)
            assertNull(sessions.session.value)
            assertFalse(viewModel.state.value.hasAccount)
        }

    @Test
    fun whatIsNotAnAddressIsNotSaved() =
        runTest(dispatcher) {
            val viewModel = loaded()
            viewModel.useAnotherBackend()

            viewModel.onBackendUrlChange("my computer")
            viewModel.saveBackendUrl()
            advanceUntilIdle()

            assertTrue(viewModel.state.value.backendUrlInvalid)
            assertNull(settings.settings.value.backendUrl)
            assertNotNull(sessions.session.value)

            viewModel.onBackendUrlChange("my-computer.local:8080")
            assertFalse(viewModel.state.value.backendUrlInvalid)
        }

    @Test
    fun savingTheAddressAlreadyInUseKeepsTheAccount() =
        runTest(dispatcher) {
            settings.settings.value = Settings(backendUrl = other)
            val viewModel = loaded()

            viewModel.saveBackendUrl()
            advanceUntilIdle()

            assertNotNull(sessions.session.value)
        }

    @Test
    fun goingBackToTheLocalBackendForgetsTheAccountOfTheOther() =
        runTest(dispatcher) {
            settings.settings.value = Settings(backendUrl = other)
            val viewModel = loaded()

            viewModel.useLocalBackend()
            advanceUntilIdle()

            assertNull(settings.settings.value.backendUrl)
            assertFalse(viewModel.state.value.usesAnotherBackend)
            assertNull(sessions.session.value)
        }

    @Test
    fun changingOnesMindBeforeSavingChangesNothing() =
        runTest(dispatcher) {
            val viewModel = loaded()

            viewModel.useAnotherBackend()
            viewModel.useLocalBackend()
            advanceUntilIdle()

            assertFalse(viewModel.state.value.usesAnotherBackend)
            assertNotNull(sessions.session.value)
        }

    @Test
    fun startingOverAsksFirstAndThenForgetsOnlyTheAccount() =
        runTest(dispatcher) {
            settings.settings.value = Settings(ThemeChoice.DARK)
            val viewModel = loaded()

            viewModel.askToStartOver()
            assertTrue(viewModel.state.value.confirmingStartOver)
            viewModel.cancelStartOver()
            advanceUntilIdle()
            assertNotNull(sessions.session.value)

            viewModel.askToStartOver()
            viewModel.startOver()
            advanceUntilIdle()

            assertNull(sessions.session.value)
            assertEquals(ThemeChoice.DARK, settings.settings.value.theme)
        }

    private fun TestScope.loaded(): SettingsViewModel =
        SettingsViewModel(settings, sessions, localBackendUrl = local).also { advanceUntilIdle() }
}
