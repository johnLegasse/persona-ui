package be.kichi.personaui.components

import be.kichi.personaui.components.input.PersonaCalendarDate
import be.kichi.personaui.components.input.PersonaCalendarFirstDayOfWeek
import be.kichi.personaui.components.input.PersonaCalendarMonth
import be.kichi.personaui.components.input.buildCalendarMonthCells
import be.kichi.personaui.components.input.dayOfWeekIndex
import be.kichi.personaui.components.input.daysInMonth
import be.kichi.personaui.components.input.isDateEnabled
import be.kichi.personaui.components.input.isDateInRange
import be.kichi.personaui.components.input.isLeapYear
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class PersonaCalendarDatePickerMathTest {

    @Test
    fun leapYearAndDaysInMonthHandleCenturyRules() {
        assertTrue(isLeapYear(2024))
        assertTrue(isLeapYear(2000))
        assertFalse(isLeapYear(2025))
        assertFalse(isLeapYear(1900))
        assertEquals(29, daysInMonth(2024, 2))
        assertEquals(28, daysInMonth(2025, 2))
        assertEquals(30, daysInMonth(2026, 4))
        assertEquals(31, daysInMonth(2026, 12))
    }

    @Test
    fun invalidDatesThrowIllegalArgumentException() {
        assertFailsWith<IllegalArgumentException> { PersonaCalendarDate(2025, 2, 29) }
        assertFailsWith<IllegalArgumentException> { PersonaCalendarDate(2026, 13, 1) }
        assertFailsWith<IllegalArgumentException> { PersonaCalendarMonth(2026, 0) }
    }

    @Test
    fun monthRolloverWorksAcrossYearBoundaries() {
        val jan = PersonaCalendarMonth(2026, 1)
        assertEquals(PersonaCalendarMonth(2025, 12), jan.previousMonth())
        assertEquals(PersonaCalendarMonth(2026, 2), jan.nextMonth())

        val dec = PersonaCalendarMonth(2026, 12)
        assertEquals(PersonaCalendarMonth(2026, 11), dec.previousMonth())
        assertEquals(PersonaCalendarMonth(2027, 1), dec.nextMonth())
    }

    @Test
    fun dayOfWeekIndexMatchesKnownGregorianDates() {
        // 2026-12-24 is a Thursday (4); 2026-12-01 is a Tuesday (2); 2024-02-29 is a Thursday (4)
        assertEquals(4, dayOfWeekIndex(2026, 12, 24))
        assertEquals(2, dayOfWeekIndex(2026, 12, 1))
        assertEquals(4, dayOfWeekIndex(2024, 2, 29))
        // 2026-02-01 is a Sunday (0)
        assertEquals(0, dayOfWeekIndex(2026, 2, 1))
    }

    @Test
    fun buildCalendarMonthCellsAlignsMondayAndSundayFirstWeeks() {
        val dec2026 = PersonaCalendarMonth(2026, 12) // Dec 1 is Tuesday

        val mondayCells = buildCalendarMonthCells(dec2026, PersonaCalendarFirstDayOfWeek.Monday)
        assertEquals(35, mondayCells.size)
        assertNull(mondayCells[0]) // Monday blank
        assertEquals(PersonaCalendarDate(2026, 12, 1), mondayCells[1])
        assertEquals(PersonaCalendarDate(2026, 12, 31), mondayCells[31])
        assertNull(mondayCells[32])

        val sundayCells = buildCalendarMonthCells(dec2026, PersonaCalendarFirstDayOfWeek.Sunday)
        assertEquals(35, sundayCells.size)
        assertNull(sundayCells[0]) // Sunday blank
        assertNull(sundayCells[1]) // Monday blank
        assertEquals(PersonaCalendarDate(2026, 12, 1), sundayCells[2])

        // Feb 2026 starts on Sunday with 28 days -> exact 28 cells for Sunday-first!
        val feb2026Sunday = buildCalendarMonthCells(
            PersonaCalendarMonth(2026, 2),
            PersonaCalendarFirstDayOfWeek.Sunday,
        )
        assertEquals(28, feb2026Sunday.size)
        assertNotNull(feb2026Sunday.first())
        assertNotNull(feb2026Sunday.last())
    }

    @Test
    fun dateBoundsAndRangeChecksWorkInEitherOrder() {
        val min = PersonaCalendarDate(2026, 12, 5)
        val max = PersonaCalendarDate(2026, 12, 20)

        assertFalse(isDateEnabled(PersonaCalendarDate(2026, 12, 4), min, max))
        assertTrue(isDateEnabled(PersonaCalendarDate(2026, 12, 5), min, max))
        assertTrue(isDateEnabled(PersonaCalendarDate(2026, 12, 20), min, max))
        assertFalse(isDateEnabled(PersonaCalendarDate(2026, 12, 21), min, max))

        val d10 = PersonaCalendarDate(2026, 12, 10)
        val d15 = PersonaCalendarDate(2026, 12, 15)
        val d18 = PersonaCalendarDate(2026, 12, 18)

        assertTrue(isDateInRange(d15, d10, d18))
        assertTrue(isDateInRange(d15, d18, d10)) // reversed endpoints still work
        assertFalse(isDateInRange(PersonaCalendarDate(2026, 12, 9), d10, d18))
        assertFalse(isDateInRange(d15, d10, null))
    }
}
