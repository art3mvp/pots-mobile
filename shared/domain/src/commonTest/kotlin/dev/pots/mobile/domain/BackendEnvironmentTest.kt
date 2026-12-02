package dev.pots.mobile.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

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
}
