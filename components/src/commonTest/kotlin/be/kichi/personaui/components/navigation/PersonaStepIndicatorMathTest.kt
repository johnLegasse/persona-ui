package be.kichi.personaui.components.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class PersonaStepIndicatorMathTest {

    @Test
    fun resolvesCompletedActiveAndUpcomingStates() {
        assertEquals(PersonaStepState.Completed, resolveStepState(stepIndex = 0, currentStep = 1))
        assertEquals(PersonaStepState.Active, resolveStepState(stepIndex = 1, currentStep = 1))
        assertEquals(PersonaStepState.Upcoming, resolveStepState(stepIndex = 2, currentStep = 1))
    }

    @Test
    fun marksAllStepsCompletedWhenAllCompletedFlagIsSet() {
        assertEquals(PersonaStepState.Completed, resolveStepState(stepIndex = 0, currentStep = 0, allCompleted = true))
        assertEquals(PersonaStepState.Completed, resolveStepState(stepIndex = 2, currentStep = 0, allCompleted = true))
    }

    @Test
    fun computesClampedStepProgressFraction() {
        assertEquals(0f, computeStepProgressFraction(currentStep = 0, totalSteps = 4))
        assertEquals(0.5f, computeStepProgressFraction(currentStep = 1, totalSteps = 3))
        assertEquals(1f, computeStepProgressFraction(currentStep = 3, totalSteps = 4))
        assertEquals(1f, computeStepProgressFraction(currentStep = 99, totalSteps = 4))
        assertEquals(0f, computeStepProgressFraction(currentStep = -2, totalSteps = 4))
        assertEquals(1f, computeStepProgressFraction(currentStep = 0, totalSteps = 4, allCompleted = true))
        assertEquals(0f, computeStepProgressFraction(currentStep = 0, totalSteps = 1))
        assertEquals(1f, computeStepProgressFraction(currentStep = 0, totalSteps = 1, allCompleted = true))
    }
}
