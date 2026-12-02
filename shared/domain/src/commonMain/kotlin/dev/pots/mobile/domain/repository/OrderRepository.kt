package dev.pots.mobile.domain.repository

import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.Order
import dev.pots.mobile.domain.model.OrderId
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Decimal

/** Buy and sell orders. Every function throws a `BackendException` on failure. */
interface OrderRepository {
    /** Places an order. It comes back as accepted; it is executed when its dealing window closes. */
    suspend fun placeOrder(
        potId: PotId,
        isin: String,
        side: OrderSide,
        quantity: Decimal,
        key: IdempotencyKey,
    ): Order

    suspend fun order(id: OrderId): Order

    /** The orders of a pot, newest first; empty if it has none. */
    suspend fun orders(potId: PotId): List<Order>
}
