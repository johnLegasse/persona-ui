package be.kichi.personaui.components

import be.kichi.personaui.components.list.PersonaSortDirection
import be.kichi.personaui.components.list.PersonaTableCell
import be.kichi.personaui.components.list.PersonaTableColumn
import be.kichi.personaui.components.list.PersonaTableRow
import be.kichi.personaui.components.list.PersonaTableSortState
import be.kichi.personaui.components.list.sortTableRows
import be.kichi.personaui.components.list.toggleTableSort
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

internal class PersonaDataTableMathTest {

    private val columns = persistentListOf(
        PersonaTableColumn(id = "name", title = "Group", sortable = true),
        PersonaTableColumn(id = "value", title = "Value", sortable = true, numeric = true),
        PersonaTableColumn(id = "notes", title = "Notes", sortable = false),
    )

    private val rows = persistentListOf(
        PersonaTableRow(
            id = "b",
            cells = persistentListOf(
                PersonaTableCell("Beta"),
                PersonaTableCell("€2,500", numericSortValue = 2500.0),
                PersonaTableCell("Second"),
            ),
        ),
        PersonaTableRow(
            id = "a",
            cells = persistentListOf(
                PersonaTableCell("alpha"),
                PersonaTableCell("€12,000", numericSortValue = 12000.0),
                PersonaTableCell("First"),
            ),
        ),
        PersonaTableRow(
            id = "c",
            cells = persistentListOf(
                PersonaTableCell("Gamma"),
                PersonaTableCell("€800", numericSortValue = 800.0),
                PersonaTableCell("Third"),
            ),
        ),
    )

    @Test
    fun toggleTableSortActivatesNewColumnAndFlipsActiveColumn() {
        val first = toggleTableSort(current = null, clickedColumnId = "value")
        assertEquals(PersonaTableSortState("value", PersonaSortDirection.Descending), first)

        val flipped = toggleTableSort(current = first, clickedColumnId = "value")
        assertEquals(PersonaTableSortState("value", PersonaSortDirection.Ascending), flipped)

        val switched = toggleTableSort(
            current = flipped,
            clickedColumnId = "name",
            defaultDirection = PersonaSortDirection.Ascending,
        )
        assertEquals(PersonaTableSortState("name", PersonaSortDirection.Ascending), switched)
    }

    @Test
    fun sortTableRowsSortsNumericallyAndCaseInsensitively() {
        val byValueDesc = sortTableRows(
            rows = rows,
            columns = columns,
            sortState = PersonaTableSortState("value", PersonaSortDirection.Descending),
        )
        assertEquals(listOf("a", "b", "c"), byValueDesc.map { it.id })

        val byValueAsc = sortTableRows(
            rows = rows,
            columns = columns,
            sortState = PersonaTableSortState("value", PersonaSortDirection.Ascending),
        )
        assertEquals(listOf("c", "b", "a"), byValueAsc.map { it.id })

        val byNameAsc = sortTableRows(
            rows = rows,
            columns = columns,
            sortState = PersonaTableSortState("name", PersonaSortDirection.Ascending),
        )
        assertEquals(listOf("a", "b", "c"), byNameAsc.map { it.id })
    }

    @Test
    fun sortTableRowsPreservesOrderForNullOrUnsortableOrUnknownColumns() {
        assertEquals(listOf("b", "a", "c"), sortTableRows(rows, columns, null).map { it.id })
        assertEquals(
            listOf("b", "a", "c"),
            sortTableRows(rows, columns, PersonaTableSortState("notes")).map { it.id },
        )
        assertEquals(
            listOf("b", "a", "c"),
            sortTableRows(rows, columns, PersonaTableSortState("missing")).map { it.id },
        )
    }
}
