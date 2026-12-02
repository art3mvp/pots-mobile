package dev.pots.mobile.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.domain.repository.AccountRepository
import dev.pots.mobile.domain.repository.PortfolioRepository
import dev.pots.mobile.domain.repository.SessionRepository
import dev.pots.mobile.ui.Failure
import dev.pots.mobile.ui.toFailure
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * One pot on the home screen.
 *
 * @property value what the pot is worth now: its cash plus its holdings.
 */
data class PotSummary(
    val pot: Pot,
    val value: Money,
) {
    /** How far the pot is towards its goal, from 0 to 1. */
    val progress: Float get() = pot.progress(value)
}

/** What the home screen shows. */
sealed interface HomeUiState {
    data object Loading : HomeUiState

    /**
     * @property total the value of every pot added up.
     * @property pots oldest first; empty when the account has no pots yet.
     */
    data class Content(
        val accountType: AccountType,
        val total: Money,
        val pots: List<PotSummary>,
    ) : HomeUiState

    data class Error(
        val failure: Failure,
    ) : HomeUiState
}

/** Loads the account of the current session with its pots and what each one is worth. */
class HomeViewModel(
    private val sessions: SessionRepository,
    private val accounts: AccountRepository,
    private val portfolios: PortfolioRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var loading: Job? = null

    /**
     * Fetches everything again. Content that is already on screen stays there while this runs,
     * and also if it fails, so coming back to the screen never blanks it.
     */
    fun refresh() {
        if (loading?.isActive == true) return
        val shown = _state.value
        if (shown is HomeUiState.Error) _state.value = HomeUiState.Loading
        loading =
            viewModelScope.launch {
                try {
                    _state.value = load()
                } catch (exception: BackendException) {
                    if (shown !is HomeUiState.Content) _state.value = HomeUiState.Error(exception.toFailure())
                }
            }
    }

    private suspend fun load(): HomeUiState.Content =
        coroutineScope {
            val session = sessions.session.filterNotNull().first()
            val account = async { accounts.account(session.accountId) }
            val pots = accounts.pots(session.accountId)
            // One request per pot, all at the same time.
            val summaries =
                pots
                    .map { pot ->
                        async { PotSummary(pot, portfolios.portfolio(pot.id).totalValue(pot.goal.currency)) }
                    }.awaitAll()
            val currency = account.await().currency
            HomeUiState.Content(
                accountType = account.await().type,
                total =
                    summaries
                        .map { it.value }
                        .filter { it.currency == currency }
                        .fold(Money.zero(currency)) { total, value -> total + value },
                pots = summaries,
            )
        }
}
