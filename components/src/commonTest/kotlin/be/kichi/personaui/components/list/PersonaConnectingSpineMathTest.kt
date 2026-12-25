package be.kichi.personaui.components.list

import androidx.compose.ui.unit.Density
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class PersonaConnectingSpineMathTest {

    private val density = Density(density = 1f, fontScale = 1f)

    @Test
    fun `computeSpineQuad is deterministic per seedKey and stays inside horizontal bounds`() {
        val spec = PersonaSpineSpec()
        val quad1 = computeSpineQuad(
            widthPx = 360f,
            heightPx = 80f,
            gapPx = 12f,
            index = 1,
            seedKey = "entry-1",
            spec = spec,
            density = density,
        )
        val quad2 = computeSpineQuad(
            widthPx = 360f,
            heightPx = 80f,
            gapPx = 12f,
            index = 1,
            seedKey = "entry-1",
            spec = spec,
            density = density,
        )

        quad1 shouldBe quad2
        quad1.topLeft.x shouldBeGreaterThanOrEqual 0f
        quad1.topRight.x shouldBeLessThanOrEqual 360f
        quad1.bottomLeft.x shouldBeGreaterThanOrEqual 0f
        quad1.bottomRight.x shouldBeLessThanOrEqual 360f
        quad1.topLeft.y shouldBe 40f
        quad1.bottomLeft.y shouldBe 132f
    }
}
