package com.hatemgalaal.walletledger.core.parsing.sample

/**
 * Masks personal data in a financial text before it is stored as a sample (spec §12.5):
 * - phone numbers keep their last 3 digits: `010•••••234`;
 * - person names after "باسم / from / to / إلى" become first letter + `***`: `أ*** م***`;
 * - reference numbers (6+ digits, with or without letters) keep their shape, digits become `#`: `FT########AB`;
 * - amounts, dates, times, merchant names and card last-4 stay, because parsers need them.
 * Input must already be normalised by [TextNormalizer].
 */
object SampleMasker {
    private const val PHONE_VISIBLE_DIGITS = 3
    private const val MIN_REF_DIGITS = 6
    private const val MAX_NAME_WORDS = 4
    const val MAX_STORED_LENGTH = 2_000

    private const val PHONE_MASK = '•'
    private const val REF_MASK = '#'

    /** Egyptian mobiles with optional country code, and any international number written with '+'. */
    private val PHONE = Regex("""(?<![\dA-Za-z])(?:(?:\+|00)20\s?|0)?1[0125]\d{8}(?!\d)|\+\d{9,15}(?!\d)""")

    private val NAME_CUE = Regex("""(بإسم|باسم|بأسم|from|to|إلى|الى)\s+""", RegexOption.IGNORE_CASE)
    private val NAME_RUN = Regex("""[\p{L}*]+(?: [\p{L}*]+)*""")

    // "علي" is deliberately absent: it is a very common first name (and "على" is spelled with ى in samples).
    private val STOP_WORDS = setOf(
        "with", "on", "at", "via", "your", "you", "account", "acc", "card", "wallet", "number", "no", "ref", "the",
        "a", "mobile", "phone", "egp", "le",
        "رقم", "حساب", "حسابك", "بطاقة", "بطاقتكم", "بطاقتك", "محفظة", "محفظتك", "على", "يوم", "في", "فى",
        "الساعة", "بنجاح", "مرجعي", "عند", "و", "من", "بمبلغ", "مبلغ", "جنيه", "ج", "جم", "التاجر",
    )

    private val REF_TOKEN = Regex("""(?<![A-Za-z0-9.,])[A-Za-z0-9]*\d[A-Za-z0-9]*(?![A-Za-z0-9]|[.,]\d)""")

    // `\b` only knows ASCII letters in Java regex; Arabic word ends are written as "not followed by a letter".
    private val CURRENCY_AFTER = Regex("""^\s*(جنيه|ج\.?\s?م|جم|ج|EGP|LE)(?!\p{L})""", RegexOption.IGNORE_CASE)
    private val CURRENCY_BEFORE = Regex("""(EGP|LE|بمبلغ|مبلغ)\s*$""", RegexOption.IGNORE_CASE)

    fun mask(normalizedText: String): String {
        var text = normalizedText.take(MAX_STORED_LENGTH)
        text = PHONE.replace(text) { maskPhone(it.value) }
        text = maskNames(text)
        val unmaskedRefs = text
        text =
            REF_TOKEN.replace(unmaskedRefs) { m ->
                if (isReference(unmaskedRefs, m)) maskReference(m.value) else m.value
            }
        return text.take(MAX_STORED_LENGTH) // name masking can change the length slightly
    }

    private fun maskPhone(phone: String): String {
        val digitsSeen = phone.count(Char::isDigit)
        var index = 0
        return phone.map { c ->
            if (c.isDigit()) {
                index++
                if (index > digitsSeen - PHONE_VISIBLE_DIGITS) c else PHONE_MASK
            } else {
                c
            }
        }.joinToString("")
    }

    private fun maskNames(text: String): String {
        val out = StringBuilder()
        var cursor = 0
        for (cue in NAME_CUE.findAll(text)) {
            if (cue.range.first < cursor) continue
            val nameStart = cue.range.last + 1
            out.append(text, cursor, nameStart)
            val name = nameAt(text, nameStart)
            out.append(name.masked)
            cursor = nameStart + name.length
        }
        return out.append(text, cursor, text.length).toString()
    }

    private class Name(val length: Int, val masked: String)

    /** Up to [MAX_NAME_WORDS] words right after a cue, stopping at a stop word, a digit or punctuation. */
    private fun nameAt(text: String, start: Int): Name {
        val words = NAME_RUN.find(text, start)
            ?.takeIf { it.range.first == start }
            ?.value?.split(' ').orEmpty()
            .takeWhile { word -> word.lowercase() !in STOP_WORDS && !word.all { it == '*' } }
            .take(MAX_NAME_WORDS)
        val length = if (words.isEmpty()) 0 else words.sumOf { it.length } + words.size - 1
        return Name(length, words.joinToString(" ") { "${it.first()}***" })
    }

    private fun isReference(text: String, match: MatchResult): Boolean {
        if (match.value.count(Char::isDigit) < MIN_REF_DIGITS) return false
        val after = text.substring(match.range.last + 1)
        val before = text.substring(0, match.range.first)
        return !CURRENCY_AFTER.containsMatchIn(after) && !CURRENCY_BEFORE.containsMatchIn(before)
    }

    private fun maskReference(token: String): String = token.map { if (it.isDigit()) REF_MASK else it }.joinToString("")
}
