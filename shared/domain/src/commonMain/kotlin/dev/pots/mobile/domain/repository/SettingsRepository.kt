package dev.pots.mobile.domain.repository

import dev.pots.mobile.domain.model.Settings
import dev.pots.mobile.domain.model.ThemeChoice
import kotlinx.coroutines.flow.Flow

/** Remembers the settings on the device, across launches of the app. */
interface SettingsRepository {
    /** The current settings. Emits again on every change. */
    val settings: Flow<Settings>

    suspend fun setTheme(theme: ThemeChoice)

    /** Points the app at another backend; null goes back to the one on the developer's machine. */
    suspend fun setBackendUrl(url: String?)
}
