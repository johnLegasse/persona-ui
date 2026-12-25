package be.kichi.personaui.components

import be.kichi.personaui.components.card.defaultSteppedFractions
import be.kichi.personaui.components.command.PersonaCommandLayout
import be.kichi.personaui.components.command.computeCommandFanGeometry
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class PersonaP5ComponentsTest {

    @Test
    fun `staggered fan geometry peaks indentation in the middle and fans rotation symmetrically`() {
        val items = computeCommandFanGeometry(
            count = 5,
            layout = PersonaCommandLayout.StaggeredFan,
            maxIndentDp = 30f,
            maxTiltDegrees = 8f,
        )

        items shouldHaveSize 5
        items[0].offsetXDp shouldBe 0f
        items[4].offsetXDp shouldBe 0f
        items[2].offsetXDp shouldBe 30f
        items[2].offsetXDp shouldBeGreaterThan items[1].offsetXDp
        items[0].rotationDegrees shouldBeLessThan 0f
        items[4].rotationDegrees shouldBeGreaterThan 0f
        items[2].rotationDegrees shouldBe 0f
    }

    @Test
    fun `vertical deck geometry alternates modest tilt and handles empty count`() {
        computeCommandFanGeometry(0, PersonaCommandLayout.VerticalDeck) shouldHaveSize 0
        val single = computeCommandFanGeometry(1, PersonaCommandLayout.StaggeredFan)
        single shouldHaveSize 1

        val deck = computeCommandFanGeometry(4, PersonaCommandLayout.VerticalDeck)
        deck shouldHaveSize 4
        deck[0].offsetXDp shouldBe 0f
        deck[1].offsetXDp shouldBe 8f
        deck[0].rotationDegrees shouldBeLessThan 0f
        deck[1].rotationDegrees shouldBeGreaterThan 0f
    }

    @Test
    fun `default stepped card fractions stay within valid stepped shape range`() {
        val single = defaultSteppedFractions(1)
        single shouldHaveSize 1

        val four = defaultSteppedFractions(4)
        four shouldHaveSize 4
        four.forEach { frac ->
            frac shouldBeGreaterThanOrEqual 0.4f
            frac shouldBeLessThanOrEqual 1.0f
        }
    }
}
