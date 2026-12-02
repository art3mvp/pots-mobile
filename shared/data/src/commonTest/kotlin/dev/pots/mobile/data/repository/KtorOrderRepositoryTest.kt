package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.FakeBackend
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.Order
import dev.pots.mobile.domain.model.OrderId
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.domain.model.OrderStatus
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Decimal
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class KtorOrderRepositoryTest {
    private fun orderJson(status: String) =
        """{"id":"o1","potId":"p1","isin":"IE00B4L5Y983","side":"BUY","quantity":"2.5",""" +
            """"dealingDate":"2026-12-03","status":"$status"}"""

    @Test
    fun placesAnOrder() =
        runTest {
            val backend = FakeBackend.answering(orderJson("ACCEPTED"), HttpStatusCode.Accepted)

            val order =
                KtorOrderRepository(backend.client).placeOrder(
                    potId = PotId("p1"),
                    isin = "IE00B4L5Y983",
                    side = OrderSide.BUY,
                    quantity = Decimal.parse("2.50"),
                    key = IdempotencyKey("key-1"),
                )

            assertEquals(
                Order(
                    id = OrderId("o1"),
                    potId = PotId("p1"),
                    isin = "IE00B4L5Y983",
                    side = OrderSide.BUY,
                    quantity = Decimal.parse("2.5"),
                    dealingDate = LocalDate(2026, 12, 3),
                    status = OrderStatus.ACCEPTED,
                ),
                order,
            )
            assertEquals("POST", backend.last.method)
            assertEquals("http://backend.test/v1/orders", backend.last.url)
            assertEquals("key-1", backend.last.idempotencyKey)
            assertEquals(
                """{"potId":"p1","isin":"IE00B4L5Y983","side":"BUY","quantity":"2.5"}""",
                backend.last.body,
            )
        }

    @Test
    fun readsAnOrder() =
        runTest {
            val backend = FakeBackend.answering(orderJson("FILLED"))

            val order = KtorOrderRepository(backend.client).order(OrderId("o1"))

            assertEquals(OrderStatus.FILLED, order.status)
            assertEquals("http://backend.test/v1/orders/o1", backend.last.url)
        }

    @Test
    fun listsTheOrdersOfAPot() =
        runTest {
            val backend = FakeBackend.answering("[${orderJson("FILLED")},${orderJson("ACCEPTED")}]")

            val orders = KtorOrderRepository(backend.client).orders(PotId("p1"))

            assertEquals(listOf(OrderStatus.FILLED, OrderStatus.ACCEPTED), orders.map { it.status })
            assertEquals("http://backend.test/v1/orders?potId=p1", backend.last.url)
        }
}
