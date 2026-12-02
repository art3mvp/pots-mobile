package dev.pots.mobile.domain.model

import dev.pots.mobile.domain.money.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PotTest {
    private val pot =
        Pot(
            id = PotId("pot-1"),
            accountId = AccountId("account-1"),
            name = "House deposit",
            goal = Money.parse("20000.00", "GBP"),
            style = InvestmentStyle.BALANCED,
        )

    @Test
    fun progressIsTheShareOfTheGoalReached() {
        assertEquals(0.25f, pot.progress(Money.parse("5000.00", "GBP")))
    }

    @Test
    fun progressIsZeroForAnEmptyPot() {
        assertEquals(0f, pot.progress(Money.zero("GBP")))
    }

    @Test
    fun progressStopsAtOneWhenTheGoalIsPassed() {
        assertEquals(1f, pot.progress(Money.parse("25000.00", "GBP")))
    }

    @Test
    fun progressNeedsTheCurrencyOfTheGoal() {
        assertFailsWith<IllegalArgumentException> { pot.progress(Money.parse("1.00", "EUR")) }
    }
}
