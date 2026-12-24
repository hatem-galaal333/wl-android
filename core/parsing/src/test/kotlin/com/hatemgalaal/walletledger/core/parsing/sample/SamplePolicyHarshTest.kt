package com.hatemgalaal.walletledger.core.parsing.sample

import com.hatemgalaal.walletledger.core.domain.sample.MessageSource

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

/** Hostile inputs: privacy must hold for every one of them. */
class SamplePolicyHarshTest {
    private fun sms(sender: String, text: String) = SamplePolicy.decide(MessageSource.SMS, sender, text)

    @ParameterizedTest
    @ValueSource(
        strings = [
            "Your OTP is 482913. Do not share it with anyone.",
            "482913 is your one-time password for HDB online",
            "Your verification code: 112233",
            "رمز التحقق الخاص بك هو 5521",
            "كود التفعيل 9087 لا تشاركه مع أحد",
            "كلمة المرور لمرة واحدة: ٤٥٦٧٨٩",
            "لا تشارك هذا الرمز 7788 مع أي شخص",
            "Card 4111 1111 1111 1111 was charged EGP 50",
            "Card 4111-1111-1111-1111 exp 08/28",
            "بطاقتك ٤١١١١١١١١١١١١١١١ تم تفعيلها",
            "CVV2 for your virtual card: 321",
            "Valid thru 09/27 — virtual card ready",
            "تم خصم 100 جنيه، المرجع 1234567890123456",
        ],
    )
    fun `sensitive texts are never stored, even from known senders`(text: String) {
        assertEquals(SampleDecision.DropSensitive, sms("BanK-AlAhly", text))
        assertEquals(SampleDecision.DropSensitive, SamplePolicy.decide(MessageSource.NOTIFICATION, "com.bank", text))
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "هات 50 جنيه وانت جاي",
            "حولتلك 200 جنيه على فودافون كاش",
            "Meeting at 5 pm",
            "",
            "   ",
        ],
    )
    fun `personal messages from phone numbers are never stored`(text: String) {
        assertEquals(SampleDecision.DropNotFinancial, sms("+201012345678", text))
        assertEquals(SampleDecision.DropNotFinancial, sms("01012345678", text))
    }

    @Test
    fun `unknown alphanumeric sender without money words is dropped`() {
        assertEquals(SampleDecision.DropNotFinancial, sms("Talabat", "Your order is on the way!"))
        assertIs<SampleDecision.Keep>(sms("SomeShop", "Payment of EGP 120.00 received, thank you"))
    }

    @Test
    fun `arabic-indic digits are normalised and masked`() {
        val result = sms("VF-Cash", "تم استلام مبلغ ٥٠٠٫٥٠ جنيه من رقم ٠١٠١٢٣٤٥٦٧٨ رقم العملية ١٢٣٤٥٦٧٨٩٠١٢")
        assertEquals(
            SampleDecision.Keep("تم استلام مبلغ 500.50 جنيه من رقم ••••••••678 رقم العملية ############"),
            result,
        )
    }

    @Test
    fun `phone with country code keeps only the last three digits`() {
        val masked = (sms("VF-Cash", "تحويل 10 جنيه لرقم +201012345678") as SampleDecision.Keep).maskedText
        assertEquals("تحويل 10 جنيه لرقم +•••••••••678", masked) // 12 digits: 9 hidden, 3 shown
    }

    @Test
    fun `large integer amounts next to a currency are not mistaken for references`() {
        val masked = (sms("BanK-AlAhly", "تم إيداع 1500000 جنيه، رصيدك EGP 2500000") as SampleDecision.Keep).maskedText
        assertEquals("تم إيداع 1500000 جنيه، رصيدك EGP 2500000", masked)
    }

    @Test
    fun `invisible direction marks and emojis do not break masking`() {
        val masked = (
            sms(
                "VF-Cash",
                "\u200Fتم استلام 20 جنيه 🎉 من رقم \u200E01012345678",
            ) as SampleDecision.Keep
            ).maskedText
        assertEquals("تم استلام 20 جنيه 🎉 من رقم ••••••••678", masked)
    }

    @Test
    fun `very long texts are cut before storage`() {
        val masked = (sms("VF-Cash", "رصيد 10 جنيه " + "ا".repeat(10_000)) as SampleDecision.Keep).maskedText
        assertTrue(masked.length <= SampleMasker.MAX_STORED_LENGTH)
    }

    @Test
    fun `no digit of a masked phone or reference survives in clear`() {
        val masked = (sms("VF-Cash", "من رقم 01055566677 رقم العملية 444455556666") as SampleDecision.Keep).maskedText
        assertFalse("0105556" in masked)
        assertFalse("44445555" in masked)
    }

    @Test
    fun `known senders match regardless of spaces and case`() {
        assertTrue(FinancialFilter.isKnownSender("hdb T 19995"))
        assertTrue(FinancialFilter.isKnownSender("VF-CASH"))
        assertFalse(FinancialFilter.isKnownSender("VF-Cash-Promo"))
    }
}
