package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.FakeBackend
import dev.pots.mobile.domain.model.Account
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.IsaAllowance
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Money
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class KtorAccountRepositoryTest {
    private val accountJson = """{"id":"a1","customerId":"c1","type":"ISA","currency":"GBP"}"""
    private val potJson =
        """{"id":"p1","accountId":"a1","name":"House deposit",""" +
            """"goal":{"amount":"25000.00","currency":"GBP"},"style":"BALANCED"}"""
    private val pot =
        Pot(PotId("p1"), AccountId("a1"), "House deposit", Money.parse("25000.00", "GBP"), InvestmentStyle.BALANCED)

    @Test
    fun opensAnAccount() =
        runTest {
            val backend = FakeBackend.answering(accountJson)

            val account =
                KtorAccountRepository(backend.client)
                    .openAccount(CustomerId("c1"), AccountType.ISA, "GBP", IdempotencyKey("key-1"))

            assertEquals(Account(AccountId("a1"), CustomerId("c1"), AccountType.ISA, "GBP"), account)
            assertEquals("POST", backend.last.method)
            assertEquals("http://backend.test/v1/accounts", backend.last.url)
            assertEquals("key-1", backend.last.idempotencyKey)
            assertEquals("""{"customerId":"c1","type":"ISA","currency":"GBP"}""", backend.last.body)
        }

    @Test
    fun readsAnAccount() =
        runTest {
            val backend = FakeBackend.answering(accountJson)

            val account = KtorAccountRepository(backend.client).account(AccountId("a1"))

            assertEquals(AccountType.ISA, account.type)
            assertEquals("GET", backend.last.method)
            assertEquals("http://backend.test/v1/accounts/a1", backend.last.url)
        }

    @Test
    fun listsTheAccountsOfACustomer() =
        runTest {
            val backend = FakeBackend.answering("[$accountJson]")

            val accounts = KtorAccountRepository(backend.client).accounts(CustomerId("c1"))

            assertEquals(listOf(Account(AccountId("a1"), CustomerId("c1"), AccountType.ISA, "GBP")), accounts)
            assertEquals("GET", backend.last.method)
            assertEquals("http://backend.test/v1/accounts?customerId=c1", backend.last.url)
        }

    @Test
    fun readsTheIsaAllowance() =
        runTest {
            val backend =
                FakeBackend.answering(
                    """{"taxYear":"2026/27","limit":{"amount":"20000.00","currency":"GBP"},""" +
                        """"used":{"amount":"16234.56","currency":"GBP"},""" +
                        """"remaining":{"amount":"3765.44","currency":"GBP"}}""",
                )

            val allowance = KtorAccountRepository(backend.client).isaAllowance(AccountId("a1"))

            assertEquals(
                IsaAllowance(
                    taxYear = "2026/27",
                    limit = Money.parse("20000.00", "GBP"),
                    used = Money.parse("16234.56", "GBP"),
                    remaining = Money.parse("3765.44", "GBP"),
                ),
                allowance,
            )
            assertEquals("http://backend.test/v1/accounts/a1/isa-allowance", backend.last.url)
        }

    @Test
    fun createsAPotSendingTheGoalAsDecimalText() =
        runTest {
            val backend = FakeBackend.answering(potJson)

            val created =
                KtorAccountRepository(backend.client).createPot(
                    accountId = AccountId("a1"),
                    name = "House deposit",
                    goal = Money.parse("25000", "GBP"),
                    style = InvestmentStyle.BALANCED,
                    key = IdempotencyKey("key-2"),
                )

            assertEquals(pot, created)
            assertEquals("http://backend.test/v1/accounts/a1/pots", backend.last.url)
            assertEquals("key-2", backend.last.idempotencyKey)
            assertEquals(
                """{"name":"House deposit","goal":{"amount":"25000.00","currency":"GBP"},"style":"BALANCED"}""",
                backend.last.body,
            )
        }

    @Test
    fun listsThePotsOfAnAccount() =
        runTest {
            val backend = FakeBackend.answering("[$potJson]")

            val pots = KtorAccountRepository(backend.client).pots(AccountId("a1"))

            assertEquals(listOf(pot), pots)
            assertEquals("http://backend.test/v1/accounts/a1/pots", backend.last.url)
        }
}
