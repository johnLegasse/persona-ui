package be.kichi.personaui.components.control

import be.kichi.personaui.components.callout.computeDialogueStemY
import be.kichi.personaui.components.input.computeSliderFraction
import be.kichi.personaui.components.input.pointerXToSliderValue
import be.kichi.personaui.components.input.snapSliderValue
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class PersonaControlsMathTest {

    @Test
    fun `slider fraction normalizes and clamps cleanly`() {
        computeSliderFraction(50f, 0f..100f) shouldBe (0.5f plusOrMinus 1e-4f)
        computeSliderFraction(-10f, 0f..100f) shouldBe 0f
        computeSliderFraction(140f, 0f..100f) shouldBe 1f
        computeSliderFraction(5f, 5f..5f) shouldBe 0f
    }

    @Test
    fun `slider snaps cleanly to discrete step intervals`() {
        // steps = 3 means 4 intervals: 0, 25, 50, 75, 100
        snapSliderValue(11f, 0f..100f, steps = 3) shouldBe (0f plusOrMinus 1e-3f)
        snapSliderValue(18f, 0f..100f, steps = 3) shouldBe (25f plusOrMinus 1e-3f)
        snapSliderValue(60f, 0f..100f, steps = 3) shouldBe (50f plusOrMinus 1e-3f)
        snapSliderValue(92f, 0f..100f, steps = 3) shouldBe (100f plusOrMinus 1e-3f)
    }

    @Test
    fun `pointerXToSliderValue maps pointer coordinates across bounds`() {
        pointerXToSliderValue(pointerX = 100f, widthPx = 200f, range = 0f..10f, steps = 0) shouldBe (5f plusOrMinus 1e-3f)
        pointerXToSliderValue(pointerX = -20f, widthPx = 200f, range = 0f..10f, steps = 0) shouldBe 0f
        pointerXToSliderValue(pointerX = 250f, widthPx = 200f, range = 0f..10f, steps = 0) shouldBe 10f
        pointerXToSliderValue(pointerX = 50f, widthPx = 0f, range = 2f..10f, steps = 0) shouldBe 2f
    }

    @Test
    fun `segmented control resolves selection index and bounds safely`() {
        val options = listOf(
            PersonaSegmentOption("1m", "1M"),
            PersonaSegmentOption("3m", "3M"),
            PersonaSegmentOption("6m", "6M"),
            PersonaSegmentOption("1y", "1Y"),
        )
        resolveSelectedSegmentIndex(options, "6m") shouldBe 2
        resolveSelectedSegmentIndex(options, "missing") shouldBe 0
        resolveSelectedSegmentIndex(emptyList(), "1m") shouldBe 0

        val (firstLeft, firstRight) = computeSegmentBounds(totalWidthPx = 408f, skewPx = 8f, count = 4, animatedIndex = 0f)
        firstLeft shouldBe (0f plusOrMinus 1e-3f)
        firstRight shouldBe (108f plusOrMinus 1e-3f)

        val (lastLeft, lastRight) = computeSegmentBounds(totalWidthPx = 408f, skewPx = 8f, count = 4, animatedIndex = 3f)
        lastLeft shouldBe (300f plusOrMinus 1e-3f)
        lastRight shouldBe (408f plusOrMinus 1e-3f)
    }

    @Test
    fun `dialogue stem Y anchors cleanly for short and tall bubbles`() {
        val shortStemY = computeDialogueStemY(bubbleHeightPx = 60f, mascotHeightPx = 90f)
        shortStemY shouldBe (46.8f plusOrMinus 0.1f)

        val tallStemY = computeDialogueStemY(bubbleHeightPx = 180f, mascotHeightPx = 90f)
        tallStemY shouldBeGreaterThanOrEqual (180f * 0.25f)
        tallStemY shouldBeLessThanOrEqual (180f * 0.85f)
    }
}
