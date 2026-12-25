package be.kichi.personaui.components.control

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PersonaFabSpecTest {

    @Test
    fun fabSizesMeetMinimumTouchTargetAndScaleMonotonically() {
        val sizes = PersonaFabSize.entries
        assertEquals(3, sizes.size)
        sizes.forEach { size ->
            assertTrue(size.containerSize >= 48.dp, "FAB ${size.name} must meet 48dp min touch target")
            assertTrue(size.iconSize < size.containerSize, "Icon size must fit inside FAB container")
        }
        assertTrue(PersonaFabSize.Small.containerSize < PersonaFabSize.Standard.containerSize)
        assertTrue(PersonaFabSize.Standard.containerSize < PersonaFabSize.Large.containerSize)
    }

    @Test
    fun fabStylesAndShapesExposeExpectedPresets() {
        assertEquals(
            setOf(PersonaFabStyle.Primary, PersonaFabStyle.Secondary, PersonaFabStyle.Paper, PersonaFabStyle.Dark),
            PersonaFabStyle.entries.toSet(),
        )
        assertEquals(
            setOf(PersonaFabShape.Cutout, PersonaFabShape.Starburst),
            PersonaFabShape.entries.toSet(),
        )
    }
}
