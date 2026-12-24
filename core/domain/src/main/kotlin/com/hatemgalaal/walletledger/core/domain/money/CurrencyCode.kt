package com.hatemgalaal.walletledger.core.domain.money

/**
 * ISO 4217 currency code, e.g. "EGP" (spec §10: each wallet has its own currency).
 * Validated: exactly three upper-case Latin letters.
 */
@JvmInline
value class CurrencyCode(val value: String) {
    init {
        require(value.length == CODE_LENGTH && value.all { it in 'A'..'Z' }) {
            "Invalid ISO 4217 currency code: '$value'"
        }
    }

    override fun toString(): String = value

    companion object {
        private const val CODE_LENGTH = 3
        val EGP = CurrencyCode("EGP")
    }
}
