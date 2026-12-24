package com.hatemgalaal.walletledger.core.parsing.sample

import com.hatemgalaal.walletledger.core.domain.sample.MessageSource

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

/**
 * Golden cases from `src/test/resources/golden/samples.txt` (spec §8.1 templates, FAKE data).
 * Adding a case = adding a block to that file; no code change.
 */
class SamplePolicyGoldenTest {
    data class Case(
        val name: String,
        val sender: String,
        val source: MessageSource,
        val text: String,
        val expected: SampleDecision,
    ) {
        override fun toString() = name
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    fun golden(case: Case) {
        assertEquals(case.expected, SamplePolicy.decide(case.source, case.sender, case.text))
    }

    companion object {
        @JvmStatic
        fun cases(): List<Case> {
            val text = requireNotNull(SamplePolicyGoldenTest::class.java.getResource("/golden/samples.txt")).readText()
            val cases = text.split("\n## ").drop(1).map(::parse)
            assertTrue(cases.size >= MIN_CASES, "golden file lost cases")
            return cases
        }

        private const val MIN_CASES = 14

        private fun parse(block: String): Case {
            val lines = block.lines()
            val fields = lines.drop(1).filter { ": " in it }.associate {
                it.substringBefore(": ") to
                    it.substringAfter(": ")
            }
            val expected = when (val out = fields.getValue("out")) {
                "SENSITIVE" -> SampleDecision.DropSensitive
                "DROP" -> SampleDecision.DropNotFinancial
                else -> SampleDecision.Keep(out)
            }
            return Case(
                name = lines.first().trim(),
                sender = fields.getValue("sender"),
                source = MessageSource.valueOf(fields["source"] ?: "SMS"),
                text = fields.getValue("in"),
                expected = expected,
            )
        }
    }
}
