package dev.pots.mobile.domain.model

/**
 * Who is using the app and which account they opened. While there is no sign-in, the customer id
 * is generated on the device and the session is all the app remembers between launches.
 */
data class Session(
    val customerId: CustomerId,
    val accountId: AccountId,
)
