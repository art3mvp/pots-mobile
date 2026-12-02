package dev.pots.mobile.domain.repository

import dev.pots.mobile.domain.model.Portfolio
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Money

/** What pots contain. Every function throws a `BackendException` on failure. */
interface PortfolioRepository {
    /** Cash and holdings of a pot; an empty portfolio if nothing has happened in the pot yet. */
    suspend fun portfolio(potId: PotId): Portfolio

    /** Cash available to invest, straight from the ledger, so it is never behind. */
    suspend fun cashBalance(
        potId: PotId,
        currency: String,
    ): Money
}
