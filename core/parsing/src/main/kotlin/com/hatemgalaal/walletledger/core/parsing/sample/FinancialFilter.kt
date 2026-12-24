package com.hatemgalaal.walletledger.core.parsing.sample

import com.hatemgalaal.walletledger.core.domain.sample.MessageSource

/**
 * Decides whether a text is financial (spec FR-CAP-3). Everything else is dropped and never stored.
 * - SMS from a known financial sender: kept (even promos, so later ignore rules can be learnt).
 * - SMS from a personal phone number: dropped, even if it mentions money ("هات 50 جنيه").
 * - Anything else (other alphanumeric senders, notifications from apps the user picked): kept only if it has
 *   a number and a money word.
 */
object FinancialFilter {
    /** Senders seen in samples, or common Egyptian banks and wallets. Compared ignoring case and spaces. */
    val KNOWN_SENDERS: Set<String> = setOf(
        "VF-Cash", "VFCash", "Vodafone", "HDB", "HDBt19995", "BanK-AlAhly", "NBE", "AlAhly", "InstaPay",
        "CIB", "QNB", "BanqueMisr", "BM", "Banque-Misr", "AAIB", "ADIB", "FABMISR", "Fawry", "Etisalat-Cash",
        "eCash", "OrangeCash", "Orange-Cash", "WE-Pay", "WEpay", "Meeza", "ValU", "Aman", "MIDBANK", "SAIB",
        "AlexBank", "EGBANK", "BankAlex", "Faisal", "ABK", "Emirates-NBD", "HSBC", "CAE", "Banque-du-Caire",
    ).map(::key).toSet()

    // `\b` only knows ASCII letters in Java regex, so Arabic word edges are written out explicitly.
    private const val A = "(?<!\\p{L})"
    private const val Z = "(?!\\p{L})"

    private val PHONE_SENDER = Regex("""^\+?\d[\d\s-]{5,}$""")
    private val HAS_DIGIT = Regex("""\d""")
    private val MONEY_WORDS = Regex(
        listOf(
            "جنيه", """$A(ج\.?\s?م|جم|ج)$Z""", "EGP", """\bLE\b""", "مبلغ", "رصيد", "تحويل", "حوالة",
            "خصم", "إيداع", "ايداع", "سحب", "استلام", "دفع", "شحن", "فاتورة", "مصاريف", "رسوم", "balance", "amount",
            "transfer", "received", "debited", "credited", "payment", "paid", "withdraw", "deposit", "purchase",
            "charged", "IPN", "InstaPay",
        ).joinToString("|"),
        RegexOption.IGNORE_CASE,
    )

    fun isKnownSender(sender: String): Boolean = key(sender) in KNOWN_SENDERS

    fun isFinancial(source: MessageSource, sender: String, normalizedText: String): Boolean = when {
        source == MessageSource.SMS && isKnownSender(sender) -> true
        source == MessageSource.SMS && PHONE_SENDER.matches(sender.trim()) -> false
        else -> HAS_DIGIT.containsMatchIn(normalizedText) && MONEY_WORDS.containsMatchIn(normalizedText)
    }

    private fun key(sender: String) = sender.filterNot { it.isWhitespace() }.lowercase()
}
