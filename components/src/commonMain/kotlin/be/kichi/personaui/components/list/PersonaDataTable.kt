package be.kichi.personaui.components.list

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList

/** Sort order applied to a column in [PersonaDataTable]. */
@Immutable
public enum class PersonaSortDirection {
    Ascending,
    Descending,
    ;

    /** Flips [Ascending] to [Descending] and vice versa. */
    public fun toggle(): PersonaSortDirection = when (this) {
        Ascending -> Descending
        Descending -> Ascending
    }
}

/** Active sort specification for [PersonaDataTable]. */
@Immutable
public data class PersonaTableSortState(
    public val columnId: String,
    public val direction: PersonaSortDirection = PersonaSortDirection.Descending,
)

/** Horizontal alignment of a column inside [PersonaDataTable]. */
@Immutable
public enum class PersonaTableAlignment {
    Start,
    Center,
    End,
}

/** Contrast polarity for [PersonaDataTable]. */
@Immutable
public enum class PersonaTableStyle {
    /** Stark paper body with pitch-ink header ribbon and crisp dark dividers. */
    PaperLedger,

    /** Obsidian dark body with crimson/accent header ribbon and crisp light figures. */
    DarkLedger,
}

/** Semantic color accent applied to an individual [PersonaTableCell]. */
@Immutable
public enum class PersonaTableCellTone {
    Default,
    Muted,
    Accent,
    Positive,
    Danger,
}

/** Column schema definition for [PersonaDataTable]. */
@Immutable
public data class PersonaTableColumn(
    public val id: String,
    public val title: String,
    public val weight: Float = 1f,
    public val alignment: PersonaTableAlignment = PersonaTableAlignment.Start,
    public val sortable: Boolean = true,
    public val numeric: Boolean = false,
) {
    init {
        require(weight > 0f) { "column weight must be > 0f, got $weight" }
    }
}

/** Single cell value inside a [PersonaTableRow]. */
@Immutable
public data class PersonaTableCell(
    public val text: String,
    public val sortKey: String = text,
    public val numericSortValue: Double? = null,
    public val tone: PersonaTableCellTone = PersonaTableCellTone.Default,
    public val bold: Boolean = false,
)

/** Single horizontal record rendered by [PersonaDataTable]. */
@Immutable
public data class PersonaTableRow(
    public val id: String,
    public val cells: ImmutableList<PersonaTableCell>,
)

/**
 * Advances [PersonaTableSortState] when a user taps [clickedColumnId]: selecting a new column
 * activates [defaultDirection], while tapping the already-active column flips its direction.
 */
public fun toggleTableSort(
    current: PersonaTableSortState?,
    clickedColumnId: String,
    defaultDirection: PersonaSortDirection = PersonaSortDirection.Descending,
): PersonaTableSortState = if (current?.columnId == clickedColumnId) {
    current.copy(direction = current.direction.toggle())
} else {
    PersonaTableSortState(columnId = clickedColumnId, direction = defaultDirection)
}

/**
 * Pure-Kotlin stable sort of [rows] according to [sortState] and [columns].
 *
 * When both compared cells provide [PersonaTableCell.numericSortValue], numeric comparison is used;
 * otherwise cells fall back to case-insensitive [PersonaTableCell.sortKey] ordering.
 */
public fun sortTableRows(
    rows: List<PersonaTableRow>,
    columns: List<PersonaTableColumn>,
    sortState: PersonaTableSortState?,
): ImmutableList<PersonaTableRow> {
    if (sortState == null || rows.size <= 1) return rows.toPersistentList()
    val columnIndex = columns.indexOfFirst { it.id == sortState.columnId }
    if (columnIndex < 0 || !columns[columnIndex].sortable) return rows.toPersistentList()

    val comparator = Comparator<PersonaTableRow> { left, right ->
        val leftCell = left.cells.getOrNull(columnIndex)
        val rightCell = right.cells.getOrNull(columnIndex)
        val raw = compareCells(leftCell, rightCell)
        if (sortState.direction == PersonaSortDirection.Descending) -raw else raw
    }
    return rows.sortedWith(comparator).toPersistentList()
}

private fun compareCells(left: PersonaTableCell?, right: PersonaTableCell?): Int {
    if (left == null && right == null) return 0
    if (left == null) return -1
    if (right == null) return 1

    val leftNum = left.numericSortValue
    val rightNum = right.numericSortValue
    if (leftNum != null && rightNum != null) {
        return leftNum.compareTo(rightNum)
    }
    return left.sortKey.compareTo(right.sortKey, ignoreCase = true)
}

/**
 * Persona-styled multi-column data table featuring a slanted header ribbon with directional sort
 * chevrons, alternating zebra striping, [PersonaSlantedDivider] row rules, tabular numeric
 * alignment, and optional row selection with a skewed accent cursor stripe.
 *
 * Pass [sortState] + [onSortColumn] to drive interactive column sorting (or pre-sort via
 * [sortTableRows] and set [autoSortRows] to `false`).
 */
@Composable
public fun PersonaDataTable(
    columns: ImmutableList<PersonaTableColumn>,
    rows: ImmutableList<PersonaTableRow>,
    modifier: Modifier = Modifier,
    sortState: PersonaTableSortState? = null,
    onSortColumn: ((PersonaTableColumn) -> Unit)? = null,
    selectedRowId: String? = null,
    onRowClick: ((PersonaTableRow) -> Unit)? = null,
    style: PersonaTableStyle = PersonaTableStyle.PaperLedger,
    autoSortRows: Boolean = true,
    emptyText: String? = null,
) {
    if (columns.isEmpty()) return

    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val isDark = style == PersonaTableStyle.DarkLedger

    val displayRows = remember(rows, columns, sortState, autoSortRows) {
        if (autoSortRows) sortTableRows(rows, columns, sortState) else rows
    }

    val surfaceBg = if (isDark) colors.surfaceDark else colors.surfacePaper
    val contentColor = if (isDark) colors.onDark else colors.ink
    val borderColor = if (isDark) colors.borderOnDark else colors.borderOnLight
    val headerBg = if (isDark) colors.accentPrimary else colors.ink
    val headerContent = if (isDark) colors.onAccentPrimary else colors.onDark
    val headerIndicatorColor = if (isDark) colors.onAccentPrimary else colors.accentSecondary
    val zebraTint = if (isDark) colors.onDark.copy(alpha = 0.055f) else colors.ink.copy(alpha = 0.045f)
    val selectedTint = colors.accentPrimary.copy(alpha = if (isDark) 0.22f else 0.12f)
    val dividerColor = if (isDark) colors.onDark.copy(alpha = 0.16f) else colors.ink.copy(alpha = 0.18f)

    PersonaSurface(
        modifier = modifier.fillMaxWidth(),
        shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
        backgroundColor = surfaceBg,
        contentColor = contentColor,
        borderStyle = PersonaBorderStyle.Uniform(PersonaTheme.borders.standard, borderColor),
        shadow = PersonaShadowSpec.Standard,
        contentPadding = PaddingValues(0.dp),
        applySafeInsets = false,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TableHeaderRow(
                columns = columns,
                sortState = sortState,
                onSortColumn = onSortColumn,
                backgroundColor = headerBg,
                contentColor = headerContent,
                indicatorColor = headerIndicatorColor,
            )

            if (displayRows.isEmpty()) {
                if (emptyText != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        PersonaText(
                            text = emptyText,
                            style = typography.caption,
                            color = if (isDark) colors.onDarkMuted else colors.onPaperMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                displayRows.forEachIndexed { rowIndex, row ->
                    val isSelected = row.id == selectedRowId
                    val rowBg = when {
                        isSelected -> selectedTint
                        rowIndex % 2 == 1 -> zebraTint
                        else -> Color.Transparent
                    }

                    TableDataRow(
                        row = row,
                        columns = columns,
                        isDark = isDark,
                        isSelected = isSelected,
                        backgroundColor = rowBg,
                        onClick = onRowClick?.let { callback -> { callback(row) } },
                    )

                    if (rowIndex < displayRows.lastIndex) {
                        PersonaSlantedDivider(
                            color = dividerColor,
                            slopeDrop = 2.dp,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        )
                    } else {
                        Spacer(modifier = Modifier.size(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TableHeaderRow(
    columns: ImmutableList<PersonaTableColumn>,
    sortState: PersonaTableSortState?,
    onSortColumn: ((PersonaTableColumn) -> Unit)?,
    backgroundColor: Color,
    contentColor: Color,
    indicatorColor: Color,
) {
    val typography = PersonaTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        columns.forEach { column ->
            val isSorted = sortState?.columnId == column.id
            val isClickable = column.sortable && onSortColumn != null
            val interactionSource = remember(column.id) { MutableInteractionSource() }

            val arrangement = when (column.alignment) {
                PersonaTableAlignment.Start -> Arrangement.Start
                PersonaTableAlignment.Center -> Arrangement.Center
                PersonaTableAlignment.End -> Arrangement.End
            }

            val cellModifier = Modifier
                .weight(column.weight)
                .defaultMinSize(minHeight = 38.dp)
                .then(
                    if (isClickable) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            role = Role.Button,
                            onClick = { onSortColumn(column) },
                        )
                    } else {
                        Modifier
                    },
                )

            Row(
                modifier = cellModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = arrangement,
            ) {
                PersonaText(
                    text = column.title.uppercase(),
                    style = typography.caption,
                    color = if (isSorted) indicatorColor else contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (isSorted) {
                    Spacer(modifier = Modifier.size(4.dp))
                    SortDirectionTriangle(
                        direction = sortState.direction,
                        color = indicatorColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun SortDirectionTriangle(
    direction: PersonaSortDirection,
    color: Color,
) {
    Spacer(
        modifier = Modifier
            .size(width = 8.dp, height = 7.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    when (direction) {
                        PersonaSortDirection.Ascending -> {
                            moveTo(w / 2f, 0f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }

                        PersonaSortDirection.Descending -> {
                            moveTo(0f, 0f)
                            lineTo(w, 0f)
                            lineTo(w / 2f, h)
                            close()
                        }
                    }
                }
                onDrawBehind {
                    drawPath(path = path, color = color)
                }
            },
    )
}

@Composable
private fun TableDataRow(
    row: PersonaTableRow,
    columns: ImmutableList<PersonaTableColumn>,
    isDark: Boolean,
    isSelected: Boolean,
    backgroundColor: Color,
    onClick: (() -> Unit)?,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val interactionSource = remember(row.id) { MutableInteractionSource() }
    val accentStripeColor = colors.accentPrimary

    val baseModifier = Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = 42.dp)
        .background(backgroundColor)
        .drawWithCache {
            val stripeW = 4.dp.toPx()
            val skew = 3.dp.toPx()
            val stripePath = Path().apply {
                moveTo(0f, 0f)
                lineTo(stripeW + skew, 0f)
                lineTo(stripeW, size.height)
                lineTo(0f, size.height)
                close()
            }
            onDrawBehind {
                if (isSelected) {
                    drawPath(path = stripePath, color = accentStripeColor)
                }
            }
        }
        .semantics(mergeDescendants = true) {
            selected = isSelected
        }
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClick = onClick,
                )
            } else {
                Modifier
            },
        )
        .padding(horizontal = 12.dp, vertical = 9.dp)

    Row(
        modifier = baseModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        columns.forEachIndexed { colIndex, column ->
            val cell = row.cells.getOrNull(colIndex)
            val text = cell?.text.orEmpty()
            val textColor = resolveCellColor(
                tone = cell?.tone ?: PersonaTableCellTone.Default,
                isDark = isDark,
            )
            val textAlign = when (column.alignment) {
                PersonaTableAlignment.Start -> TextAlign.Start
                PersonaTableAlignment.Center -> TextAlign.Center
                PersonaTableAlignment.End -> TextAlign.End
            }

            PersonaText(
                text = text,
                style = if (cell?.bold == true || isSelected) typography.label else typography.body,
                color = textColor,
                tabularNumbers = column.numeric,
                textAlign = textAlign,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(column.weight),
            )
        }
    }
}

@Composable
private fun resolveCellColor(
    tone: PersonaTableCellTone,
    isDark: Boolean,
): Color {
    val colors = PersonaTheme.colors
    return when (tone) {
        PersonaTableCellTone.Default -> if (isDark) colors.onDark else colors.ink

        PersonaTableCellTone.Muted -> if (isDark) colors.onDarkMuted else colors.onPaperMuted

        PersonaTableCellTone.Accent -> if (isDark) colors.accentSecondary else colors.accentPrimary

        PersonaTableCellTone.Positive -> if (isDark) {
            lerp(colors.positive, colors.onDark, 0.42f)
        } else {
            colors.positive
        }

        PersonaTableCellTone.Danger -> if (isDark) {
            lerp(colors.danger, colors.onDark, 0.25f)
        } else {
            colors.danger
        }
    }
}
