package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.OrderDto
import dev.pots.mobile.data.remote.OrderRequestDto
import dev.pots.mobile.data.remote.backendCall
import dev.pots.mobile.data.remote.idempotencyKey
import dev.pots.mobile.data.remote.toDomain
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.Order
import dev.pots.mobile.domain.model.OrderId
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.repository.OrderRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

/** [OrderRepository] backed by the dealing service's REST API. */
class KtorOrderRepository(
    private val client: HttpClient,
) : OrderRepository {
    override suspend fun placeOrder(
        potId: PotId,
        isin: String,
        side: OrderSide,
        quantity: Decimal,
        key: IdempotencyKey,
    ): Order =
        backendCall {
            client
                .post("v1/orders") {
                    idempotencyKey(key)
                    setBody(OrderRequestDto(potId.value, isin, side.name, quantity.toString()))
                }.body<OrderDto>()
                .toDomain()
        }

    override suspend fun order(id: OrderId): Order =
        backendCall {
            client.get("v1/orders/${id.value}").body<OrderDto>().toDomain()
        }

    override suspend fun orders(potId: PotId): List<Order> =
        backendCall {
            client
                .get("v1/orders") { parameter("potId", potId.value) }
                .body<List<OrderDto>>()
                .map { it.toDomain() }
        }
}
