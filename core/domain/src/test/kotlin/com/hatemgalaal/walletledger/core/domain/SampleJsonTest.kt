package com.hatemgalaal.walletledger.core.domain

import com.hatemgalaal.walletledger.core.domain.sample.MessageSource
import com.hatemgalaal.walletledger.core.domain.sample.Sample
import com.hatemgalaal.walletledger.core.domain.sample.SampleJson
import java.time.Instant
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class SampleJsonTest {
    @Test
    fun `one line per sample with Arabic kept and specials escaped`() {
        val sample = Sample(
            id = 1,
            source = MessageSource.SMS,
            sender = "VF-Cash",
            maskedText = "تم \"استلام\" 5 جنيه\nسطر\\ثاني\u0001",
            receivedAt = Instant.parse("2026-12-24T10:00:00Z"),
        )
        assertEquals(
            """{"source":"SMS","sender":"VF-Cash","receivedAt":"2026-12-24T10:00:00Z",""" +
                """"text":"تم \"استلام\" 5 جنيه\nسطر\\ثاني\u0001"}""",
            SampleJson.line(sample),
        )
    }
}
