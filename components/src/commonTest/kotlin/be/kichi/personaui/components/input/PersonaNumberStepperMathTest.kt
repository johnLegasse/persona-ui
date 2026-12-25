package be.kichi.personaui.components.input

import kotlin.test.Test
import kotlin.test.assertEquals

class PersonaNumberStepperMathTest {

    @Test
    fun incrementsAndDecrementsByStepWithinBounds() {
        assertEquals(6, stepNumberValue(current = 5, deltaSteps = 1, minValue = 0, maxValue = 10, step = 1))
        assertEquals(4, stepNumberValue(current = 5, deltaSteps = -1, minValue = 0, maxValue = 10, step = 1))
        assertEquals(15, stepNumberValue(current = 10, deltaSteps = 1, minValue = 0, maxValue = 100, step = 5))
        assertEquals(5, stepNumberValue(current = 10, deltaSteps = -1, minValue = 0, maxValue = 100, step = 5))
    }

    @Test
    fun clampsAtMinAndMaxBounds() {
        assertEquals(0, stepNumberValue(current = 0, deltaSteps = -1, minValue = 0, maxValue = 10))
        assertEquals(10, stepNumberValue(current = 10, deltaSteps = 1, minValue = 0, maxValue = 10))
        assertEquals(0, stepNumberValue(current = 2, deltaSteps = -1, minValue = 0, maxValue = 10, step = 5))
        assertEquals(10, stepNumberValue(current = 8, deltaSteps = 1, minValue = 0, maxValue = 10, step = 5))
    }

    @Test
    fun preventsIntegerOverflowAtExtremes() {
        assertEquals(
            Int.MAX_VALUE,
            stepNumberValue(current = Int.MAX_VALUE - 1, deltaSteps = 1, minValue = 0, maxValue = Int.MAX_VALUE, step = 10),
        )
        assertEquals(
            Int.MIN_VALUE,
            stepNumberValue(current = Int.MIN_VALUE + 1, deltaSteps = -1, minValue = Int.MIN_VALUE, maxValue = 0, step = 10),
        )
    }

    @Test
    fun normalizesInvertedBoundsAndNonPositiveSteps() {
        assertEquals(6, stepNumberValue(current = 5, deltaSteps = 1, minValue = 10, maxValue = 0, step = 0))
        assertEquals(4, stepNumberValue(current = 5, deltaSteps = -1, minValue = 10, maxValue = 0, step = -3))
    }
}
