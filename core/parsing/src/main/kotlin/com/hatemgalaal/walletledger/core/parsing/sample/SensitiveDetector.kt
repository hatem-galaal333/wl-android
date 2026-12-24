package com.hatemgalaal.walletledger.core.parsing.sample

/**
 * Finds texts that must never be stored, not even masked (spec FR-CAP-4, §8.4):
 * one-time codes, card data (full card numbers, CVV, expiry) and the wallet's "online card data" message.
 * When in doubt the text is treated as sensitive: losing a sample is cheap, leaking a card number is not.
 */
object SensitiveDetector {
    private val OTP_WORDS = Regex(
        listOf(
            """\bOTP\b""",
            """one[\s-]?time\s+(pass(word|code)?|code|pin)""",
            """verification\s+code""",
            """security\s+code""",
            """auth(entication|orization)?\s+code""",
            """\bpasscode\b""",
            """(رمز|كود|كلمة\s+(ال)?مرور)\s*(ال)?(تحقق|تفعيل|دخول|سري|تأكيد|مرور|لمرة\s+واحدة)""",
            """لمرة\s+واحدة""",
            """كلمة\s+(ال)?سر""",
            """الرقم\s+السري""",
            """لا\s+تشارك""",
            """do\s+not\s+share""",
        ).joinToString("|"),
        RegexOption.IGNORE_CASE,
    )

    private val CARD_DATA_WORDS = Regex(
        listOf(
            """\bCVV2?\b""",
            """\bCVC2?\b""",
            """\bexp(iry|iration)?\s*(date)?\s*[:：]?\s*\d{1,2}\s*/\s*\d{2,4}""",
            """valid\s+(thru|through|until)""",
            """تاريخ\s+(ال)?انتهاء""",
            """بيانات\s+(ال)?كارت""",
            """بيانات\s+(ال)?بطاقة""",
            """رقم\s+(ال)?كارت\s*[:：]""",
        ).joinToString("|"),
        RegexOption.IGNORE_CASE,
    )

    /** 13–19 digits, optionally grouped by spaces or dashes (a full card number, PAN). */
    private val CARD_NUMBER = Regex("""(?<![\d.,])(?:\d[ -]?){12,18}\d(?![\d.,])""")

    fun isSensitive(normalizedText: String): Boolean = OTP_WORDS.containsMatchIn(normalizedText) ||
        CARD_DATA_WORDS.containsMatchIn(normalizedText) ||
        CARD_NUMBER.containsMatchIn(normalizedText)
}
