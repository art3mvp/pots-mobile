package dev.pots.mobile.data.remote

import dev.pots.mobile.data.repository.KtorAccountRepository
import dev.pots.mobile.data.repository.KtorBankSandbox
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.IdempotencyKey
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BackendClientTest {
    @Test
    fun theAddressOfTheBackendIsAskedBeforeEveryRequest() =
        runTest {
            val backend = FakeBackend.answering("{}")

            backend.client.get("v1/instruments")
            backend.baseUrl = "https://192.168.1.20:8443"
            backend.client.get("v1/instruments")

            assertEquals(
                listOf("http://backend.test/v1/instruments", "https://192.168.1.20:8443/v1/instruments"),
                backend.received.map { it.url },
            )
        }

    private val accountJson = """{"id":"a1","customerId":"c1","type":"ISA","currency":"GBP"}"""

    @Test
    fun notFoundBecomesNotFoundWithTheBackendsExplanation() =
        runTest {
            val backend = FakeBackend { problem(HttpStatusCode.NotFound, "Account a1 not found") }

            val error = assertFailsWith<BackendException.NotFound> { accounts(backend).account(AccountId("a1")) }

            assertEquals("Account a1 not found", error.message)
        }

    @Test
    fun unprocessableContentBecomesRejected() =
        runTest {
            val backend =
                FakeBackend { problem(HttpStatusCode.UnprocessableEntity, "Pot name must be 1 to 60 characters") }

            val error = assertFailsWith<BackendException.Rejected> { accounts(backend).account(AccountId("a1")) }

            assertEquals("Pot name must be 1 to 60 characters", error.message)
        }

    @Test
    fun theIsaAllowanceProblemTypeBecomesItsOwnError() =
        runTest {
            val backend =
                FakeBackend {
                    problem(
                        status = HttpStatusCode.UnprocessableEntity,
                        detail = "Deposit exceeds the ISA allowance",
                        type = ISA_ALLOWANCE_EXCEEDED_TYPE,
                    )
                }

            assertFailsWith<BackendException.IsaAllowanceExceeded> { accounts(backend).account(AccountId("a1")) }
        }

    @Test
    fun anErrorWithoutProblemDetailsStillBecomesABackendException() =
        runTest {
            val backend = FakeBackend { respond("<html>oops</html>", HttpStatusCode.InternalServerError) }

            val error = assertFailsWith<BackendException.Unexpected> { accounts(backend).account(AccountId("a1")) }

            assertEquals("HTTP 500", error.message)
        }

    @Test
    fun anAnswerThatCannotBeReadIsUnexpected() =
        runTest {
            val backend = FakeBackend.answering("""{"id":"a1"}""")

            assertFailsWith<BackendException.Unexpected> { accounts(backend).account(AccountId("a1")) }
        }

    @Test
    fun anUnknownEnumValueIsUnexpected() =
        runTest {
            val backend = FakeBackend.answering("""{"id":"a1","customerId":"c1","type":"SIPP","currency":"GBP"}""")

            val error = assertFailsWith<BackendException.Unexpected> { accounts(backend).account(AccountId("a1")) }

            assertEquals("Unknown AccountType: SIPP", error.message)
        }

    @Test
    fun aReadIsRepeatedAfterAConnectionFailure() =
        runTest {
            var calls = 0
            val backend = FakeBackend { if (++calls == 1) throw IOException("connection reset") else json(accountJson) }

            accounts(backend).account(AccountId("a1"))

            assertEquals(2, backend.received.size)
        }

    @Test
    fun aWriteWithAnIdempotencyKeyIsRepeatedWithTheSameKey() =
        runTest {
            var calls = 0
            val backend =
                FakeBackend {
                    if (++calls == 1) problem(HttpStatusCode.ServiceUnavailable, "starting") else json(accountJson)
                }

            accounts(backend).openAccount(CustomerId("c1"), AccountType.ISA, "GBP", IdempotencyKey("key-1"))

            assertEquals(listOf("key-1", "key-1"), backend.received.map { it.idempotencyKey })
        }

    @Test
    fun aWriteWithoutAnIdempotencyKeyIsNotRepeated() =
        runTest {
            val backend = FakeBackend { throw IOException("connection reset") }

            assertFailsWith<BackendException.Unreachable> { KtorBankSandbox(backend.client).authorise("consent-1") }

            assertEquals(1, backend.received.size)
        }

    @Test
    fun givesUpAsUnreachableAfterTheRetries() =
        runTest {
            val backend = FakeBackend { throw IOException("no route to host") }

            assertFailsWith<BackendException.Unreachable> { accounts(backend).account(AccountId("a1")) }

            assertEquals(3, backend.received.size)
        }

    @Test
    fun givesUpAsUnavailableWhenTheGatewayKeepsFailing() =
        runTest {
            val backend = FakeBackend { problem(HttpStatusCode.ServiceUnavailable, "Broker is not connected") }

            val error = assertFailsWith<BackendException.Unavailable> { accounts(backend).account(AccountId("a1")) }

            assertEquals("Broker is not connected", error.message)
        }

    private fun accounts(backend: FakeBackend) = KtorAccountRepository(backend.client)
}
