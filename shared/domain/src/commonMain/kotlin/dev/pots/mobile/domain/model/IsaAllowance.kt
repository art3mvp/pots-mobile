package dev.pots.mobile.domain.model

import dev.pots.mobile.domain.money.Money

/**
 * How much of the yearly ISA allowance an account has used.
 *
 * @property taxYear the UK tax year the figures are for, for example `2026/27`.
 * @property limit what may be paid in during the whole tax year.
 * @property used paid in so far, including deposits still waiting for the bank.
 * @property remaining what may still be paid in.
 */
data class IsaAllowance(
    val taxYear: String,
    val limit: Money,
    val used: Money,
    val remaining: Money,
) {
    /** Whether a deposit of [amount] still fits in the allowance. */
    fun allows(amount: Money): Boolean = amount <= remaining
}
