package dev.pots.mobile.domain.model

import dev.pots.mobile.domain.money.Money

/**
 * Something a pot can buy or sell.
 *
 * @property isin identifier of the instrument; what an order refers to.
 * @property name name shown to the customer.
 * @property indicativePrice a recent price per unit, for estimates only: an order is executed at
 * the price of its dealing window, which is not known when the order is placed.
 */
data class Instrument(
    val isin: String,
    val name: String,
    val indicativePrice: Money,
)
