package dev.pots.mobile.ui

import dev.pots.mobile.domain.error.BackendException

/** Why something the user asked for did not happen, reduced to what a screen can say about it. */
sealed interface Failure {
    /** The device could not reach the backend. */
    data object Offline : Failure

    /** The backend is temporarily unable to answer. */
    data object Unavailable : Failure

    /** The backend refused the request; [detail] is its own explanation. */
    data class Refused(
        val detail: String,
    ) : Failure

    /** Anything the user can do nothing about. */
    data object Unexpected : Failure
}

/** Translates a backend error into what the screen shows. */
fun BackendException.toFailure(): Failure =
    when (this) {
        is BackendException.Unreachable -> Failure.Offline
        is BackendException.Unavailable -> Failure.Unavailable
        is BackendException.Rejected, is BackendException.IsaAllowanceExceeded -> Failure.Refused(message.orEmpty())
        is BackendException.NotFound, is BackendException.Unexpected -> Failure.Unexpected
    }
