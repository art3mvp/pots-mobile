package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.backendCall
import dev.pots.mobile.domain.repository.BankSandbox
import io.ktor.client.HttpClient
import io.ktor.client.request.post

/** [BankSandbox] backed by the sandbox endpoints of the simulated bank. */
class KtorBankSandbox(
    private val client: HttpClient,
) : BankSandbox {
    override suspend fun authorise(consentId: String) {
        backendCall { client.post("sandbox/consents/$consentId/authorise") }
    }

    override suspend fun reject(consentId: String) {
        backendCall { client.post("sandbox/consents/$consentId/reject") }
    }
}
