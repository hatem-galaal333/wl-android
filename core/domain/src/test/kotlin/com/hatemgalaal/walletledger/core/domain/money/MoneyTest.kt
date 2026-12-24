package com.hatemgalaal.walletledger.core.domain.money

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class MoneyTest {
    private val egp = CurrencyCode.EGP
    private fun egp(text: String) = Money.parse(text, egp)

    @Test
    fun `parses plain decimals into minor units`() {
        assertEquals(786_774L, egp("7867.74").minorUnits)
        assertEquals(50_000L, egp("500").minorUnits)
        assertEquals(50L, egp("0.5").minorUnits)
        assertEquals(-150_000L, egp("-1500.00").minorUnits)
    }

    @Test
    fun `rejects invalid text`() {
        assertThrows<IllegalArgumentException> { egp("1,099.99") }
        assertThrows<IllegalArgumentException> { egp("12.345") }
        assertThrows<IllegalArgumentException> { egp("abc") }
    }

    /** Golden case from spec §9.1: opening 1,000.00 + 500.00 − 200.00 − 1.00 − 65.71 = 1,233.29 */
    @Test
    fun `book balance worked example from the spec`() {
        val balance = egp("1000.00") + egp("500.00") - egp("200.00") - egp("1.00") - egp("65.71")
        assertEquals(egp("1233.29"), balance)
        assertEquals("1233.29", balance.toPlainString())
    }

    /** Golden case from spec §9.6 (task): 500 + 700 − 900 − 5 = 295; free = 3000 − 295 = 2705 */
    @Test
    fun `task remaining worked example from the spec`() {
        val remaining = listOf(egp("500"), egp("700"), -egp("900"), -egp("5")).sum(egp)
        assertEquals(egp("295.00"), remaining)
        assertEquals(egp("2705.00"), egp("3000") - remaining)
    }

    @Test
    fun `different currencies cannot be mixed`() {
        assertThrows<IllegalArgumentException> { egp("1") + Money.parse("1", CurrencyCode("USD")) }
    }

    @Test
    fun `formats negative and small amounts`() {
        assertEquals("-0.05", Money(-5, egp).toPlainString())
        assertEquals("0.00", Money.zero(egp).toPlainString())
        assertTrue(egp("0.01").isPositive)
    }

    @Test
    fun `currency code is validated`() {
        assertThrows<IllegalArgumentException> { CurrencyCode("egp") }
        assertThrows<IllegalArgumentException> { CurrencyCode("EG") }
    }
}
