package dev.pots.mobile.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.pots.mobile.domain.model.Settings
import dev.pots.mobile.domain.model.ThemeChoice
import dev.pots.mobile.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** [SettingsRepository] kept in the preferences file of the device. */
internal class DataStoreSettingsRepository(
    private val store: DataStore<Preferences>,
) : SettingsRepository {
    override val settings: Flow<Settings> =
        store.data.map { preferences ->
            Settings(
                // A name this version does not know, written by a newer one, falls back to the default.
                theme = ThemeChoice.entries.firstOrNull { it.name == preferences[ThemeKey] } ?: ThemeChoice.SYSTEM,
                backendUrl = preferences[BackendUrlKey],
            )
        }

    override suspend fun setTheme(theme: ThemeChoice) {
        store.edit { it[ThemeKey] = theme.name }
    }

    override suspend fun setBackendUrl(url: String?) {
        store.edit { preferences ->
            if (url == null) preferences.remove(BackendUrlKey) else preferences[BackendUrlKey] = url
        }
    }

    private companion object {
        val ThemeKey = stringPreferencesKey("theme")
        val BackendUrlKey = stringPreferencesKey("backend_url")
    }
}
