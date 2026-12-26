package be.kichi.personaui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import be.kichi.personaui.charts.bar.PersonaBarChart
import be.kichi.personaui.charts.bar.PersonaBarEntry
import be.kichi.personaui.charts.bar.PersonaBarOrientation
import be.kichi.personaui.charts.bar.PersonaBarSeries
import be.kichi.personaui.components.card.PersonaCard
import be.kichi.personaui.components.card.PersonaCardTone
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.control.PersonaChip
import be.kichi.personaui.components.control.PersonaIconButton
import be.kichi.personaui.components.control.PersonaIconButtonStyle
import be.kichi.personaui.components.input.PersonaCalendarDate
import be.kichi.personaui.components.input.PersonaCalendarDatePicker
import be.kichi.personaui.components.input.PersonaCalendarMonth
import be.kichi.personaui.components.input.PersonaCalendarStyle
import be.kichi.personaui.components.list.PersonaDataTable
import be.kichi.personaui.components.list.PersonaSortDirection
import be.kichi.personaui.components.list.PersonaTableAlignment
import be.kichi.personaui.components.list.PersonaTableCell
import be.kichi.personaui.components.list.PersonaTableCellTone
import be.kichi.personaui.components.list.PersonaTableColumn
import be.kichi.personaui.components.list.PersonaTableRow
import be.kichi.personaui.components.list.PersonaTableSortState
import be.kichi.personaui.components.list.PersonaTableStyle
import be.kichi.personaui.components.list.toggleTableSort
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.gallery.icons.GalleryIcons
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlin.math.roundToInt

private val YearlyComparisonEntries = persistentListOf(
    PersonaBarEntry(
        id = "2023",
        label = "2023",
        values = persistentListOf(10_000f, 18_500f),
        tooltipLabel = "$10.0k -> $18.5k",
    ),
    PersonaBarEntry(
        id = "2024",
        label = "2024",
        values = persistentListOf(11_000f, 14_200f),
        tooltipLabel = "$11.0k -> $14.2k",
    ),
    PersonaBarEntry(
        id = "2025",
        label = "2025",
        values = persistentListOf(10_200f, 9_650f),
        tooltipLabel = "$10.2k -> $9.7k",
    ),
    PersonaBarEntry(
        id = "2026",
        label = "2026",
        values = persistentListOf(6_500f, 8_400f),
        tooltipLabel = "$6.5k -> $8.4k",
    ),
)

private val RankedCategoryEntries = persistentListOf(
    PersonaBarEntry.single("food", "Food & Dining", 1_050f, "$1,050"),
    PersonaBarEntry.single("transit", "Transport", 680f, "$680"),
    PersonaBarEntry.single("shop", "Shopping", 520f, "$520"),
    PersonaBarEntry.single("fun", "Leisure", 340f, "$340"),
)

private val CalendarDeadlineDates = persistentSetOf(
    PersonaCalendarDate(2026, 12, 5),
    PersonaCalendarDate(2026, 12, 18),
    PersonaCalendarDate(2026, 12, 24),
)

private val CalendarTodayDate = PersonaCalendarDate(2026, 12, 24)

private val LedgerColumns = persistentListOf(
    PersonaTableColumn(
        id = "asset",
        title = "Asset",
        weight = 1.25f,
        alignment = PersonaTableAlignment.Start,
    ),
    PersonaTableColumn(
        id = "qty",
        title = "Qty",
        weight = 0.65f,
        alignment = PersonaTableAlignment.End,
        numeric = true,
    ),
    PersonaTableColumn(
        id = "value",
        title = "Value",
        weight = 0.95f,
        alignment = PersonaTableAlignment.End,
        numeric = true,
    ),
    PersonaTableColumn(
        id = "delta",
        title = "P&L",
        weight = 0.85f,
        alignment = PersonaTableAlignment.End,
        numeric = true,
    ),
)

private val LedgerRows = persistentListOf(
    PersonaTableRow(
        id = "2023",
        cells = persistentListOf(
            PersonaTableCell("Batch 2023", bold = true),
            PersonaTableCell("320", numericSortValue = 320.0, tone = PersonaTableCellTone.Muted),
            PersonaTableCell("$18.5k", numericSortValue = 18_500.0, bold = true),
            PersonaTableCell("+85.0%", numericSortValue = 85.0, tone = PersonaTableCellTone.Positive, bold = true),
        ),
    ),
    PersonaTableRow(
        id = "2024",
        cells = persistentListOf(
            PersonaTableCell("Batch 2024", bold = true),
            PersonaTableCell("240", numericSortValue = 240.0, tone = PersonaTableCellTone.Muted),
            PersonaTableCell("$14.2k", numericSortValue = 14_200.0, bold = true),
            PersonaTableCell("+29.1%", numericSortValue = 29.1, tone = PersonaTableCellTone.Positive, bold = true),
        ),
    ),
    PersonaTableRow(
        id = "2025",
        cells = persistentListOf(
            PersonaTableCell("Batch 2025", bold = true),
            PersonaTableCell("190", numericSortValue = 190.0, tone = PersonaTableCellTone.Muted),
            PersonaTableCell("$9.7k", numericSortValue = 9_650.0, bold = true),
            PersonaTableCell("-5.4%", numericSortValue = -5.4, tone = PersonaTableCellTone.Danger, bold = true),
        ),
    ),
    PersonaTableRow(
        id = "2026",
        cells = persistentListOf(
            PersonaTableCell("Batch 2026", bold = true),
            PersonaTableCell("150", numericSortValue = 150.0, tone = PersonaTableCellTone.Muted),
            PersonaTableCell("$8.4k", numericSortValue = 8_400.0, bold = true),
            PersonaTableCell("+29.2%", numericSortValue = 29.2, tone = PersonaTableCellTone.Positive, bold = true),
        ),
    ),
)

private fun formatCompactDollar(value: Float): String = when {
    value >= 1_000f -> {
        val k = value / 1_000f
        val tenths = (k * 10f).roundToInt()
        if (tenths % 10 == 0) "$${tenths / 10}k" else "$${tenths / 10}.${tenths % 10}k"
    }

    else -> "$${value.roundToInt()}"
}

/**
 * Gallery showcase for Persona data-display components: grouped vertical & ranked horizontal
 * [PersonaBarChart]s, P5-inspired [PersonaCalendarDatePicker], and sortable [PersonaDataTable].
 */
@Composable
public fun PersonaDataDisplayShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
    reducedMotion: Boolean = false,
    onBackClick: (() -> Unit)? = null,
) {
    PersonaTheme(
        colors = palette.toColors(),
        reducedMotion = reducedMotion,
    ) {
        val colors = PersonaTheme.colors
        val spacing = PersonaTheme.spacing
        val feedback = PersonaTheme.feedback

        var selectedYearIndex by remember { mutableIntStateOf(0) }
        var selectedCategoryIndex by remember { mutableIntStateOf(1) }
        var displayedMonth by remember { mutableStateOf(PersonaCalendarMonth(2026, 12)) }
        var selectedDate by remember { mutableStateOf(PersonaCalendarDate(2026, 12, 10)) }
        var rangeEndDate by remember { mutableStateOf<PersonaCalendarDate?>(PersonaCalendarDate(2026, 12, 18)) }
        var calendarStyle by remember { mutableStateOf(PersonaCalendarStyle.DarkCanvas) }
        var tableSort by remember {
            mutableStateOf(PersonaTableSortState("value", PersonaSortDirection.Descending))
        }
        var selectedTableRowId by remember { mutableStateOf<String?>("2024") }
        var tableStyle by remember { mutableStateOf(PersonaTableStyle.PaperLedger) }

        val comparisonSeries = remember(colors) {
            persistentListOf(
                PersonaBarSeries(
                    id = "invested",
                    label = "Invested",
                    color = colors.chartSeries[2],
                ),
                PersonaBarSeries(
                    id = "value",
                    label = "Current Value",
                    color = colors.accentPrimary,
                ),
            )
        }
        val categorySeries = remember(colors) {
            persistentListOf(
                PersonaBarSeries(
                    id = "spend",
                    label = "Monthly Spend",
                    color = colors.accentSecondary,
                ),
            )
        }

        PersonaScaffold(
            modifier = modifier,
            backdropPreset = PersonaBackdropPreset.NoirShards,
            backdropWatermark = "DATA",
            topBar = {
                PersonaTopBar(
                    title = "Data Display",
                    navigationIcon = onBackClick?.let { back ->
                        {
                            PersonaIconButton(
                                onClick = back,
                                contentDescription = "Back",
                                style = PersonaIconButtonStyle.DarkPlate,
                            ) {
                                PersonaIcon(GalleryIcons.ArrowBack, contentDescription = null)
                            }
                        }
                    },
                )
            },
        ) { innerPadding ->
            CenteredGalleryScrollColumn(
                innerPadding = innerPadding,
                maxWidth = 680.dp,
                horizontalPadding = spacing.md,
                verticalPadding = spacing.sm,
                verticalSpacing = spacing.md,
            ) {
                PersonaSectionRibbon(
                    title = "Grouped Bar Chart",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaCard(
                    modifier = Modifier.fillMaxWidth(),
                    tone = PersonaCardTone.Dark,
                    cutoutSpec = PersonaCutouts.FallingSubtle,
                    shadow = PersonaShadowSpec.Standard,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                ) {
                    PersonaBarChart(
                        entries = YearlyComparisonEntries,
                        series = comparisonSeries,
                        orientation = PersonaBarOrientation.Vertical,
                        selectedIndex = selectedYearIndex,
                        onSelectEntry = { idx ->
                            selectedYearIndex = idx
                            feedback.trigger(PersonaFeedbackEvent.Select)
                        },
                        yAxisLabelFormatter = ::formatCompactDollar,
                        animate = !reducedMotion,
                    )
                }

                PersonaSectionRibbon(
                    title = "Ranked Horizontal Bars",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaCard(
                    modifier = Modifier.fillMaxWidth(),
                    tone = PersonaCardTone.Dark,
                    cutoutSpec = PersonaCutouts.RisingSubtle,
                    shadow = PersonaShadowSpec.Standard,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        PersonaText(
                            text = "Tap a row to focus its category breakdown.",
                            style = PersonaTheme.typography.caption,
                            color = colors.onDarkMuted,
                        )
                        PersonaBarChart(
                            entries = RankedCategoryEntries,
                            series = categorySeries,
                            orientation = PersonaBarOrientation.Horizontal,
                            selectedIndex = selectedCategoryIndex,
                            onSelectEntry = { idx ->
                                selectedCategoryIndex = idx
                                feedback.trigger(PersonaFeedbackEvent.Select)
                            },
                            yAxisLabelFormatter = ::formatCompactDollar,
                            animate = !reducedMotion,
                        )
                    }
                }

                PersonaSectionRibbon(
                    title = "Calendar Date Picker",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    PersonaChip(
                        label = "Dark Canvas",
                        selected = calendarStyle == PersonaCalendarStyle.DarkCanvas,
                        onClick = {
                            calendarStyle = PersonaCalendarStyle.DarkCanvas
                            feedback.trigger(PersonaFeedbackEvent.Select)
                        },
                    )
                    PersonaChip(
                        label = "Paper Sheet",
                        selected = calendarStyle == PersonaCalendarStyle.PaperSheet,
                        onClick = {
                            calendarStyle = PersonaCalendarStyle.PaperSheet
                            feedback.trigger(PersonaFeedbackEvent.Select)
                        },
                    )
                    PersonaChip(
                        label = if (rangeEndDate != null) "Range" else "Single",
                        selected = rangeEndDate != null,
                        onClick = {
                            rangeEndDate = if (rangeEndDate != null) {
                                null
                            } else {
                                PersonaCalendarDate(displayedMonth.year, displayedMonth.month, 18)
                            }
                            feedback.trigger(PersonaFeedbackEvent.Select)
                        },
                    )
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    PersonaCalendarDatePicker(
                        displayedMonth = displayedMonth,
                        onMonthChange = { next ->
                            displayedMonth = next
                            feedback.trigger(PersonaFeedbackEvent.Select)
                        },
                        selectedDate = selectedDate,
                        rangeEnd = rangeEndDate,
                        today = CalendarTodayDate,
                        highlightedDates = CalendarDeadlineDates,
                        style = calendarStyle,
                        modifier = Modifier
                            .widthIn(max = 440.dp)
                            .fillMaxWidth(),
                        onSelectDate = { picked ->
                            if (rangeEndDate != null) {
                                if (picked > selectedDate) {
                                    rangeEndDate = picked
                                } else {
                                    selectedDate = picked
                                }
                            } else {
                                selectedDate = picked
                            }
                            feedback.trigger(PersonaFeedbackEvent.Confirm)
                        },
                    )
                }

                PersonaSectionRibbon(
                    title = "Sortable Data Table",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    PersonaChip(
                        label = "Paper Ledger",
                        selected = tableStyle == PersonaTableStyle.PaperLedger,
                        onClick = {
                            tableStyle = PersonaTableStyle.PaperLedger
                            feedback.trigger(PersonaFeedbackEvent.Select)
                        },
                    )
                    PersonaChip(
                        label = "Dark Ledger",
                        selected = tableStyle == PersonaTableStyle.DarkLedger,
                        onClick = {
                            tableStyle = PersonaTableStyle.DarkLedger
                            feedback.trigger(PersonaFeedbackEvent.Select)
                        },
                    )
                }

                PersonaDataTable(
                    columns = LedgerColumns,
                    rows = LedgerRows,
                    sortState = tableSort,
                    onSortColumn = { col ->
                        val defaultDir = if (col.numeric) {
                            PersonaSortDirection.Descending
                        } else {
                            PersonaSortDirection.Ascending
                        }
                        tableSort = toggleTableSort(tableSort, col.id, defaultDir)
                        feedback.trigger(PersonaFeedbackEvent.Select)
                    },
                    selectedRowId = selectedTableRowId,
                    onRowClick = { row ->
                        selectedTableRowId = row.id
                        feedback.trigger(PersonaFeedbackEvent.Select)
                    },
                    style = tableStyle,
                )

                Spacer(modifier = Modifier.height(spacing.lg))
            }
        }
    }
}

@PersonaPreview
@Composable
private fun PersonaDataDisplayShowcasePreview() {
    PersonaDataDisplayShowcase(reducedMotion = true)
}
