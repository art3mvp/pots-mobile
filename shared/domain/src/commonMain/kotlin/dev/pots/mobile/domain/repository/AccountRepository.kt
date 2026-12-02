package dev.pots.mobile.domain.repository

import dev.pots.mobile.domain.model.Account
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.IsaAllowance
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.money.Money

/** Accounts and their pots. Every function throws a `BackendException` on failure. */
interface AccountRepository {
    suspend fun openAccount(
        customerId: CustomerId,
        type: AccountType,
        currency: String,
        key: IdempotencyKey,
    ): Account

    suspend fun account(id: AccountId): Account

    /** The accounts of a customer, oldest first; empty if the customer has none. */
    suspend fun accounts(customerId: CustomerId): List<Account>

    /** The ISA allowance of an account for the current tax year. Only an ISA has one. */
    suspend fun isaAllowance(accountId: AccountId): IsaAllowance

    suspend fun createPot(
        accountId: AccountId,
        name: String,
        goal: Money,
        style: InvestmentStyle,
        key: IdempotencyKey,
    ): Pot

    /** The pots of an account, oldest first. */
    suspend fun pots(accountId: AccountId): List<Pot>
}
