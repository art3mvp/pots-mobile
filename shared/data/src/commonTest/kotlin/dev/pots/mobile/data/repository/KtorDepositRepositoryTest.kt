package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.FakeBackend
import dev.pots.mobile.data.remote.problem
import dev.pots.mobile.domain.model.DepositId
import dev.pots.mobile.domain.model.DepositStatus
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.Payment
import dev.pots.mobile.domain.model.PaymentStatus
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Money
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class KtorDepositRepositoryTest {
    private fun depositJson(status: String) =
        """{"id":"d1","accountId":"a1","potId":"p1","amount":{"amount":"500.00","currency":"GBP"},""" +
            """"taxYear":"2026/27","status":"$status"}"""

    @Test
    fun requestsADeposit() =
        runTest {
            val backend = FakeBackend.answering(depositJson("REQUESTED"), HttpStatusCode.Accepted)

            val deposit =
                KtorDepositRepository(backend.client)
                    .requestDeposit(PotId("p1"), Money.parse("500.00", "GBP"), IdempotencyKey("key-1"))

            assertEquals(DepositStatus.REQUESTED, deposit.status)
            assertEquals(Money.parse("500.00", "GBP"), deposit.amount)
            assertEquals("2026/27", deposit.taxYear)
            assertEquals("POST", backend.last.method)
            assertEquals("http://backend.test/v1/pots/p1/deposits", backend.last.url)
            assertEquals("key-1", backend.last.idempotencyKey)
            assertEquals("""{"amount":{"amount":"500.00","currency":"GBP"}}""", backend.last.body)
        }

    @Test
    fun readsADeposit() =
        runTest {
            val backend = FakeBackend.answering(depositJson("SETTLED"))

            val deposit = KtorDepositRepository(backend.client).deposit(PotId("p1"), DepositId("d1"))

            assertEquals(DepositStatus.SETTLED, deposit.status)
            assertEquals("http://backend.test/v1/pots/p1/deposits/d1", backend.last.url)
        }

    @Test
    fun readsThePaymentOfADeposit() =
        runTest {
            val backend =
                FakeBackend.answering(
                    """{"depositId":"d1","status":"AWAITING_AUTHORISATION","consentId":"consent-1"}""",
                )

            val payment = KtorDepositRepository(backend.client).payment(DepositId("d1"))

            assertEquals(Payment(DepositId("d1"), PaymentStatus.AWAITING_AUTHORISATION, "consent-1"), payment)
            assertEquals("http://backend.test/v1/deposits/d1/payment", backend.last.url)
        }

    @Test
    fun aPaymentWithoutConsentYetHasNone() =
        runTest {
            val backend =
                FakeBackend.answering(
                    """{"depositId":"d1","status":"AWAITING_AUTHORISATION","consentId":null}""",
                )

            assertNull(KtorDepositRepository(backend.client).payment(DepositId("d1"))?.consentId)
        }

    @Test
    fun aPaymentTheLedgerDoesNotKnowYetIsNull() =
        runTest {
            val backend = FakeBackend { problem(HttpStatusCode.NotFound, "No payment for deposit d1") }

            assertNull(KtorDepositRepository(backend.client).payment(DepositId("d1")))
        }

    @Test
    fun listsTheDepositsOfAPot() =
        runTest {
            val backend = FakeBackend.answering("[${depositJson("SETTLED")},${depositJson("REQUESTED")}]")

            val deposits = KtorDepositRepository(backend.client).deposits(PotId("p1"))

            assertEquals(listOf(DepositStatus.SETTLED, DepositStatus.REQUESTED), deposits.map { it.status })
            assertEquals("http://backend.test/v1/pots/p1/deposits", backend.last.url)
        }
}
