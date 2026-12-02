package dev.pots.mobile.ui

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DatesTest {
    @Test
    fun writesADateTheBritishWay() {
        assertEquals("3 Dec 2026", LocalDate(2026, 12, 3).display())
        assertEquals("31 Jan 2027", LocalDate(2027, 1, 31).display())
    }
}
