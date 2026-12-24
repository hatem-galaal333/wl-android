package com.hatemgalaal.walletledger.core.domain.money

/**
 * An amount of money in **integer minor units** (piastres for EGP), never Double (ADR-003, standards §9).
 *
 * Example: 7,867.74 EGP is stored as `Money(786_774, EGP)`.
 * Arithmetic is only allowed between amounts of the same currency; totals are never converted (spec §1.4).
 */
data class Money(val minorUnits: Long, val currency: CurrencyCode) : Comparable<Money> {

    init {
        // Long.MIN_VALUE has no positive counterpart: negating or printing it would be wrong.
        require(minorUnits != Long.MIN_VALUE) { "Amount out of range" }
    }

    operator fun plus(other: Money): Money = Money(Math.addExact(minorUnits, sameCurrency(other)), currency)

    operator fun minus(other: Money): Money = Money(Math.subtractExact(minorUnits, sameCurrency(other)), currency)

    operator fun unaryMinus(): Money = Money(Math.negateExact(minorUnits), currency)

    val isZero: Boolean get() = minorUnits == 0L
    val isPositive: Boolean get() = minorUnits > 0L
    val isNegative: Boolean get() = minorUnits < 0L

    override fun compareTo(other: Money): Int = minorUnits.compareTo(sameCurrency(other))

    /** Plain decimal text with two decimals and no grouping, e.g. "-1234.50". Display formatting lives in the UI. */
    fun toPlainString(): String {
        val sign = if (minorUnits < 0) "-" else ""
        val abs = kotlin.math.abs(minorUnits)
        val major = abs / MINOR_PER_MAJOR
        val minor = (abs % MINOR_PER_MAJOR).toString().padStart(2, '0')
        return "$sign$major.$minor"
    }

    private fun sameCurrency(other: Money): Long {
        require(other.currency == currency) { "Currency mismatch: $currency vs ${other.currency}" }
        return other.minorUnits
    }

    companion object {
        /** Two decimal places for all supported currencies (EGP). */
        const val MINOR_PER_MAJOR = 100L

        fun zero(currency: CurrencyCode): Money = Money(0, currency)

        /**
         * Parses a plain decimal like "7867.74", "500" or "-0.5" (at most two decimals).
         * Grouping separators and Arabic digits are handled by the parsers (Phase 3), not here.
         */
        fun parse(text: String, currency: CurrencyCode): Money {
            val match = requireNotNull(PLAIN_DECIMAL.matchEntire(text.trim())) { "Not a plain decimal amount: '$text'" }
            val (sign, major, fraction) = match.destructured
            val minor = Math.addExact(
                Math.multiplyExact(major.toLong(), MINOR_PER_MAJOR),
                fraction.padEnd(2, '0').ifEmpty { "0" }.toLong(),
            )
            return Money(if (sign == "-") -minor else minor, currency)
        }

        private val PLAIN_DECIMAL = Regex("""([-+]?)(\d{1,15})(?:\.(\d{1,2}))?""")
    }
}

/** Sum of amounts in one currency; an empty list gives zero. */
fun Iterable<Money>.sum(currency: CurrencyCode): Money = fold(Money.zero(currency)) { acc, m -> acc + m }
