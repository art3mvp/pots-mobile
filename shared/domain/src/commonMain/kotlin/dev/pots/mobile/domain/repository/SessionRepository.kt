package dev.pots.mobile.domain.repository

import dev.pots.mobile.domain.model.Session
import kotlinx.coroutines.flow.Flow

/** Remembers the session on the device, across launches of the app. */
interface SessionRepository {
    /** The current session, or null while no account has been opened. Emits again on every change. */
    val session: Flow<Session?>

    /** Stores [session] as the current one. */
    suspend fun start(session: Session)

    /** Forgets the current session. Nothing is deleted on the backend. */
    suspend fun end()
}
