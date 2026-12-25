package be.kichi.personaui.components.input

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PersonaSearchBarMathTest {

    @Test
    fun blankQueryAlwaysMatches() {
        assertTrue(matchesSearchQuery("", "October 2023", "NLBNPNL12345"))
        assertTrue(matchesSearchQuery("   ", "October 2023"))
        assertTrue(matchesSearchQuery(""))
    }

    @Test
    fun matchesSingleAndMultiTokenQueriesCaseInsensitively() {
        assertTrue(matchesSearchQuery("oct", "October 2023", "NLBNPNL12345"))
        assertTrue(matchesSearchQuery("2023 nlbn", "October 2023", "NLBNPNL12345"))
        assertTrue(matchesSearchQuery("  OCT   12345 ", "October 2023", "NLBNPNL12345"))
        assertFalse(matchesSearchQuery("2024 nlbn", "October 2023", "NLBNPNL12345"))
    }

    @Test
    fun ignoresNullFieldsSafely() {
        assertTrue(matchesSearchQuery("bnp", null, "BNP Warrant"))
        assertFalse(matchesSearchQuery("bnp", null, null))
    }
}
