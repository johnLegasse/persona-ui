package be.kichi.personaui.charts

import be.kichi.personaui.charts.bar.PersonaBarEntry
import be.kichi.personaui.charts.bar.computeBarMaxValue
import be.kichi.personaui.charts.bar.resolveBarGroupIndexForTouch
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PersonaBarChartMathTest {

    @Test
    fun computesCleanCeilingMaxValueWithHeadroom() {
        val entries = listOf(
            PersonaBarEntry("2024", "2024", persistentListOf(800f, 920f)),
            PersonaBarEntry("2025", "2025", persistentListOf(1_000f, 1_450f)),
        )
        val maxVal = computeBarMaxValue(entries)
        assertTrue(maxVal >= 1_450f, "Max value $maxVal must accommodate peak bar")
        assertEquals(1_700f, maxVal)

        // Override takes precedence
        assertEquals(2_500f, computeBarMaxValue(entries, maxValueOverride = 2_500f))
        // Empty / zero dataset returns safe default
        assertEquals(100f, computeBarMaxValue(emptyList()))
    }

    @Test
    fun mapsTouchCoordinateToBarGroupIndex() {
        assertEquals(0, resolveBarGroupIndexForTouch(touchCoordinate = 10f, plotStart = 0f, plotSpan = 400f, count = 4))
        assertEquals(1, resolveBarGroupIndexForTouch(touchCoordinate = 150f, plotStart = 0f, plotSpan = 400f, count = 4))
        assertEquals(3, resolveBarGroupIndexForTouch(touchCoordinate = 399f, plotStart = 0f, plotSpan = 400f, count = 4))
        // Out-of-bounds touches clamp safely to endpoints
        assertEquals(0, resolveBarGroupIndexForTouch(touchCoordinate = -20f, plotStart = 10f, plotSpan = 400f, count = 4))
        assertEquals(3, resolveBarGroupIndexForTouch(touchCoordinate = 900f, plotStart = 10f, plotSpan = 400f, count = 4))
        assertNull(resolveBarGroupIndexForTouch(touchCoordinate = 50f, plotStart = 0f, plotSpan = 400f, count = 0))
    }
}
