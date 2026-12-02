package dev.pots.mobile.di

/**
 * Where a platform keeps the session file.
 *
 * @property path absolute path; the file name must end in `.preferences_pb`.
 */
class SessionFile(
    val path: String,
)

/** Name of the session file on every platform. */
internal const val SESSION_FILE_NAME = "session.preferences_pb"
