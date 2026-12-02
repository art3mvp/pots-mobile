package dev.pots.mobile.domain.money

/**
 * An amount of money in one currency, held as a whole number of minor units (pence for pounds),
 * the same way the backend stores it. Arithmetic is exact and never mixes currencies.
 *
 * @property minorUnits the amount in the smallest unit of the currency; may be negative.
 * @property currency ISO 4217 code, for example `GBP`.
 */
data class Money(
    val minorUnits: Long,
    val currency: String,
) : Comparable<Money> {
    init {
        require(CurrencyCode.matches(currency)) { "Not an ISO 4217 currency code: $currency" }
    }

    val isZero: Boolean get() = minorUnits == 0L
    val isPositive: Boolean get() = minorUnits > 0L

    operator fun plus(other: Money): Money = copy(minorUnits = minorUnits + sameCurrency(other).minorUnits)

    operator fun minus(other: Money): Money = copy(minorUnits = minorUnits - sameCurrency(other).minorUnits)

    /**
     * The value of [units] at this price each, rounded half up to the minor unit.
     *
     * @throws IllegalArgumentException if this amount is negative: a price never is.
     */
    operator fun times(units: Decimal): Money {
        require(minorUnits >= 0) { "A price must not be negative" }
        return of(units, Decimal.parse(toDecimalString()), currency)
    }

    override fun compareTo(other: Money): Int = minorUnits.compareTo(sameCurrency(other).minorUnits)

    /** The amount as plain decimal text in major units, for example `500.00`: the backend's wire format. */
    fun toDecimalString(): String {
        val digits = fractionDigits(currency)
        val sign = if (minorUnits < 0) "-" else ""
        val absolute = if (minorUnits < 0) -minorUnits else minorUnits
        if (digits == 0) return "$sign$absolute"
        val text = absolute.toString().padStart(digits + 1, '0')
        return "$sign${text.dropLast(digits)}.${text.takeLast(digits)}"
    }

    /** The amount as shown to the user, for example `£12,480.00`. */
    fun format(): String {
        val plain = toDecimalString().removePrefix("-")
        val whole = plain.substringBefore('.')
        val grouped =
            whole
                .reversed()
                .chunked(GROUP_SIZE)
                .joinToString(",")
                .reversed()
        val fraction = if ('.' in plain) "." + plain.substringAfter('.') else ""
        val sign = if (minorUnits < 0) "-" else ""
        return "$sign${symbol(currency)}$grouped$fraction"
    }

    private fun sameCurrency(other: Money): Money {
        require(currency == other.currency) { "Cannot combine $currency with ${other.currency}" }
        return other
    }

    companion object {
        private const val GROUP_SIZE = 3
        private const val DEFAULT_FRACTION_DIGITS = 2
        private val CurrencyCode = Regex("[A-Z]{3}")
        private val ZeroDecimalCurrencies = setOf("JPY", "KRW")
        private val Symbols = mapOf("GBP" to "£", "EUR" to "€", "USD" to "$")

        fun zero(currency: String): Money = Money(0, currency)

        /**
         * Reads an amount in the backend's wire format: plain decimal text in major units.
         *
         * @throws IllegalArgumentException if [amount] is not a number or has more decimals than
         * the currency allows.
         */
        fun parse(
            amount: String,
            currency: String,
        ): Money = requireNotNull(parseOrNull(amount, currency)) { "Not an amount in $currency: $amount" }

        /** Reads an amount typed by the user, or returns null if it is not a valid amount. */
        fun parseOrNull(
            amount: String,
            currency: String,
        ): Money? {
            val decimal = Decimal.parseOrNull(amount) ?: return null
            val digits = fractionDigits(currency)
            if (decimal.scale > digits) return null
            return Money(decimal.unscaledAt(digits), currency)
        }

        /** The value of [quantity] units at [price] each, rounded half up to the minor unit. */
        fun of(
            quantity: Decimal,
            price: Decimal,
            currency: String,
        ): Money = Money((quantity * price).unscaledAt(fractionDigits(currency)), currency)

        private fun fractionDigits(currency: String): Int =
            if (currency in ZeroDecimalCurrencies) 0 else DEFAULT_FRACTION_DIGITS

        private fun symbol(currency: String): String = Symbols[currency] ?: "$currency "
    }
}
