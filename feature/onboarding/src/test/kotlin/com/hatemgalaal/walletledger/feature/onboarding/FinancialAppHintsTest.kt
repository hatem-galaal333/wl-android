package com.hatemgalaal.walletledger.feature.onboarding

import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

class FinancialAppHintsTest {
    @Test
    fun banksAndWalletsAreSuggested() {
        assertTrue(FinancialAppHints.isLikelyFinancial("com.egyptianbanks.instapay", "InstaPay"))
        assertTrue(FinancialAppHints.isLikelyFinancial("com.example.x", "البنك الأهلي"))
        assertTrue(FinancialAppHints.isLikelyFinancial("com.emeint.android.myservices", "Vodafone Cash"))
        assertTrue(FinancialAppHints.isLikelyFinancial("com.fawry.myfawry", "myfawry"))
    }

    @Test
    fun ordinaryAppsAreNot() {
        assertFalse(FinancialAppHints.isLikelyFinancial("com.whatsapp", "WhatsApp"))
        assertFalse(FinancialAppHints.isLikelyFinancial("com.android.chrome", "Chrome"))
        assertFalse(FinancialAppHints.isLikelyFinancial("com.google.android.youtube", "YouTube"))
    }
}
