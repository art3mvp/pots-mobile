package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.FakeBackend
import dev.pots.mobile.domain.model.Holding
import dev.pots.mobile.domain.model.Portfolio
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.money.Money
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class KtorPortfolioRepositoryTest {
    @Test
    fun readsCashAndHoldings() =
        runTest {
            val backend =
                FakeBackend.answering(
                    """
                    {"potId":"p1",
                     "cash":[{"amount":"253.58","currency":"GBP"}],
                     "holdings":[{"isin":"IE00B4L5Y983","quantity":"3","lastPrice":"82.14",
                                  "value":{"amount":"246.42","currency":"GBP"}}]}
                    """.trimIndent(),
                )

            val portfolio = KtorPortfolioRepository(backend.client).portfolio(PotId("p1"))

            assertEquals(
                Portfolio(
                    potId = PotId("p1"),
                    cash = listOf(Money.parse("253.58", "GBP")),
                    holdings =
                        listOf(
                            Holding(
                                isin = "IE00B4L5Y983",
                                quantity = Decimal.parse("3"),
                                lastPrice = Decimal.parse("82.14"),
                                value = Money.parse("246.42", "GBP"),
                            ),
                        ),
                ),
                portfolio,
            )
            assertEquals("http://backend.test/v1/pots/p1/portfolio", backend.last.url)
        }

    @Test
    fun aPotWithNoActivityHasAnEmptyPortfolio() =
        runTest {
            val backend = FakeBackend.answering("""{"potId":"p1","cash":[],"holdings":[]}""")

            assertEquals(Portfolio.empty(PotId("p1")), KtorPortfolioRepository(backend.client).portfolio(PotId("p1")))
        }

    @Test
    fun readsTheCashBalanceFromTheLedger() =
        runTest {
            val backend = FakeBackend.answering("""{"potId":"p1","amount":"500.00","currency":"GBP"}""")

            val balance = KtorPortfolioRepository(backend.client).cashBalance(PotId("p1"), "GBP")

            assertEquals(Money.parse("500.00", "GBP"), balance)
            assertEquals("http://backend.test/v1/pots/p1/cash-balance?currency=GBP", backend.last.url)
        }
}
