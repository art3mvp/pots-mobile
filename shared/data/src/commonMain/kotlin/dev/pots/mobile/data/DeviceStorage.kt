package dev.pots.mobile.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dev.pots.mobile.data.repository.DataStoreSessionRepository
import dev.pots.mobile.data.repository.DataStoreSettingsRepository
import dev.pots.mobile.domain.repository.SessionRepository
import dev.pots.mobile.domain.repository.SettingsRepository
import okio.Path.Companion.toPath

/**
 * Everything the app remembers on the device, in one preferences file: the session and the
 * settings. Create it once per file: two stores on the same file corrupt it.
 *
 * @param filePath absolute path of the file; its name must end in `.preferences_pb`.
 */
class DeviceStorage(
    filePath: String,
) {
    private val store = PreferenceDataStoreFactory.createWithPath { filePath.toPath() }

    val sessions: SessionRepository = DataStoreSessionRepository(store)
    val settings: SettingsRepository = DataStoreSettingsRepository(store)
}
