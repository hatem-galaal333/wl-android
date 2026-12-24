package com.hatemgalaal.walletledger.core.domain.money

import kotlin.random.Random
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Hostile inputs and properties: money must never be silently wrong (standards §9, rule 11). */
class MoneyHarshTest {
    private val egp = CurrencyCode.EGP

    @Test
    fun `text round trip is exact for 100k random amounts`() {
        val random = Random(seed = 2026)
        repeat(100_000) {
            val amount = Money(random.nextLong(-999_999_999_999_99L, 999_999_999_999_99L), egp)
            assertEquals(amount, Money.parse(amount.toPlainString(), egp))
        }
    }

    @Test
    fun `adding and subtracting cents 10k times has no drift`() {
        var total = Money.zero(egp)
        repeat(10_000) { total += Money.parse("0.10", egp) }
        assertEquals(Money.parse("1000.00", egp), total)
        repeat(10_000) { total -= Money.parse("0.10", egp) }
        assertEquals(Money.zero(egp), total)
    }

    @Test
    fun `overflow throws instead of wrapping around`() {
        val huge = Money(Long.MAX_VALUE, egp)
        assertThrows<ArithmeticException> { huge + Money(1, egp) }
        assertThrows<ArithmeticException> { Money(-Long.MAX_VALUE, egp) - Money(2, egp) }
    }

    @Test
    fun `the one unrepresentable value is rejected`() {
        // abs(Long.MIN_VALUE) has no positive counterpart, so it would print garbage.
        assertThrows<IllegalArgumentException> { Money(Long.MIN_VALUE, egp) }
    }

    @Test
    fun `largest supported amount parses and prints exactly`() {
        val max = Money.parse("999999999999999.99", egp)
        assertEquals("999999999999999.99", max.toPlainString())
        assertEquals("-999999999999999.99", (-max).toPlainString())
    }

    @Test
    fun `edge spellings that are valid`() {
        assertEquals(10L, Money.parse("0.1", egp).minorUnits)
        assertEquals(500L, Money.parse("+5", egp).minorUnits)
        assertEquals(500L, Money.parse("  5.00 ", egp).minorUnits)
        assertEquals(500L, Money.parse("5\u00A0", egp).minorUnits) // no-break space is whitespace
        assertEquals(0L, Money.parse("-0", egp).minorUnits)
        assertEquals("0.00", Money.parse("-0.00", egp).toPlainString())
    }

    @Test
    fun `hostile text is rejected, never guessed`() {
        val bad = listOf(
            "", " ", ".5", "5.", "5..0", "--5", "+-5", "5-", "1e3", "0x10", "Infinity", "NaN",
            "1 000", "1,000", "1.000.00", "12.345", "١٢٣", "۱۲۳", "１２３", "5 EGP", "EGP 5",
            "9999999999999999", "\u200F5", "5\u200B",
        )
        bad.forEach { text ->
            assertThrows<IllegalArgumentException>("should reject '$text'") { Money.parse(text, egp) }
        }
    }

    @Test
    fun `ordering follows the amount`() {
        val list = listOf("-1", "0.01", "-0.01", "1000", "0").map { Money.parse(it, egp) }.sorted()
        assertEquals(listOf("-1.00", "-0.01", "0.00", "0.01", "1000.00"), list.map { it.toPlainString() })
    }
}
