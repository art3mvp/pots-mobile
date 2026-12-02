package dev.pots.mobile.feature.invest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.pots.mobile.domain.dealing.DealingCalendar
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.Instrument
import dev.pots.mobile.domain.model.Order
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.domain.repository.InstrumentRepository
import dev.pots.mobile.domain.repository.OrderRepository
import dev.pots.mobile.domain.repository.PortfolioRepository
import dev.pots.mobile.ui.Failure
import dev.pots.mobile.ui.toFailure
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlin.time.Clock

/** What is wrong with the quantity in the form. */
enum class QuantityError {
    /** Not a positive number of units with at most four decimals. */
    INVALID,

    /** Buying this many units would cost more than the pot has in cash, at the indicative price. */
    NOT_ENOUGH_CASH,

    /** Selling more units than the pot holds. */
    NOT_ENOUGH_UNITS,
}

/**
 * An instrument the pot can trade.
 *
 * @property held the units of it the pot holds now; zero if none.
 */
data class InstrumentChoice(
    val instrument: Instrument,
    val held: Decimal,
)

/** What the invest screen shows. */
sealed interface InvestUiState {
    data object Loading : InvestUiState

    data class Error(
        val failure: Failure,
    ) : InvestUiState

    /**
     * The order being written.
     *
     * @property cash money in the pot that is not invested.
     * @property quantity what the user typed, kept as text until the order is placed.
     * @property dealingDate when an order placed now is expected to deal.
     * @property placing true while the order is being sent.
     */
    data class Form(
        val cash: Money,
        val choices: List<InstrumentChoice>,
        val selected: InstrumentChoice,
        val dealingDate: LocalDate,
        val side: OrderSide = OrderSide.BUY,
        val quantity: String = "",
        val error: QuantityError? = null,
        val placing: Boolean = false,
        val failure: Failure? = null,
    ) : InvestUiState {
        /** The typed quantity as a number, or null if it is not one an order can have. */
        val units: Decimal?
            get() = Decimal.parseOrNull(quantity)?.takeIf { !it.isZero && it.scale <= MAX_QUANTITY_DECIMALS }

        /**
         * What the order is worth at the indicative price, or null without a valid quantity. An
         * estimate only: the price is set when the order deals.
         */
        val estimate: Money?
            get() = units?.let { selected.instrument.indicativePrice * it }
    }

    /**
     * The order is taken and waits for its dealing window.
     *
     * @property instrumentName the name of what was ordered.
     */
    data class Placed(
        val order: Order,
        val instrumentName: String,
    ) : InvestUiState

    companion object {
        /** The backend takes quantities with at most this many decimals. */
        const val MAX_QUANTITY_DECIMALS = 4
    }
}

/**
 * Writes and places one buy or sell order for a pot.
 *
 * The backend takes any well-formed order; whether the pot can afford it only shows when the
 * order deals. So the form checks first: a buy against the cash in the pot at the indicative
 * price, a sell against the units held.
 *
 * @param clock the current time, for the dealing date an order placed now would get.
 */
class InvestViewModel(
    private val potId: PotId,
    private val portfolios: PortfolioRepository,
    private val instruments: InstrumentRepository,
    private val orders: OrderRepository,
    private val clock: Clock = Clock.System,
) : ViewModel() {
    private val _state = MutableStateFlow<InvestUiState>(InvestUiState.Loading)
    val state: StateFlow<InvestUiState> = _state.asStateFlow()

    /** A retry of the same order reuses the key, so a timeout cannot place it twice. */
    private var key = IdempotencyKey.random()

    init {
        load()
    }

    /** Fetches the catalogue and the pot again, after a failure. */
    fun load() {
        if (_state.value is InvestUiState.Form) return
        _state.value = InvestUiState.Loading
        viewModelScope.launch {
            _state.value =
                try {
                    form()
                } catch (exception: BackendException) {
                    InvestUiState.Error(exception.toFailure())
                }
        }
    }

    fun onInstrumentChange(isin: String) =
        edit { form ->
            form.choices.firstOrNull { it.instrument.isin == isin }?.let { form.copy(selected = it) } ?: form
        }

    fun onSideChange(side: OrderSide) = edit { it.copy(side = side) }

    fun onQuantityChange(quantity: String) =
        edit { it.copy(quantity = quantity.filter { char -> char.isDigit() || char == '.' }.take(MAX_QUANTITY_LENGTH)) }

    fun submit() {
        val form = _state.value as? InvestUiState.Form ?: return
        if (form.placing) return
        val units = form.units
        val error = form.check(units)
        if (units == null || error != null) {
            _state.value = form.copy(error = error)
            return
        }
        _state.value = form.copy(placing = true, failure = null)
        viewModelScope.launch {
            _state.value =
                try {
                    val order = orders.placeOrder(potId, form.selected.instrument.isin, form.side, units, key)
                    InvestUiState.Placed(order, form.selected.instrument.name)
                } catch (exception: BackendException) {
                    form.copy(failure = exception.toFailure())
                }
        }
    }

    private fun InvestUiState.Form.check(units: Decimal?): QuantityError? =
        when {
            units == null -> QuantityError.INVALID
            side == OrderSide.SELL && units > selected.held -> QuantityError.NOT_ENOUGH_UNITS
            side == OrderSide.BUY && selected.instrument.indicativePrice * units > cash -> QuantityError.NOT_ENOUGH_CASH
            else -> null
        }

    /** Applies a change the user made to the form. Any change makes it a different order. */
    private fun edit(change: (InvestUiState.Form) -> InvestUiState.Form) {
        val form = _state.value as? InvestUiState.Form ?: return
        if (form.placing) return
        key = IdempotencyKey.random()
        _state.value = change(form).copy(error = null, failure = null)
    }

    private suspend fun form(): InvestUiState =
        coroutineScope {
            val portfolio = async { portfolios.portfolio(potId) }
            val catalogue = instruments.instruments()
            val first = catalogue.firstOrNull() ?: return@coroutineScope InvestUiState.Error(Failure.Unexpected)
            val held = portfolio.await().holdings.associate { it.isin to it.quantity }
            val choices = catalogue.map { InstrumentChoice(it, held[it.isin] ?: Decimal.Zero) }
            InvestUiState.Form(
                cash = portfolio.await().cashIn(first.indicativePrice.currency),
                choices = choices,
                selected = choices.first(),
                dealingDate = DealingCalendar.dealingDateFor(clock.now()),
            )
        }

    private companion object {
        const val MAX_QUANTITY_LENGTH = 12
    }
}
