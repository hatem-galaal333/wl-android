package com.hatemgalaal.walletledger.core.domain.sample

/**
 * Export format (ADR-013): one JSON object per line (JSON Lines), UTF-8.
 * `{"source":"SMS","sender":"VF-Cash","receivedAt":"2026-12-24T10:00:00Z","text":"..."}`
 */
object SampleJson {
    fun line(sample: Sample): String = """{"source":"${sample.source}","sender":${quote(sample.sender)},""" +
        """"receivedAt":"${sample.receivedAt}","text":${quote(sample.maskedText)}}"""

    private const val CONTROL_LIMIT = 0x20

    /** RFC 8259 string escaping. */
    fun quote(value: String): String = buildString {
        append('"')
        for (c in value) {
            when {
                c == '"' -> append("\\\"")
                c == '\\' -> append("\\\\")
                c == '\n' -> append("\\n")
                c == '\r' -> append("\\r")
                c == '\t' -> append("\\t")
                c.code < CONTROL_LIMIT -> append("\\u%04x".format(c.code))
                else -> append(c)
            }
        }
        append('"')
    }
}
