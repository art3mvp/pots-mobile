package dev.pots.mobile.domain.money

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DecimalTest {
    @Test
    fun parsesWholeAndFractionalNumbers() {
        assertEquals("10", Decimal.parse("10").toString())
        assertEquals("82.14", Decimal.parse("82.14").toString())
        assertEquals("0.5", Decimal.parse("0.50").toString())
    }

    @Test
    fun rejectsAnythingThatIsNotAPlainNonNegativeNumber() {
        listOf("", "abc", "-1", "1,5", "1.", ".5", "1e3", "1.2.3").forEach {
            assertNull(Decimal.parseOrNull(it), "expected '$it' to be rejected")
        }
        assertFailsWith<IllegalArgumentException> { Decimal.parse("abc") }
    }

    @Test
    fun rejectsNumbersTooLongToHoldExactly() {
        assertNull(Decimal.parseOrNull("1234567890123456789"))
    }

    @Test
    fun comparesByValueWhateverTheScale() {
        assertEquals(Decimal.parse("1.50"), Decimal.parse("1.5"))
        assertTrue(Decimal.parse("2") > Decimal.parse("1.99"))
        assertTrue(Decimal.parse("0.00").isZero)
    }

    @Test
    fun multipliesExactly() {
        assertEquals("246.42", (Decimal.parse("3") * Decimal.parse("82.14")).toString())
        assertEquals("0.125", (Decimal.parse("0.25") * Decimal.parse("0.5")).toString())
    }

    @Test
    fun roundsHalfUpWhenReducingTheScale() {
        assertEquals(8215, Decimal.parse("82.145").unscaledAt(2))
        assertEquals(8214, Decimal.parse("82.144").unscaledAt(2))
        assertEquals(82140, Decimal.parse("82.14").unscaledAt(3))
    }

    @Test
    fun failsInsteadOfOverflowing() {
        assertFailsWith<ArithmeticException> {
            Decimal.parse("999999999999") * Decimal.parse("999999999999")
        }
    }
}
