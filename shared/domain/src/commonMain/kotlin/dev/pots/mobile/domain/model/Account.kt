package dev.pots.mobile.domain.model

/** The tax wrapper of an account. */
enum class AccountType {
    /** Stocks and shares ISA: tax-free, with a yearly limit on what can be paid in. */
    ISA,

    /** General investment account: no limit and no tax advantage. */
    GIA,
    ;

    val hasContributionLimit: Boolean get() = this == ISA
}

/**
 * An investment account. It holds no money itself: money lives in its pots.
 *
 * @property currency ISO 4217 code of every amount in the account.
 */
data class Account(
    val id: AccountId,
    val customerId: CustomerId,
    val type: AccountType,
    val currency: String,
)
