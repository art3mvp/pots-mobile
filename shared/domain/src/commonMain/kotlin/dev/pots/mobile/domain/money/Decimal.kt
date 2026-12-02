package dev.pots.mobile.domain.money

/**
 * An exact, non-negative decimal number such as a unit quantity or a price. The backend sends
 * these as text; they are never converted to a floating point type.
 *
 * @property unscaled the digits of the number without the decimal point.
 * @property scale how many of those digits are after the decimal point.
 */
class Decimal private constructor(
    val unscaled: Long,
    val scale: Int,
) : Comparable<Decimal> {
    val isZero: Boolean get() = unscaled == 0L

    /** Multiplies two decimals exactly; the scale of the result is the sum of both scales. */
    operator fun times(other: Decimal): Decimal = Decimal(multiplyExact(unscaled, other.unscaled), scale + other.scale)

    /**
     * Returns the digits of this number at a smaller or equal [newScale], rounding half up.
     * For example 82.145 at scale 2 gives 8215.
     */
    fun unscaledAt(newScale: Int): Long {
        require(newScale >= 0) { "scale must not be negative" }
        if (newScale >= scale) return multiplyExact(unscaled, pow10(newScale - scale))
        val divisor = pow10(scale - newScale)
        val quotient = unscaled / divisor
        val remainder = unscaled % divisor
        return if (remainder * 2 >= divisor) quotient + 1 else quotient
    }

    override fun compareTo(other: Decimal): Int {
        val common = maxOf(scale, other.scale)
        return unscaledAt(common).compareTo(other.unscaledAt(common))
    }

    override fun equals(other: Any?): Boolean = other is Decimal && compareTo(other) == 0

    override fun hashCode(): Int = toString().hashCode()

    /** Plain notation without trailing zeros, for example `10.5`. */
    override fun toString(): String {
        if (scale == 0) return unscaled.toString()
        val digits = unscaled.toString().padStart(scale + 1, '0')
        val whole = digits.dropLast(scale)
        val fraction = digits.takeLast(scale).trimEnd('0')
        return if (fraction.isEmpty()) whole else "$whole.$fraction"
    }

    companion object {
        private const val MAX_DIGITS = 18
        private const val BASE = 10
        private val Pattern = Regex("""\d+(\.\d+)?""")

        val Zero: Decimal = Decimal(0, 0)

        /**
         * Parses plain decimal notation such as `"10"` or `"82.14"`.
         *
         * @throws IllegalArgumentException if [text] is not a non-negative decimal number.
         */
        fun parse(text: String): Decimal = parseOrNull(text) ?: throw IllegalArgumentException("Not a decimal: $text")

        /** Parses plain decimal notation, or returns null if [text] is not a valid number. */
        fun parseOrNull(text: String): Decimal? {
            val trimmed = text.trim()
            if (!Pattern.matches(trimmed)) return null
            val whole = trimmed.substringBefore('.')
            val fraction = trimmed.substringAfter('.', missingDelimiterValue = "")
            val digits = (whole + fraction).trimStart('0')
            return if (digits.length > MAX_DIGITS) {
                null
            } else {
                Decimal(unscaled = digits.ifEmpty { "0" }.toLong(), scale = fraction.length)
            }
        }

        internal fun pow10(exponent: Int): Long {
            require(exponent in 0..MAX_DIGITS) { "exponent out of range: $exponent" }
            var result = 1L
            repeat(exponent) { result *= BASE }
            return result
        }
    }
}

/** Multiplies two longs, failing instead of silently overflowing. */
internal fun multiplyExact(
    first: Long,
    second: Long,
): Long {
    if (first == 0L || second == 0L) return 0
    val result = first * second
    if (result / second != first) throw ArithmeticException("Overflow: $first * $second")
    return result
}
