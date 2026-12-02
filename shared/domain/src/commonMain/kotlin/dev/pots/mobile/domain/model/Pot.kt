package dev.pots.mobile.domain.model

import dev.pots.mobile.domain.money.Money

/** How much risk a pot takes, from least to most. */
enum class InvestmentStyle {
    CAUTIOUS,
    BALANCED,
    ADVENTUROUS,
}

/**
 * Money set aside for one goal, invested in one style.
 *
 * @property goal the amount the customer wants to reach.
 */
data class Pot(
    val id: PotId,
    val accountId: AccountId,
    val name: String,
    val goal: Money,
    val style: InvestmentStyle,
) {
    /**
     * How far [value] is towards the goal, from 0 (nothing) to 1 (reached or passed).
     *
     * @param value what the pot is worth now, in the currency of the goal.
     */
    fun progress(value: Money): Float {
        require(value.currency == goal.currency) { "Value and goal must be in the same currency" }
        if (!goal.isPositive || !value.isPositive) return 0f
        return (value.minorUnits.toDouble() / goal.minorUnits.toDouble()).coerceAtMost(1.0).toFloat()
    }

    companion object {
        /** Longest name the backend accepts. */
        const val MAX_NAME_LENGTH = 60
    }
}
