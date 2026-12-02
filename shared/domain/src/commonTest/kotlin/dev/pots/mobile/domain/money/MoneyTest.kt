package dev.pots.mobile.domain.money

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MoneyTest {
    @Test
    fun parsesTheWireFormatIntoMinorUnits() {
        assertEquals(Money(50000, "GBP"), Money.parse("500.00", "GBP"))
        assertEquals(Money(50000, "GBP"), Money.parse("500", "GBP"))
        assertEquals(Money(1, "GBP"), Money.parse("0.01", "GBP"))
        assertEquals(Money(500, "JPY"), Money.parse("500", "JPY"))
    }

    @Test
    fun rejectsMoreDecimalsThanTheCurrencyHas() {
        assertNull(Money.parseOrNull("1.005", "GBP"))
        assertNull(Money.parseOrNull("1.5", "JPY"))
        assertFailsWith<IllegalArgumentException> { Money.parse("ten", "GBP") }
    }

    @Test
    fun rejectsAnInvalidCurrencyCode() {
        assertFailsWith<IllegalArgumentException> { Money(1, "pounds") }
    }

    @Test
    fun writesTheWireFormat() {
        assertEquals("500.00", Money(50000, "GBP").toDecimalString())
        assertEquals("0.05", Money(5, "GBP").toDecimalString())
        assertEquals("-12.30", Money(-1230, "GBP").toDecimalString())
        assertEquals("500", Money(500, "JPY").toDecimalString())
    }

    @Test
    fun formatsForDisplayWithSymbolAndThousandsSeparators() {
        assertEquals("£12,480.00", Money(1248000, "GBP").format())
        assertEquals("£0.05", Money(5, "GBP").format())
        assertEquals("£1,000,000.00", Money(100000000, "GBP").format())
        assertEquals("-£999.99", Money(-99999, "GBP").format())
        assertEquals("€20.00", Money(2000, "EUR").format())
        assertEquals("CHF 20.00", Money(2000, "CHF").format())
    }

    @Test
    fun addsSubtractsAndCompares() {
        val ten = Money(1000, "GBP")
        val four = Money(400, "GBP")

        assertEquals(Money(1400, "GBP"), ten + four)
        assertEquals(Money(600, "GBP"), ten - four)
        assertTrue(ten > four)
        assertTrue(Money.zero("GBP").isZero)
    }

    @Test
    fun neverMixesCurrencies() {
        assertFailsWith<IllegalArgumentException> { Money(1, "GBP") + Money(1, "EUR") }
        assertFailsWith<IllegalArgumentException> { Money(1, "GBP") < Money(1, "EUR") }
    }

    @Test
    fun valuesAQuantityAtAPriceRoundingHalfUp() {
        assertEquals(Money(24642, "GBP"), Money.of(Decimal.parse("3"), Decimal.parse("82.14"), "GBP"))
        // 1.5 x 82.15 = 123.225, which rounds up to 123.23.
        assertEquals(Money(12323, "GBP"), Money.of(Decimal.parse("1.5"), Decimal.parse("82.15"), "GBP"))
    }

    @Test
    fun aPriceTimesUnitsIsWhatTheUnitsAreWorth() {
        assertEquals(Money.parse("821.40", "GBP"), Money.parse("82.14", "GBP") * Decimal.parse("10"))
        assertEquals(Money.parse("0.01", "GBP"), Money.parse("82.14", "GBP") * Decimal.parse("0.0001"))
    }
}
