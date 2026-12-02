package dev.pots.mobile.feature.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.repository.AccountRepository
import dev.pots.mobile.domain.repository.SessionRepository
import dev.pots.mobile.ui.Failure
import dev.pots.mobile.ui.toFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * What the welcome screen shows.
 *
 * @property opening true while the account is being opened.
 * @property failure why the last attempt did not work, if it did not.
 */
data class WelcomeUiState(
    val selectedType: AccountType = AccountType.ISA,
    val opening: Boolean = false,
    val failure: Failure? = null,
)

/**
 * Opens the demo account. There is no sign-in, so the customer id is made up here.
 *
 * The customer id and the idempotency key are created once and reused for every attempt, so
 * trying again after a timeout returns the account the first attempt may already have opened.
 */
class WelcomeViewModel(
    private val accounts: AccountRepository,
    private val sessions: SessionRepository,
    private val customerId: CustomerId = CustomerId.random(),
) : ViewModel() {
    private val _state = MutableStateFlow(WelcomeUiState())
    val state: StateFlow<WelcomeUiState> = _state.asStateFlow()

    /** One key per account type: changing the choice is a different request. */
    private val keys = AccountType.entries.associateWith { IdempotencyKey.random() }

    fun select(type: AccountType) {
        if (_state.value.opening) return
        _state.update { it.copy(selectedType = type, failure = null) }
    }

    fun openAccount() {
        val type = _state.value.selectedType
        if (_state.value.opening) return
        _state.update { it.copy(opening = true, failure = null) }
        viewModelScope.launch {
            try {
                val account = accounts.openAccount(customerId, type, CURRENCY, keys.getValue(type))
                // Saving the session is what moves the app on to the home screen.
                sessions.start(Session(customerId = account.customerId, accountId = account.id))
            } catch (exception: BackendException) {
                _state.update { it.copy(opening = false, failure = exception.toFailure()) }
            }
        }
    }

    private companion object {
        /** The platform is a UK one: accounts are in pounds. */
        const val CURRENCY = "GBP"
    }
}
