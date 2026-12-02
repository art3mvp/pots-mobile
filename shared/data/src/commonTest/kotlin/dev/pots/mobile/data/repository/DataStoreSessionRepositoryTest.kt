package dev.pots.mobile.data.repository

import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Session
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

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

    /** Every test gets its own file, because a file may only be opened by one store. */
    @OptIn(ExperimentalUuidApi::class)
    private fun newRepository(): DataStoreSessionRepository {
        val file = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "session-${Uuid.random()}.preferences_pb"
        return DataStoreSessionRepository.create(file.toString())
    }
}
