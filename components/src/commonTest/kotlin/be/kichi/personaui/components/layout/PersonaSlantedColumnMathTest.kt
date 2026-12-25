package be.kichi.personaui.components.layout

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.PersonaCutouts
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class PersonaSlantedColumnMathTest {

    private val density = Density(density = 1f, fontScale = 1f)

    @Test
    fun `flat rectangles step by exact height plus gutter`() {
        val step = computeSlantedStackStep(
            prevHeightPx = 100,
            nextHeightPx = 100,
            prevSpec = PersonaCutouts.Rectangle,
            nextSpec = PersonaCutouts.Rectangle,
            gutterPx = 8f,
            density = density,
            layoutDirection = LayoutDirection.Ltr,
        )
        step shouldBe 108
    }

    @Test
    fun `parallel rising edges interlock cleanly to maintain exact uniform gutter`() {
        val rising = CutoutSpec(topStartOffsetY = 6.dp, bottomEndOffsetY = 6.dp)
        // Left clearance sum = 0 + 6 = 6; Right clearance sum = 6 + 0 = 6 -> safeInterlock = 6
        val step = computeSlantedStackStep(
            prevHeightPx = 80,
            nextHeightPx = 80,
            prevSpec = rising,
            nextSpec = rising,
            gutterPx = 6f,
            density = density,
            layoutDirection = LayoutDirection.Ltr,
        )
        step shouldBe 80
    }

    @Test
    fun `opposing alternating slopes never overlap at the narrow pinch point`() {
        val rising = CutoutSpec(topStartOffsetY = 8.dp, bottomEndOffsetY = 6.dp)
        val falling = CutoutSpec(topEndOffsetY = 8.dp, bottomStartOffsetY = 6.dp)
        // Left clearance sum = 0 + 0 = 0; Right clearance sum = 6 + 8 = 14 -> safeInterlock = 0
        val step = computeSlantedStackStep(
            prevHeightPx = 80,
            nextHeightPx = 80,
            prevSpec = rising,
            nextSpec = falling,
            gutterPx = 6f,
            density = density,
            layoutDirection = LayoutDirection.Ltr,
        )
        step shouldBe 86
    }

    @Test
    fun `RTL layout produces identical safe interlock for mirrored parallel edges`() {
        val rising = CutoutSpec(topStartOffsetY = 6.dp, bottomEndOffsetY = 6.dp)
        val ltr = computeSlantedStackStep(80, 80, rising, rising, 6f, density, LayoutDirection.Ltr)
        val rtl = computeSlantedStackStep(80, 80, rising, rising, 6f, density, LayoutDirection.Rtl)
        rtl shouldBe ltr
    }
}
