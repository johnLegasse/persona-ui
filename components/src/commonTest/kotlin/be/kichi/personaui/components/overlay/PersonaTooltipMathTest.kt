package be.kichi.personaui.components.overlay

import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PersonaTooltipMathTest {

    @Test
    fun placesAboveWhenSufficientTopSpaceExists() {
        val layout = computeTooltipPlacement(
            anchorBounds = IntRect(left = 150, top = 200, right = 210, bottom = 250),
            windowSize = IntSize(width = 400, height = 800),
            popupSize = IntSize(width = 120, height = 40),
            preferred = PersonaTooltipPlacement.Above,
            spacingPx = 8,
            edgeMarginPx = 10,
        )

        assertEquals(PersonaTooltipPlacement.Above, layout.resolvedPlacement)
        assertEquals(152, layout.offset.y)
        assertEquals(120, layout.offset.x)
        assertEquals(0.5f, layout.notchFraction)
    }

    @Test
    fun flipsBelowWhenAnchorIsNearTopEdge() {
        val layout = computeTooltipPlacement(
            anchorBounds = IntRect(left = 150, top = 20, right = 210, bottom = 68),
            windowSize = IntSize(width = 400, height = 800),
            popupSize = IntSize(width = 120, height = 48),
            preferred = PersonaTooltipPlacement.Above,
            spacingPx = 8,
            edgeMarginPx = 10,
        )

        assertEquals(PersonaTooltipPlacement.Below, layout.resolvedPlacement)
        assertEquals(76, layout.offset.y)
    }

    @Test
    fun clampsHorizontallyNearRightEdgeAndShiftsNotchTowardAnchor() {
        val layout = computeTooltipPlacement(
            anchorBounds = IntRect(left = 340, top = 300, right = 388, bottom = 348),
            windowSize = IntSize(width = 400, height = 800),
            popupSize = IntSize(width = 160, height = 44),
            preferred = PersonaTooltipPlacement.Below,
            spacingPx = 6,
            edgeMarginPx = 10,
        )

        assertEquals(PersonaTooltipPlacement.Below, layout.resolvedPlacement)
        // Clamped to windowWidth - popupWidth - edgeMargin = 400 - 160 - 10 = 230
        assertEquals(230, layout.offset.x)
        // Anchor center = 364 -> relative x = 134 -> 134 / 160 = 0.8375 (within [0.15, 0.85])
        assertTrue(layout.notchFraction > 0.8f)
        assertTrue(layout.notchFraction <= 0.85f)
    }
}
