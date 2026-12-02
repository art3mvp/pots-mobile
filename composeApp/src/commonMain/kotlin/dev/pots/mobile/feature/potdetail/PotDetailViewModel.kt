package dev.pots.mobile.feature.potdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.Deposit
import dev.pots.mobile.domain.model.Order
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.domain.polling.PollingSchedule
import dev.pots.mobile.domain.repository.AccountRepository
import dev.pots.mobile.domain.repository.DepositRepository
import dev.pots.mobile.domain.repository.InstrumentRepository
import dev.pots.mobile.domain.repository.OrderRepository
import dev.pots.mobile.domain.repository.PortfolioRepository
import dev.pots.mobile.domain.repository.SessionRepository
import dev.pots.mobile.ui.Failure
import dev.pots.mobile.ui.toFailure
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/**
 * One investment held in the pot.
 *
 * @property name the instrument's name, or its ISIN if the catalogue does not list it.
 */
data class HoldingLine(
    val name: String,
    val quantity: Decimal,
    val value: Money,
)

/**
 * One order of the pot.
 *
 * @property instrumentName the instrument's name, or its ISIN if the catalogue does not list it.
 */
data class OrderLine(
    val order: Order,
    val instrumentName: String,
)

/** What the pot screen shows. */
sealed interface PotDetailUiState {
    data object Loading : PotDetailUiState

    /**
     * @property value cash plus investments.
     * @property cash money in the pot that is not invested.
     * @property deposits newest first.
     * @property orders newest first.
     */
    data class Content(
        val pot: Pot,
        val value: Money,
        val cash: Money,
        val holdings: List<HoldingLine>,
        val deposits: List<Deposit>,
        val orders: List<OrderLine>,
    ) : PotDetailUiState {
        /** How far the pot is towards its goal, from 0 to 1. */
        val progress: Float get() = pot.progress(value)

        /** Whether a deposit or an order is still on its way, so the content will change by itself. */
        val hasUnfinishedWork: Boolean
            get() = deposits.any { !it.status.isFinal } || orders.any { !it.order.status.isFinal }
    }

    data class Error(
        val failure: Failure,
    ) : PotDetailUiState
}

/**
 * How often the pot is fetched again while something in it is unfinished. A deposit completes in
 * seconds, but an order waits for its dealing window, so the pace drops quickly.
 */
private val FollowingSchedule = PollingSchedule(initial = 2.seconds, max = 15.seconds)

/**
 * Loads one pot: what it is worth, what it holds and what has happened in it.
 *
 * @param schedule the pace of fetching again while a deposit or an order is unfinished.
 */
class PotDetailViewModel(
    private val potId: PotId,
    private val sessions: SessionRepository,
    private val accounts: AccountRepository,
    private val portfolios: PortfolioRepository,
    private val deposits: DepositRepository,
    private val orders: OrderRepository,
    private val instruments: InstrumentRepository,
    private val schedule: PollingSchedule = FollowingSchedule,
) : ViewModel() {
    private val _state = MutableStateFlow<PotDetailUiState>(PotDetailUiState.Loading)
    val state: StateFlow<PotDetailUiState> = _state.asStateFlow()

    private var following: Job? = null

    /**
     * Fetches everything, and keeps fetching while a deposit or an order is unfinished, so the
     * screen shows it completing without the user doing anything. Content that is already on
     * screen stays there while this runs, and also if it fails. Call [pause] when the screen
     * goes out of view.
     */
    fun refresh() {
        following?.cancel()
        following = viewModelScope.launch { follow() }
    }

    /** Stops asking the backend. Nothing is lost: [refresh] picks up where the backend is. */
    fun pause() {
        following?.cancel()
    }

    private suspend fun follow() {
        var attempt = 0
        do {
            if (attempt > 0) delay(schedule.delayBefore(attempt))
            attempt++
            val shown = _state.value
            if (shown is PotDetailUiState.Error) _state.value = PotDetailUiState.Loading
            try {
                _state.value = load()
            } catch (exception: BackendException) {
                if (shown !is PotDetailUiState.Content) _state.value = PotDetailUiState.Error(exception.toFailure())
            }
        } while ((_state.value as? PotDetailUiState.Content)?.hasUnfinishedWork == true)
    }

    private suspend fun load(): PotDetailUiState.Content =
        coroutineScope {
            val session = sessions.session.filterNotNull().first()
            val portfolio = async { portfolios.portfolio(potId) }
            val potDeposits = async { deposits.deposits(potId) }
            val potOrders = async { orders.orders(potId) }
            val names = async { instruments.instruments().associate { it.isin to it.name } }
            // There is no endpoint for a single pot, and an account has only a handful of them.
            val pot =
                accounts.pots(session.accountId).firstOrNull { it.id == potId }
                    ?: throw BackendException.NotFound("No pot ${potId.value}")
            val currency = pot.goal.currency
            PotDetailUiState.Content(
                pot = pot,
                value = portfolio.await().totalValue(currency),
                cash = portfolio.await().cashIn(currency),
                holdings =
                    portfolio.await().holdings.map { holding ->
                        HoldingLine(names.await()[holding.isin] ?: holding.isin, holding.quantity, holding.value)
                    },
                deposits = potDeposits.await(),
                orders = potOrders.await().map { order -> OrderLine(order, names.await()[order.isin] ?: order.isin) },
            )
        }
}
