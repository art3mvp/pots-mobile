package dev.pots.mobile.di

/**
 * Where a platform keeps the file with what the app remembers: the session and the settings.
 *
 * @property path absolute path; the file name must end in `.preferences_pb`.
 */
class StorageFile(
    val path: String,
)

/** Name of that file on every platform. */
internal const val STORAGE_FILE_NAME = "pots.preferences_pb"
