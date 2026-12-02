package dev.pots.mobile.domain.repository

import dev.pots.mobile.domain.model.Deposit
import dev.pots.mobile.domain.model.DepositId
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.Payment
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Money

/** Deposits and the bank payments behind them. Every function throws a `BackendException` on failure. */
interface DepositRepository {
    /** Asks to pay [amount] into a pot. The deposit comes back as requested; it completes later. */
    suspend fun requestDeposit(
        potId: PotId,
        amount: Money,
        key: IdempotencyKey,
    ): Deposit

    suspend fun deposit(
        potId: PotId,
        id: DepositId,
    ): Deposit

    /** The deposits of a pot, newest first. */
    suspend fun deposits(potId: PotId): List<Deposit>

    /** The bank payment of a deposit, or null while the backend has not created it yet. */
    suspend fun payment(depositId: DepositId): Payment?
}
