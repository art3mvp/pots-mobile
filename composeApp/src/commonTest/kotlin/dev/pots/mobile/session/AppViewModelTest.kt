package dev.pots.mobile.session

import app.cash.turbine.test
import dev.pots.mobile.MainDispatcherTest
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.fake.FakeSessionRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AppViewModelTest : MainDispatcherTest() {
    private val session = Session(CustomerId("c1"), AccountId("a1"))

    @Test
    fun followsTheSessionFromSignedOutToActiveAndBack() =
        runTest(dispatcher) {
            val sessions = FakeSessionRepository()

            AppViewModel(sessions).state.test {
                assertEquals(SessionState.Loading, awaitItem())
                assertEquals(SessionState.SignedOut, awaitItem())

                sessions.start(session)
                assertEquals(SessionState.Active(session), awaitItem())

                sessions.end()
                assertEquals(SessionState.SignedOut, awaitItem())
            }
        }
}
