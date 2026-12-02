package dev.pots.mobile.domain.repository

/**
 * The customer's side of the simulated bank: approving or rejecting a payment, which with a real
 * bank happens in the bank's own app. Every function throws a `BackendException` on failure.
 */
interface BankSandbox {
    suspend fun authorise(consentId: String)

    suspend fun reject(consentId: String)
}
