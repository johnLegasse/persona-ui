package be.kichi.personaui.components.list

import kotlin.test.Test
import kotlin.test.assertEquals

class PersonaAccordionMathTest {

    @Test
    fun togglesIndependentlyInMultiExpandMode() {
        val step1 = toggleAccordionIds(emptySet(), "faq_1", exclusive = false)
        assertEquals(setOf("faq_1"), step1)

        val step2 = toggleAccordionIds(step1, "faq_2", exclusive = false)
        assertEquals(setOf("faq_1", "faq_2"), step2)

        val step3 = toggleAccordionIds(step2, "faq_1", exclusive = false)
        assertEquals(setOf("faq_2"), step3)
    }

    @Test
    fun enforcesSingleOpenInExclusiveMode() {
        val step1 = toggleAccordionIds(emptySet(), "a", exclusive = true)
        assertEquals(setOf("a"), step1)

        val step2 = toggleAccordionIds(step1, "b", exclusive = true)
        assertEquals(setOf("b"), step2)

        val step3 = toggleAccordionIds(step2, "b", exclusive = true)
        assertEquals(emptySet(), step3)
    }
}
