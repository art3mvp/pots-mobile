package dev.pots.mobile.session

import app.cash.turbine.test
import dev.pots.mobile.MainDispatcherTest
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.model.ThemeChoice
import dev.pots.mobile.fake.FakeSessionRepository
import dev.pots.mobile.fake.FakeSettingsRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AppViewModelTest : MainDispatcherTest() {
    private val session = Session(CustomerId("c1"), AccountId("a1"))

    @Test
    fun followsTheSessionFromSignedOutToActiveAndBack() =
        runTest(dispatcher) {
            val sessions = FakeSessionRepository()

            AppViewModel(sessions, FakeSettingsRepository()).state.test {
                assertEquals(SessionState.Loading, awaitItem())
                assertEquals(SessionState.SignedOut, awaitItem())

                sessions.start(session)
                assertEquals(SessionState.Active(session), awaitItem())

                sessions.end()
                assertEquals(SessionState.SignedOut, awaitItem())
            }
        }

    @Test
    fun followsTheThemeTheUserChose() =
        runTest(dispatcher) {
            val settings = FakeSettingsRepository()

            AppViewModel(FakeSessionRepository(), settings).theme.test {
                assertEquals(ThemeChoice.SYSTEM, awaitItem())

                settings.setTheme(ThemeChoice.DARK)
                assertEquals(ThemeChoice.DARK, awaitItem())
            }
        }
}
