package dev.pots.mobile.domain.model

import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.money.Money
import kotlin.test.Test
import kotlin.test.assertEquals

class PortfolioTest {
    private val potId = PotId("pot-1")

    @Test
    fun anEmptyPortfolioIsWorthNothing() {
        val portfolio = Portfolio.empty(potId)

        assertEquals(Money.zero("GBP"), portfolio.cashIn("GBP"))
        assertEquals(Money.zero("GBP"), portfolio.totalValue("GBP"))
    }

    @Test
    fun totalValueIsCashPlusHoldings() {
        val portfolio =
            Portfolio(
                potId = potId,
                cash = listOf(Money.parse("253.58", "GBP")),
                holdings =
                    listOf(
                        holding(isin = "IE00B4L5Y983", value = "246.42"),
                        holding(isin = "IE00B1FZS798", value = "131.07"),
                    ),
            )

        assertEquals(Money.parse("253.58", "GBP"), portfolio.cashIn("GBP"))
        assertEquals(Money.parse("631.07", "GBP"), portfolio.totalValue("GBP"))
    }

    private fun holding(
        isin: String,
        value: String,
    ) = Holding(
        isin = isin,
        quantity = Decimal.parse("1"),
        lastPrice = Decimal.parse(value),
        value = Money.parse(value, "GBP"),
    )
}
