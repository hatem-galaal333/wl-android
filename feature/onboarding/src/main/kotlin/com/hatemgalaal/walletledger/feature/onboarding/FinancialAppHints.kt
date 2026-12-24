package com.hatemgalaal.walletledger.feature.onboarding

/**
 * Guesses which installed apps are banks or wallets so they can be pre-ticked (plan §3). It is only a
 * suggestion: the user confirms the list, and nothing is read before that.
 */
internal object FinancialAppHints {
    private val PACKAGE_WORDS = listOf(
        "bank", "banque", "wallet", "pay", "cash", "instapay", "vodafone", "fawry", "nbe", "ahly", "alahly",
        "cib", "hdb", "qnb", "banquemisr", "bm.", "telda", "valu", "meeza", "etisalat", "orange", "khazna",
    )
    private val LABEL_WORDS = listOf(
        "bank", "wallet", "pay", "cash", "بنك", "البنك", "محفظة", "الأهلي", "فوري", "انستاباي", "إنستاباي", "كاش",
    )

    fun isLikelyFinancial(packageName: String, label: String): Boolean {
        val pkg = packageName.lowercase()
        val name = label.lowercase()
        return PACKAGE_WORDS.any { it in pkg } || LABEL_WORDS.any { it in name }
    }
}
