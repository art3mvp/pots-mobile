package dev.pots.mobile.data.repository

import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.model.ThemeChoice
import dev.pots.mobile.domain.repository.SessionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DataStoreSessionRepositoryTest {
    private val session = Session(CustomerId("c1"), AccountId("a1"))

    @Test
    fun thereIsNoSessionBeforeAnAccountIsOpened() =
        runTest {
            assertNull(newRepository().session.first())
        }

    @Test
    fun aStartedSessionIsRemembered() =
        runTest {
            val repository = newRepository()

            repository.start(session)

            assertEquals(session, repository.session.first())
        }

    @Test
    fun anEndedSessionIsForgotten() =
        runTest {
            val repository = newRepository()
            repository.start(session)

            repository.end()

            assertNull(repository.session.first())
        }

    @Test
    fun endingTheSessionKeepsTheSettings() =
        runTest {
            val storage = newStorage()
            storage.settings.setTheme(ThemeChoice.DARK)
            storage.sessions.start(session)

            storage.sessions.end()

            assertEquals(
                ThemeChoice.DARK,
                storage.settings.settings
                    .first()
                    .theme,
            )
        }

    private fun newRepository(): SessionRepository = newStorage().sessions
}
