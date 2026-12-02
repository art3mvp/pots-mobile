package dev.pots.mobile.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.model.ThemeChoice
import dev.pots.mobile.domain.repository.SessionRepository
import dev.pots.mobile.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Whether the app has an account to show. */
sealed interface SessionState {
    /** The device has not been asked yet. */
    data object Loading : SessionState

    /** No account has been opened on this device. */
    data object SignedOut : SessionState

    data class Active(
        val session: Session,
    ) : SessionState
}

/**
 * Decides which part of the app is shown, the welcome screen or the screens of an account, and in
 * which colours.
 */
class AppViewModel(
    sessions: SessionRepository,
    settings: SettingsRepository,
) : ViewModel() {
    val state: StateFlow<SessionState> =
        sessions.session
            .map { session -> if (session == null) SessionState.SignedOut else SessionState.Active(session) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SessionState.Loading)

    /** The colours the user chose; the device's own setting until the choice has been read. */
    val theme: StateFlow<ThemeChoice> =
        settings.settings
            .map { it.theme }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ThemeChoice.SYSTEM)

    private companion object {
        /** Keeps the flow alive across a rotation, so the screen does not flash back to loading. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
