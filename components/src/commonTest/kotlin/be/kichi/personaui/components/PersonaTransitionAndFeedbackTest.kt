package be.kichi.personaui.components

import be.kichi.personaui.components.motion.computeDiagonalSlashVertices
import be.kichi.personaui.components.motion.computeWipeCoverIntensity
import be.kichi.personaui.core.feedback.NoOpPersonaFeedbackController
import be.kichi.personaui.core.feedback.PersonaFeedbackController
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class PersonaTransitionAndFeedbackTest {

    @Test
    fun `wipe cover intensity peaks at midpoint and returns to zero at boundaries`() {
        computeWipeCoverIntensity(-0.2f) shouldBe 0f
        computeWipeCoverIntensity(0f) shouldBe 0f
        computeWipeCoverIntensity(0.25f) shouldBe 0.5f
        computeWipeCoverIntensity(0.5f) shouldBe 1f
        computeWipeCoverIntensity(0.75f) shouldBe 0.5f
        computeWipeCoverIntensity(1f) shouldBe 0f
        computeWipeCoverIntensity(1.4f) shouldBe 0f
    }

    @Test
    fun `diagonal slash quad covers full viewport at midpoint and collapses at endpoints`() {
        val width = 360f
        val height = 780f

        computeDiagonalSlashVertices(width, height, 0f) shouldHaveSize 0
        computeDiagonalSlashVertices(width, height, 1f) shouldHaveSize 0
        computeDiagonalSlashVertices(0f, height, 0.5f) shouldHaveSize 0

        val mid = computeDiagonalSlashVertices(width, height, 0.5f)
        mid shouldHaveSize 4
        // Trail edge at left (<= 0), lead edge past right (>= width) -> complete screen cover
        mid[0].x shouldBeLessThanOrEqual 0f
        mid[3].x shouldBeLessThanOrEqual 0f
        mid[1].x shouldBeGreaterThanOrEqual width
        mid[2].x shouldBeGreaterThanOrEqual width
    }

    @Test
    fun `feedback controller records all semantic persona events cleanly`() {
        val recorded = mutableListOf<PersonaFeedbackEvent>()
        val controller = PersonaFeedbackController { recorded += it }

        PersonaFeedbackEvent.entries.forEach { event ->
            controller.trigger(event)
            NoOpPersonaFeedbackController.trigger(event)
        }

        recorded shouldContainExactly PersonaFeedbackEvent.entries
    }
}
