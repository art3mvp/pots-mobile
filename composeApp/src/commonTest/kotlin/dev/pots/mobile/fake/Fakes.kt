package dev.pots.mobile.fake

import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.Account
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.Portfolio
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.domain.repository.AccountRepository
import dev.pots.mobile.domain.repository.PortfolioRepository
import dev.pots.mobile.domain.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow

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
 */
class FakeAccountRepository(
    var failure: BackendException? = null,
) : AccountRepository {
    val accounts = mutableListOf<Account>()
    val pots = mutableListOf<Pot>()
    val openAccountCalls = mutableListOf<OpenAccountCall>()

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

    override suspend fun createPot(
        accountId: AccountId,
        name: String,
        goal: Money,
        style: InvestmentStyle,
        key: IdempotencyKey,
    ): Pot {
        failIfAsked()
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

    override suspend fun portfolio(potId: PotId): Portfolio {
        failure?.let { throw it }
        return portfolios[potId] ?: Portfolio.empty(potId)
    }

    override suspend fun cashBalance(
        potId: PotId,
        currency: String,
    ): Money = portfolio(potId).cashIn(currency)
}
