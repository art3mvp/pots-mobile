package dev.pots.mobile.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class BackendEnvironmentTest {
    @Test
    fun acceptsAnAbsoluteUrl() {
        val environment = BackendEnvironment(name = "Local", baseUrl = "http://localhost:8080")

        assertEquals("http://localhost:8080", environment.baseUrl)
    }

    @Test
    fun rejectsAUrlWithoutScheme() {
        assertFailsWith<IllegalArgumentException> {
            BackendEnvironment(name = "Local", baseUrl = "localhost:8080")
        }
    }

    @Test
    fun rejectsATrailingSlash() {
        assertFailsWith<IllegalArgumentException> {
            BackendEnvironment(name = "Local", baseUrl = "http://localhost:8080/")
        }
    }

    @Test
    fun rejectsABlankName() {
        assertFailsWith<IllegalArgumentException> {
            BackendEnvironment(name = " ", baseUrl = "http://localhost:8080")
        }
    }

    @Test
    fun readsAnAddressTheWayPeopleTypeIt() {
        assertEquals("http://192.168.1.20:8080", BackendEnvironment.baseUrlOrNull(" 192.168.1.20:8080/ "))
        assertEquals("https://pots.example.com", BackendEnvironment.baseUrlOrNull("https://pots.example.com"))
        assertEquals("http://my-mac.local:8080", BackendEnvironment.baseUrlOrNull("http://my-mac.local:8080"))
    }

    @Test
    fun refusesWhatIsNotTheAddressOfAGateway() {
        listOf("", "http://", "ftp://host", "http://host/path", "http://ho st", "host:port").forEach { typed ->
            assertNull(BackendEnvironment.baseUrlOrNull(typed), "for \"$typed\"")
        }
    }
}
