package be.kichi.personaui.charts

import be.kichi.personaui.charts.gauge.splitLeadingZeroDigits
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class PersonaTelemetryGaugeTest {

    @Test
    fun `leading zero digit splitter pads short numbers and preserves full width numbers`() {
        splitLeadingZeroDigits(0, minDigits = 3) shouldBe ("00" to "0")
        splitLeadingZeroDigits(68, minDigits = 3) shouldBe ("0" to "68")
        splitLeadingZeroDigits(593, minDigits = 3) shouldBe ("" to "593")
        splitLeadingZeroDigits(1250, minDigits = 3) shouldBe ("" to "1250")
        splitLeadingZeroDigits(-12, minDigits = 3) shouldBe ("00" to "0")
    }
}
