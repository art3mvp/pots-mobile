package dev.pots.mobile.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.pots.mobile.domain.BackendEnvironment
import dev.pots.mobile.domain.model.ThemeChoice
import dev.pots.mobile.domain.repository.SessionRepository
import dev.pots.mobile.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * What the settings screen shows.
 *
 * @property localBackendUrl the backend on the developer's machine, used unless another is saved.
 * @property savedBackendUrl the other backend the app is using, or null for the local one.
 * @property editingBackend true once the user has chosen to type another address.
 * @property backendUrl what the user typed, kept as text until it is saved.
 * @property hasAccount whether an account is open on this device.
 * @property confirmingStartOver true while the user is asked whether to really forget the account.
 */
data class SettingsUiState(
    val localBackendUrl: String,
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    val savedBackendUrl: String? = null,
    val editingBackend: Boolean = false,
    val backendUrl: String = "",
    val backendUrlInvalid: Boolean = false,
    val hasAccount: Boolean = false,
    val confirmingStartOver: Boolean = false,
) {
    /** Whether "another address" is the selected backend choice. */
    val usesAnotherBackend: Boolean get() = editingBackend || savedBackendUrl != null

    /** Whether the typed address is the one the app is using. */
    val backendUrlInUse: Boolean
        get() = savedBackendUrl != null && BackendEnvironment.baseUrlOrNull(backendUrl) == savedBackendUrl
}

/**
 * Changes how the app looks and which backend it talks to, and lets the user start over.
 *
 * An account lives on one backend and the device only remembers its ids, so pointing the app at
 * another backend also forgets the account.
 *
 * @param localBackendUrl the backend used while the settings name no other.
 */
class SettingsViewModel(
    private val settings: SettingsRepository,
    private val sessions: SessionRepository,
    localBackendUrl: String,
) : ViewModel() {
    private val _state = MutableStateFlow(SettingsUiState(localBackendUrl = localBackendUrl))
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            var first = true
            combine(settings.settings, sessions.session) { stored, session -> stored to (session != null) }
                .collect { (stored, hasAccount) ->
                    _state.update { shown ->
                        shown.copy(
                            theme = stored.theme,
                            savedBackendUrl = stored.backendUrl,
                            hasAccount = hasAccount,
                            // What is saved fills the box once; after that the box is the user's.
                            backendUrl = if (first) stored.backendUrl.orEmpty() else shown.backendUrl,
                        )
                    }
                    first = false
                }
        }
    }

    fun onThemeChange(theme: ThemeChoice) {
        viewModelScope.launch { settings.setTheme(theme) }
    }

    /** Goes back to the backend on the developer's machine. */
    fun useLocalBackend() {
        val shown = _state.value
        _state.value = shown.copy(editingBackend = false, backendUrlInvalid = false)
        if (shown.savedBackendUrl != null) switchBackend(null)
    }

    /** Opens the box to type another address. Nothing changes until it is saved. */
    fun useAnotherBackend() {
        _state.update { it.copy(editingBackend = true) }
    }

    fun onBackendUrlChange(url: String) {
        _state.update { it.copy(backendUrl = url.trim().take(MAX_URL_LENGTH), backendUrlInvalid = false) }
    }

    /** Points the app at the typed address, if it is one. */
    fun saveBackendUrl() {
        val shown = _state.value
        val url = BackendEnvironment.baseUrlOrNull(shown.backendUrl)
        when (url) {
            null -> _state.value = shown.copy(backendUrlInvalid = true)
            shown.savedBackendUrl -> Unit
            else -> switchBackend(url)
        }
    }

    fun askToStartOver() {
        _state.update { it.copy(confirmingStartOver = true) }
    }

    fun cancelStartOver() {
        _state.update { it.copy(confirmingStartOver = false) }
    }

    /** Forgets the account on this device. The app goes back to the welcome screen. */
    fun startOver() {
        _state.update { it.copy(confirmingStartOver = false) }
        viewModelScope.launch { sessions.end() }
    }

    private fun switchBackend(url: String?) {
        viewModelScope.launch {
            settings.setBackendUrl(url)
            sessions.end()
        }
    }

    private companion object {
        const val MAX_URL_LENGTH = 200
    }
}
