package dev.pots.mobile.domain.model

import dev.pots.mobile.domain.money.Money
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IsaAllowanceTest {
    private val allowance =
        IsaAllowance(taxYear = "2026/27", limit = gbp("20000.00"), used = gbp("19000.00"), remaining = gbp("1000.00"))

    @Test
    fun aDepositUpToWhatRemainsFits() {
        assertTrue(allowance.allows(gbp("999.99")))
        assertTrue(allowance.allows(gbp("1000.00")))
    }

    @Test
    fun aDepositOverWhatRemainsDoesNot() {
        assertFalse(allowance.allows(gbp("1000.01")))
    }

    private fun gbp(amount: String) = Money.parse(amount, "GBP")
}
