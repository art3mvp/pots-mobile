package dev.pots.mobile.feature

import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.feature.home.HomeUiState
import dev.pots.mobile.feature.home.PotSummary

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

    fun gbp(amount: String): Money = Money.parse(amount, "GBP")
}
