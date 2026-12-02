package dev.pots.mobile.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PaymentTest {
    private val depositId = DepositId("deposit-1")

    @Test
    fun aPaymentAwaitingAuthorisationHasAConsentToAuthorise() {
        val payment = Payment(depositId, PaymentStatus.AWAITING_AUTHORISATION, consentId = "consent-1")

        assertEquals("consent-1", payment.consentToAuthorise)
    }

    @Test
    fun aSubmittedPaymentHasNothingLeftToAuthorise() {
        val payment = Payment(depositId, PaymentStatus.SUBMITTED, consentId = "consent-1")

        assertNull(payment.consentToAuthorise)
    }
}
