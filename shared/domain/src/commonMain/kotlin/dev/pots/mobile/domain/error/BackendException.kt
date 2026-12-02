package dev.pots.mobile.domain.error

/**
 * Everything that can go wrong when talking to the backend, in terms a screen can act on.
 * Repositories throw only these; transport details stay in the data layer.
 */
sealed class BackendException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause) {
    /** The backend could not be reached: no connection, or it did not answer in time. */
    class Unreachable(
        cause: Throwable? = null,
    ) : BackendException("The backend could not be reached", cause)

    /** What was asked for does not exist. */
    class NotFound(
        message: String,
    ) : BackendException(message)

    /** The backend understood the request and refused it; [message] says why. */
    class Rejected(
        message: String,
    ) : BackendException(message)

    /** A deposit would take the account over the yearly ISA allowance. */
    class IsaAllowanceExceeded(
        message: String,
    ) : BackendException(message)

    /** The backend is temporarily unable to handle the request; trying again later may work. */
    class Unavailable(
        message: String,
    ) : BackendException(message)

    /** Anything else, including answers the app does not understand. */
    class Unexpected(
        message: String,
        cause: Throwable? = null,
    ) : BackendException(message, cause)
}
