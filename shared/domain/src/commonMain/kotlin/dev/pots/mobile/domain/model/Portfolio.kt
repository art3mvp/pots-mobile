package dev.pots.mobile.domain.model

import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.money.Money

/**
 * Units of one instrument held in a pot.
 *
 * @property lastPrice price per unit of the most recent execution.
 * @property value what the holding is worth at [lastPrice].
 */
data class Holding(
    val isin: String,
    val quantity: Decimal,
    val lastPrice: Decimal,
    val value: Money,
)

/**
 * What a pot contains: uninvested cash and holdings. It is built from events on the backend, so
 * it can lag a moment behind a deposit or an order that has just completed.
 *
 * @property cash uninvested money, one entry per currency; empty before the first deposit.
 */
data class Portfolio(
    val potId: PotId,
    val cash: List<Money>,
    val holdings: List<Holding>,
) {
    /** Uninvested money in [currency]; zero if the pot has none. */
    fun cashIn(currency: String): Money = cash.firstOrNull { it.currency == currency } ?: Money.zero(currency)

    /** Cash plus the value of every holding in [currency]. */
    fun totalValue(currency: String): Money =
        holdings
            .map { it.value }
            .filter { it.currency == currency }
            .fold(cashIn(currency)) { total, value -> total + value }

    companion object {
        /** A pot with nothing in it yet. */
        fun empty(potId: PotId): Portfolio = Portfolio(potId = potId, cash = emptyList(), holdings = emptyList())
    }
}
