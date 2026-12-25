package be.kichi.personaui.components.input

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PersonaDropdownFieldMathTest {

    private val sampleOptions = listOf(
        PersonaDropdownOption(id = "all", label = "All-Time"),
        PersonaDropdownOption(id = "1y", label = "1 Year", enabled = false),
        PersonaDropdownOption(id = "ytd", label = "Year to Date"),
        PersonaDropdownOption(id = "1m", label = "30 Days"),
    )

    @Test
    fun resolvesMatchingOptionOrNull() {
        assertEquals("ytd", resolveSelectedDropdownOption(sampleOptions, "ytd")?.id)
        assertNull(resolveSelectedDropdownOption(sampleOptions, "missing"))
        assertNull(resolveSelectedDropdownOption(sampleOptions, null))
    }

    @Test
    fun cyclesForwardAndBackwardSkippingDisabledOptions() {
        // From "all" forward skips disabled "1y" -> lands on "ytd"
        assertEquals("ytd", nextEnabledDropdownOption(sampleOptions, "all", direction = 1)?.id)
        // From "1m" forward wraps around -> "all"
        assertEquals("all", nextEnabledDropdownOption(sampleOptions, "1m", direction = 1)?.id)
        // From "ytd" backward skips disabled "1y" -> lands on "all"
        assertEquals("all", nextEnabledDropdownOption(sampleOptions, "ytd", direction = -1)?.id)
        // From "all" backward wraps around -> "1m"
        assertEquals("1m", nextEnabledDropdownOption(sampleOptions, "all", direction = -1)?.id)
    }

    @Test
    fun handlesNoSelectionAndAllDisabledSafely() {
        assertEquals("all", nextEnabledDropdownOption(sampleOptions, currentId = null, direction = 1)?.id)
        assertEquals("1m", nextEnabledDropdownOption(sampleOptions, currentId = null, direction = -1)?.id)
        val allDisabled = listOf(PersonaDropdownOption(id = "a", label = "A", enabled = false))
        assertNull(nextEnabledDropdownOption(allDisabled, currentId = null, direction = 1))
        assertNull(nextEnabledDropdownOption(emptyList(), currentId = null, direction = 1))
    }
}
