package dev.pots.mobile.domain.model

import dev.pots.mobile.domain.money.Money

/** Where a deposit is in its life. [SETTLED] and [FAILED] are final. */
enum class DepositStatus {
    /** Taken; the money has not arrived from the bank yet. */
    REQUESTED,

    /** The money arrived and is in the pot. */
    SETTLED,

    /** The bank declined or the customer rejected the payment; no money moved. */
    FAILED,
    ;

    val isFinal: Boolean get() = this != REQUESTED
}

/**
 * A request to pay money from the customer's bank into a pot.
 *
 * @property taxYear the UK tax year the deposit counts towards, for example `2026/27`.
 */
data class Deposit(
    val id: DepositId,
    val accountId: AccountId,
    val potId: PotId,
    val amount: Money,
    val taxYear: String,
    val status: DepositStatus,
)

/** Where the bank payment behind a deposit is. [SETTLED] and [FAILED] are final. */
enum class PaymentStatus {
    /** The customer has to approve the payment at their bank. */
    AWAITING_AUTHORISATION,

    /** Approved and sent to the bank; waiting for the bank to execute it. */
    SUBMITTED,
    SETTLED,
    FAILED,
}

/**
 * The bank payment that collects the money for a deposit.
 *
 * @property consentId what the customer approves at the bank; null until the bank has issued it.
 */
data class Payment(
    val depositId: DepositId,
    val status: PaymentStatus,
    val consentId: String?,
) {
    /** The consent the customer still has to approve, or null if there is nothing to approve. */
    val consentToAuthorise: String?
        get() = consentId.takeIf { status == PaymentStatus.AWAITING_AUTHORISATION }
}
