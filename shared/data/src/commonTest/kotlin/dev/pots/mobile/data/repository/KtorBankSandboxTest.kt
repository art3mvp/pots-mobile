package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.FakeBackend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class KtorBankSandboxTest {
    private val consentJson = """{"consentId":"consent-1","status":"AUTHORISED"}"""

    @Test
    fun authorisesAConsent() =
        runTest {
            val backend = FakeBackend.answering(consentJson)

            KtorBankSandbox(backend.client).authorise("consent-1")

            assertEquals("POST", backend.last.method)
            assertEquals("http://backend.test/sandbox/consents/consent-1/authorise", backend.last.url)
        }

    @Test
    fun rejectsAConsent() =
        runTest {
            val backend = FakeBackend.answering(consentJson)

            KtorBankSandbox(backend.client).reject("consent-1")

            assertEquals("http://backend.test/sandbox/consents/consent-1/reject", backend.last.url)
        }
}
