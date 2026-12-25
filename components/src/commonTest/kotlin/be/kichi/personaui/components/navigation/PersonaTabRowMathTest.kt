package be.kichi.personaui.components.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class PersonaTabRowMathTest {

    private val sampleTabs = listOf(
        PersonaTabItem(id = "all", label = "All"),
        PersonaTabItem(id = "tracked", label = "Tracked", badgeText = "11"),
        PersonaTabItem(id = "archived", label = "Archived", enabled = false),
    )

    @Test
    fun resolvesMatchingTabIndexOrFallsBackSafely() {
        assertEquals(0, resolveSelectedTabIndex(sampleTabs, "all"))
        assertEquals(1, resolveSelectedTabIndex(sampleTabs, "tracked"))
        assertEquals(0, resolveSelectedTabIndex(sampleTabs, "unknown"))
        assertEquals(-1, resolveSelectedTabIndex(emptyList(), "all"))
    }

    @Test
    fun computesClampedIndicatorSegmentForWideAndNarrowTabs() {
        val (start, width) = computeTabIndicatorSegment(
            tabLeftPx = 100f,
            tabWidthPx = 120f,
            insetPx = 10f,
        )
        assertEquals(110f, start)
        assertEquals(100f, width)

        // Very narrow tab clamps inset to at most 35% of width so indicator stays positive
        val (narrowStart, narrowWidth) = computeTabIndicatorSegment(
            tabLeftPx = 20f,
            tabWidthPx = 20f,
            insetPx = 15f,
        )
        assertEquals(27f, narrowStart)
        assertEquals(6f, narrowWidth)

        // Zero width stays non-negative
        val (zeroStart, zeroWidth) = computeTabIndicatorSegment(
            tabLeftPx = 10f,
            tabWidthPx = 0f,
            insetPx = 8f,
        )
        assertEquals(10f, zeroStart)
        assertEquals(0f, zeroWidth)
    }
}
