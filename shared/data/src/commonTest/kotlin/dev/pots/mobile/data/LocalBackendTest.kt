package dev.pots.mobile.data

import kotlin.test.Test
import kotlin.test.assertEquals

class LocalBackendTest {
    @Test
    fun pointsAtTheGatewayOnTheHostMachine() {
        val environment = localBackendEnvironment()

        assertEquals("Local", environment.name)
        assertEquals("http://$localBackendHost:8080", environment.baseUrl)
    }
}
