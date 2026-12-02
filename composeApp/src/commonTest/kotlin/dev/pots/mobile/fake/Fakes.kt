package dev.pots.mobile.fake

import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.Account
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Deposit
import dev.pots.mobile.domain.model.DepositId
import dev.pots.mobile.domain.model.DepositStatus
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.Instrument
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.IsaAllowance
import dev.pots.mobile.domain.model.Order
import dev.pots.mobile.domain.model.OrderId
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.domain.model.OrderStatus
import dev.pots.mobile.domain.model.Payment
import dev.pots.mobile.domain.model.Portfolio
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.model.Settings
import dev.pots.mobile.domain.model.ThemeChoice
import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.domain.repository.AccountRepository
import dev.pots.mobile.domain.repository.BankSandbox
import dev.pots.mobile.domain.repository.DepositRepository
import dev.pots.mobile.domain.repository.InstrumentRepository
import dev.pots.mobile.domain.repository.OrderRepository
import dev.pots.mobile.domain.repository.PortfolioRepository
import dev.pots.mobile.domain.repository.SessionRepository
import dev.pots.mobile.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

/** Session kept in memory. */
class FakeSessionRepository(
    initial: Session? = null,
) : SessionRepository {
    override val session = MutableStateFlow(initial)

    override suspend fun start(session: Session) {
        this.session.value = session
    }

    override suspend fun end() {
        session.value = null
    }
}

/** Settings kept in memory. */
class FakeSettingsRepository(
    initial: Settings = Settings(),
) : SettingsRepository {
    override val settings = MutableStateFlow(initial)

    override suspend fun setTheme(theme: ThemeChoice) {
        settings.update { it.copy(theme = theme) }
    }

    override suspend fun setBackendUrl(url: String?) {
        settings.update { it.copy(backendUrl = url) }
    }
}

/** One call to [FakeAccountRepository.openAccount]. */
data class OpenAccountCall(
    val customerId: CustomerId,
    val type: AccountType,
    val currency: String,
    val key: IdempotencyKey,
)

/**
 * Accounts and pots kept in memory.
 *
 * @property failure thrown by every call while it is not null.
 * @property createPotFailure thrown only by [createPot] while it is not null.
 */
class FakeAccountRepository(
    var failure: BackendException? = null,
    var createPotFailure: BackendException? = null,
) : AccountRepository {
    val accounts = mutableListOf<Account>()
    val pots = mutableListOf<Pot>()
    val openAccountCalls = mutableListOf<OpenAccountCall>()

    /** What [isaAllowance] answers; null means the account has none. */
    var allowance: IsaAllowance? = null

    /** The key of every call to [createPot], in order. */
    val createPotKeys = mutableListOf<IdempotencyKey>()

    override suspend fun openAccount(
        customerId: CustomerId,
        type: AccountType,
        currency: String,
        key: IdempotencyKey,
    ): Account {
        openAccountCalls += OpenAccountCall(customerId, type, currency, key)
        failIfAsked()
        return Account(AccountId("account-${accounts.size + 1}"), customerId, type, currency).also { accounts += it }
    }

    override suspend fun account(id: AccountId): Account {
        failIfAsked()
        return accounts.firstOrNull { it.id == id } ?: throw BackendException.NotFound("No account $id")
    }

    override suspend fun accounts(customerId: CustomerId): List<Account> {
        failIfAsked()
        return accounts.filter { it.customerId == customerId }
    }

    override suspend fun isaAllowance(accountId: AccountId): IsaAllowance {
        failIfAsked()
        return allowance ?: throw BackendException.NotFound("Account $accountId has no ISA allowance")
    }

    override suspend fun createPot(
        accountId: AccountId,
        name: String,
        goal: Money,
        style: InvestmentStyle,
        key: IdempotencyKey,
    ): Pot {
        createPotKeys += key
        failIfAsked()
        createPotFailure?.let { throw it }
        return Pot(PotId("pot-${pots.size + 1}"), accountId, name, goal, style).also { pots += it }
    }

    override suspend fun pots(accountId: AccountId): List<Pot> {
        failIfAsked()
        return pots.filter { it.accountId == accountId }
    }

    private fun failIfAsked() {
        failure?.let { throw it }
    }
}

/**
 * Portfolios kept in memory; a pot without one is empty.
 *
 * @property failure thrown by every call while it is not null.
 */
class FakePortfolioRepository(
    var failure: BackendException? = null,
) : PortfolioRepository {
    val portfolios = mutableMapOf<PotId, Portfolio>()

    /** How many times a portfolio was asked for. */
    var calls = 0
        private set

    override suspend fun portfolio(potId: PotId): Portfolio {
        calls++
        failure?.let { throw it }
        return portfolios[potId] ?: Portfolio.empty(potId)
    }

    override suspend fun cashBalance(
        potId: PotId,
        currency: String,
    ): Money = portfolio(potId).cashIn(currency)
}

/** One call to [FakeDepositRepository.requestDeposit]. */
data class RequestDepositCall(
    val potId: PotId,
    val amount: Money,
    val key: IdempotencyKey,
)

/**
 * Deposits kept in memory, newest first.
 *
 * @property failure thrown by every call while it is not null.
 * @property requestFailure thrown only by [requestDeposit] while it is not null.
 */
class FakeDepositRepository(
    var failure: BackendException? = null,
    var requestFailure: BackendException? = null,
) : DepositRepository {
    val deposits = mutableListOf<Deposit>()
    val payments = mutableMapOf<DepositId, Payment>()
    val requestCalls = mutableListOf<RequestDepositCall>()

    override suspend fun requestDeposit(
        potId: PotId,
        amount: Money,
        key: IdempotencyKey,
    ): Deposit {
        requestCalls += RequestDepositCall(potId, amount, key)
        failure?.let { throw it }
        requestFailure?.let { throw it }
        val deposit =
            Deposit(
                id = DepositId("deposit-${deposits.size + 1}"),
                accountId = AccountId("a1"),
                potId = potId,
                amount = amount,
                taxYear = "2026/27",
                status = DepositStatus.REQUESTED,
            )
        deposits.add(0, deposit)
        return deposit
    }

    override suspend fun deposit(
        potId: PotId,
        id: DepositId,
    ): Deposit {
        failure?.let { throw it }
        return deposits.firstOrNull { it.id == id } ?: throw BackendException.NotFound("No deposit $id")
    }

    override suspend fun deposits(potId: PotId): List<Deposit> {
        failure?.let { throw it }
        return deposits.filter { it.potId == potId }
    }

    override suspend fun payment(depositId: DepositId): Payment? {
        failure?.let { throw it }
        return payments[depositId]
    }

    /** Moves a deposit to [status], as the backend does when the bank answers. */
    fun complete(
        id: DepositId,
        status: DepositStatus,
    ) {
        deposits.replaceAll { if (it.id == id) it.copy(status = status) else it }
    }
}

/**
 * The simulated bank: remembers what was approved and rejected.
 *
 * @property failure thrown by every call while it is not null.
 */
class FakeBankSandbox(
    var failure: BackendException? = null,
) : BankSandbox {
    val authorised = mutableListOf<String>()
    val rejected = mutableListOf<String>()

    override suspend fun authorise(consentId: String) {
        failure?.let { throw it }
        authorised += consentId
    }

    override suspend fun reject(consentId: String) {
        failure?.let { throw it }
        rejected += consentId
    }
}

/** One call to [FakeOrderRepository.placeOrder]. */
data class PlaceOrderCall(
    val isin: String,
    val side: OrderSide,
    val quantity: Decimal,
    val key: IdempotencyKey,
)

/**
 * Orders kept in memory, newest first.
 *
 * @property failure thrown by every call while it is not null.
 * @property dealingDate the dealing date given to every order placed.
 */
class FakeOrderRepository(
    var failure: BackendException? = null,
    var dealingDate: LocalDate = LocalDate(2026, 12, 3),
) : OrderRepository {
    val orders = mutableListOf<Order>()
    val placeCalls = mutableListOf<PlaceOrderCall>()

    override suspend fun placeOrder(
        potId: PotId,
        isin: String,
        side: OrderSide,
        quantity: Decimal,
        key: IdempotencyKey,
    ): Order {
        placeCalls += PlaceOrderCall(isin, side, quantity, key)
        failure?.let { throw it }
        val order =
            Order(OrderId("order-${orders.size + 1}"), potId, isin, side, quantity, dealingDate, OrderStatus.ACCEPTED)
        orders.add(0, order)
        return order
    }

    /** Moves an order to [status], as the backend does when its dealing window closes. */
    fun complete(
        id: OrderId,
        status: OrderStatus,
    ) {
        orders.replaceAll { if (it.id == id) it.copy(status = status) else it }
    }

    override suspend fun order(id: OrderId): Order {
        failure?.let { throw it }
        return orders.firstOrNull { it.id == id } ?: throw BackendException.NotFound("No order $id")
    }

    override suspend fun orders(potId: PotId): List<Order> {
        failure?.let { throw it }
        return orders.filter { it.potId == potId }
    }
}

/** A fixed catalogue. */
class FakeInstrumentRepository(
    var instruments: List<Instrument> = emptyList(),
    var failure: BackendException? = null,
) : InstrumentRepository {
    override suspend fun instruments(): List<Instrument> {
        failure?.let { throw it }
        return instruments
    }
}
