package dev.pots.mobile.feature

import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.Deposit
import dev.pots.mobile.domain.model.DepositId
import dev.pots.mobile.domain.model.DepositStatus
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.IsaAllowance
import dev.pots.mobile.domain.model.Order
import dev.pots.mobile.domain.model.OrderId
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.domain.model.OrderStatus
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.feature.home.HomeUiState
import dev.pots.mobile.feature.home.PotSummary
import dev.pots.mobile.feature.potdetail.HoldingLine
import dev.pots.mobile.feature.potdetail.OrderLine
import dev.pots.mobile.feature.potdetail.PotDetailUiState
import kotlinx.datetime.LocalDate

/** Realistic content for screen tests. */
internal object Samples {
    private val accountId = AccountId("a1")

    val house =
        PotSummary(
            pot = Pot(PotId("p1"), accountId, "House deposit", gbp("25000.00"), InvestmentStyle.BALANCED),
            value = gbp("9480.00"),
        )
    val trip =
        PotSummary(
            pot = Pot(PotId("p2"), accountId, "Japan trip", gbp("4000.00"), InvestmentStyle.CAUTIOUS),
            value = gbp("3000.00"),
        )

    val homeWithPots = HomeUiState.Content(AccountType.ISA, total = gbp("12480.00"), pots = listOf(house, trip))
    val homeWithoutPots = HomeUiState.Content(AccountType.ISA, total = gbp("0.00"), pots = emptyList())

    private val equityOrder =
        Order(
            id = OrderId("o1"),
            potId = house.pot.id,
            isin = "IE00B4L5Y983",
            side = OrderSide.BUY,
            quantity = Decimal.parse("12.5"),
            dealingDate = LocalDate(2026, 12, 3),
            status = OrderStatus.FILLED,
        )

    val potDetail =
        PotDetailUiState.Content(
            pot = house.pot,
            value = gbp("9480.00"),
            cash = gbp("1250.00"),
            holdings =
                listOf(
                    HoldingLine("Global Equity ETF", Decimal.parse("75"), gbp("6160.50")),
                    HoldingLine("UK Gilts ETF", Decimal.parse("15.79"), gbp("2069.50")),
                ),
            deposits =
                listOf(
                    Deposit(
                        DepositId("d2"),
                        accountId,
                        house.pot.id,
                        gbp("500.00"),
                        "2026/27",
                        DepositStatus.REQUESTED,
                    ),
                    Deposit(DepositId("d1"), accountId, house.pot.id, gbp("9000.00"), "2026/27", DepositStatus.SETTLED),
                ),
            orders =
                listOf(
                    OrderLine(
                        equityOrder.copy(id = OrderId("o2"), side = OrderSide.SELL, status = OrderStatus.ACCEPTED),
                        "UK Gilts ETF",
                    ),
                    OrderLine(equityOrder, "Global Equity ETF"),
                ),
        )

    val newPotDetail =
        PotDetailUiState.Content(
            pot = trip.pot,
            value = gbp("0.00"),
            cash = gbp("0.00"),
            holdings = emptyList(),
            deposits = emptyList(),
            orders = emptyList(),
        )

    val allowance = IsaAllowance("2026/27", gbp("20000.00"), gbp("19250.00"), gbp("750.00"))

    fun gbp(amount: String): Money = Money.parse(amount, "GBP")
}
