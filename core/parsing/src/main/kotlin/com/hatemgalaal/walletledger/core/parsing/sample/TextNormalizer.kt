package com.hatemgalaal.walletledger.core.parsing.sample

/**
 * Normalises digits so every rule sees one form: Arabic-Indic (٠-٩) and Extended (۰-۹) digits become 0-9,
 * the Arabic decimal and thousands separators become '.' and ','. Invisible direction marks are removed.
 * Spec §8.2 and standards §8 (accept both digit types on input).
 */
object TextNormalizer {
    private const val ARABIC_INDIC_ZERO = '\u0660'
    private const val EXTENDED_ARABIC_INDIC_ZERO = '\u06F0'
    private const val DIGIT_COUNT = 10
    private val INVISIBLE = Regex("[\u200B-\u200F\u202A-\u202E\u2066-\u2069\uFEFF]")

    fun normalize(text: String): String {
        val out = StringBuilder(text.length)
        for (c in text) {
            out.append(
                when {
                    c in ARABIC_INDIC_ZERO until ARABIC_INDIC_ZERO + DIGIT_COUNT -> '0' + (c - ARABIC_INDIC_ZERO)
                    c in EXTENDED_ARABIC_INDIC_ZERO until EXTENDED_ARABIC_INDIC_ZERO + DIGIT_COUNT ->
                        '0' + (c - EXTENDED_ARABIC_INDIC_ZERO)
                    c == '\u066B' -> '.' // Arabic decimal separator
                    c == '\u066C' -> ',' // Arabic thousands separator
                    else -> c
                },
            )
        }
        return INVISIBLE.replace(out, "")
    }
}
