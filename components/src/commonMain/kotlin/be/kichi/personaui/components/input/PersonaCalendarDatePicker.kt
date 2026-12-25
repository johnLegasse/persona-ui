package be.kichi.personaui.components.input

import androidx.compose.foundation.LocalIndication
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.list.PersonaSlantedDivider
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.ParallelogramShape
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentList

/**
 * Pure-Kotlin Gregorian calendar date (`year`, `month` in `1..12`, `day` in `1..daysInMonth`)
 * requiring zero external date libraries so `:persona-ui:components` stays lightweight across all
 * KMP targets.
 */
@Immutable
public data class PersonaCalendarDate(
    public val year: Int,
    public val month: Int,
    public val day: Int,
) : Comparable<PersonaCalendarDate> {
    init {
        require(month in 1..12) { "month must be in 1..12, got $month" }
        val maxDay = daysInMonth(year, month)
        require(day in 1..maxDay) { "day must be in 1..$maxDay for $year-$month, got $day" }
    }

    /** Returns the [PersonaCalendarMonth] containing this date. */
    public fun toCalendarMonth(): PersonaCalendarMonth = PersonaCalendarMonth(year = year, month = month)

    override fun compareTo(other: PersonaCalendarDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }
}

/**
 * Displayed month (`year`, `month` in `1..12`) for [PersonaCalendarDatePicker].
 */
@Immutable
public data class PersonaCalendarMonth(
    public val year: Int,
    public val month: Int,
) : Comparable<PersonaCalendarMonth> {
    init {
        require(month in 1..12) { "month must be in 1..12, got $month" }
    }

    /** Returns the preceding calendar month, rolling `year` back across January. */
    public fun previousMonth(): PersonaCalendarMonth = if (month == 1) {
        PersonaCalendarMonth(year = year - 1, month = 12)
    } else {
        PersonaCalendarMonth(year = year, month = month - 1)
    }

    /** Returns the following calendar month, rolling `year` forward across December. */
    public fun nextMonth(): PersonaCalendarMonth = if (month == 12) {
        PersonaCalendarMonth(year = year + 1, month = 1)
    } else {
        PersonaCalendarMonth(year = year, month = month + 1)
    }

    override fun compareTo(other: PersonaCalendarMonth): Int {
        if (year != other.year) return year.compareTo(other.year)
        return month.compareTo(other.month)
    }
}

/**
 * First weekday column displayed by [PersonaCalendarDatePicker].
 */
@Immutable
public enum class PersonaCalendarFirstDayOfWeek {
    /** ISO standard week starting on Monday. */
    Monday,

    /** Week starting on Sunday. */
    Sunday,
}

/**
 * Surface contrast polarity for [PersonaCalendarDatePicker].
 */
@Immutable
public enum class PersonaCalendarStyle {
    /** Obsidian dark calendar body with accent ribbon header and white/muted day figures. */
    DarkCanvas,

    /** Stark paper calendar body with ink ribbon header and high-contrast ink day figures. */
    PaperSheet,
}

/** Default English uppercase month abbreviations (`1..12`). */
public val DefaultPersonaMonthNames: ImmutableList<String> = persistentListOf(
    "JANUARY",
    "FEBRUARY",
    "MARCH",
    "APRIL",
    "MAY",
    "JUNE",
    "JULY",
    "AUGUST",
    "SEPTEMBER",
    "OCTOBER",
    "NOVEMBER",
    "DECEMBER",
)

/** Default single-letter weekday headers starting on Monday (`M..S`). */
public val DefaultPersonaMondayFirstWeekdays: ImmutableList<String> = persistentListOf(
    "M",
    "T",
    "W",
    "T",
    "F",
    "S",
    "S",
)

/** Default single-letter weekday headers starting on Sunday (`S..S`). */
public val DefaultPersonaSundayFirstWeekdays: ImmutableList<String> = persistentListOf(
    "S",
    "M",
    "T",
    "W",
    "T",
    "F",
    "S",
)

/** Returns `true` when [year] is a Gregorian leap year. */
public fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

/** Returns the number of calendar days in [month] (`1..12`) of [year]. */
public fun daysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if (isLeapYear(year)) 29 else 28
    else -> throw IllegalArgumentException("month must be in 1..12, got $month")
}

/**
 * Computes the day-of-week index for a Gregorian date using Sakamoto's algorithm:
 * `0 = Sunday`, `1 = Monday`, ..., `6 = Saturday`.
 */
public fun dayOfWeekIndex(year: Int, month: Int, day: Int): Int {
    val monthOffsets = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
    val adjustedYear = if (month < 3) year - 1 else year
    val raw = adjustedYear + adjustedYear / 4 - adjustedYear / 100 + adjustedYear / 400 +
        monthOffsets[month - 1] + day
    return raw.mod(7)
}

/**
 * Builds the flat 7-column grid of [PersonaCalendarDate] cells for [month], padding leading and
 * trailing slots with `null` so the returned list length is always a multiple of 7.
 */
public fun buildCalendarMonthCells(
    month: PersonaCalendarMonth,
    firstDayOfWeek: PersonaCalendarFirstDayOfWeek = PersonaCalendarFirstDayOfWeek.Monday,
): ImmutableList<PersonaCalendarDate?> {
    val firstDow = dayOfWeekIndex(month.year, month.month, 1) // 0=Sun..6=Sat
    val leadingBlanks = when (firstDayOfWeek) {
        PersonaCalendarFirstDayOfWeek.Sunday -> firstDow
        PersonaCalendarFirstDayOfWeek.Monday -> (firstDow + 6).mod(7)
    }
    val totalDays = daysInMonth(month.year, month.month)
    val totalCells = ((leadingBlanks + totalDays + 6) / 7) * 7

    return List(totalCells) { slot ->
        val dayNumber = slot - leadingBlanks + 1
        if (dayNumber in 1..totalDays) {
            PersonaCalendarDate(year = month.year, month = month.month, day = dayNumber)
        } else {
            null
        }
    }.toPersistentList()
}

/** Returns `true` when [date] falls within the inclusive `[minDate, maxDate]` bounds. */
public fun isDateEnabled(
    date: PersonaCalendarDate,
    minDate: PersonaCalendarDate? = null,
    maxDate: PersonaCalendarDate? = null,
): Boolean {
    if (minDate != null && date < minDate) return false
    if (maxDate != null && date > maxDate) return false
    return true
}

/**
 * Returns `true` when [date] lies strictly or inclusively inside the range defined by [rangeStart]
 * and [rangeEnd] (automatically normalizing order if `rangeEnd < rangeStart`).
 */
public fun isDateInRange(
    date: PersonaCalendarDate,
    rangeStart: PersonaCalendarDate?,
    rangeEnd: PersonaCalendarDate?,
): Boolean {
    if (rangeStart == null || rangeEnd == null) return false
    val low = if (rangeStart <= rangeEnd) rangeStart else rangeEnd
    val high = if (rangeStart <= rangeEnd) rangeEnd else rangeStart
    return date in low..high
}

/**
 * Persona-styled Gregorian calendar date picker inspired by Persona 5's iconic calendar transitions.
 *
 * Features a slanted month/year ribbon flanked by angled `<` / `>` navigation plates, a bold
 * weekday strip with [PersonaSlantedDivider], a 7-column day grid with a rotated crimson cutout
 * stamp for the selected date, optional range highlight bands ([rangeEnd]), a [today] indicator
 * frame, and optional event/deadline markers ([highlightedDates]).
 */
@Composable
public fun PersonaCalendarDatePicker(
    displayedMonth: PersonaCalendarMonth,
    onMonthChange: (PersonaCalendarMonth) -> Unit,
    selectedDate: PersonaCalendarDate?,
    onSelectDate: (PersonaCalendarDate) -> Unit,
    modifier: Modifier = Modifier,
    rangeEnd: PersonaCalendarDate? = null,
    today: PersonaCalendarDate? = null,
    minDate: PersonaCalendarDate? = null,
    maxDate: PersonaCalendarDate? = null,
    highlightedDates: ImmutableSet<PersonaCalendarDate> = persistentSetOf(),
    firstDayOfWeek: PersonaCalendarFirstDayOfWeek = PersonaCalendarFirstDayOfWeek.Monday,
    style: PersonaCalendarStyle = PersonaCalendarStyle.DarkCanvas,
    monthNames: ImmutableList<String> = DefaultPersonaMonthNames,
    weekdayLabels: ImmutableList<String> = if (firstDayOfWeek == PersonaCalendarFirstDayOfWeek.Monday) {
        DefaultPersonaMondayFirstWeekdays
    } else {
        DefaultPersonaSundayFirstWeekdays
    },
    previousMonthContentDescription: String = "Previous month",
    nextMonthContentDescription: String = "Next month",
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val isDark = style == PersonaCalendarStyle.DarkCanvas

    val surfaceBg = if (isDark) colors.surfaceDark else colors.surfacePaper
    val contentColor = if (isDark) colors.onDark else colors.ink
    val mutedColor = if (isDark) colors.onDarkMuted else colors.onPaperMuted
    val borderStyle = if (isDark) {
        PersonaBorderStyle.Uniform(PersonaTheme.borders.standard, colors.borderOnDark)
    } else {
        PersonaBorderStyle.Uniform(PersonaTheme.borders.standard, colors.borderOnLight)
    }

    val prevMonth = remember(displayedMonth) { displayedMonth.previousMonth() }
    val nextMonth = remember(displayedMonth) { displayedMonth.nextMonth() }
    val canGoPrevious = minDate == null || prevMonth >= minDate.toCalendarMonth()
    val canGoNext = maxDate == null || nextMonth <= maxDate.toCalendarMonth()

    val monthLabel = monthNames.getOrElse(displayedMonth.month - 1) {
        displayedMonth.month.toString()
    }
    val cells = remember(displayedMonth, firstDayOfWeek) {
        buildCalendarMonthCells(displayedMonth, firstDayOfWeek)
    }
    val weekRows = remember(cells) { cells.chunked(7) }

    PersonaSurface(
        modifier = modifier.fillMaxWidth(),
        shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
        backgroundColor = surfaceBg,
        contentColor = contentColor,
        borderStyle = borderStyle,
        shadow = PersonaShadowSpec.Standard,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CalendarHeaderRow(
                monthLabel = monthLabel,
                yearLabel = displayedMonth.year.toString(),
                isDark = isDark,
                canGoPrevious = canGoPrevious,
                canGoNext = canGoNext,
                previousContentDescription = previousMonthContentDescription,
                nextContentDescription = nextMonthContentDescription,
                onPreviousClick = { onMonthChange(prevMonth) },
                onNextClick = { onMonthChange(nextMonth) },
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (idx in 0 until 7) {
                        val weekday = weekdayLabels.getOrElse(idx) { "" }
                        PersonaText(
                            text = weekday,
                            style = typography.label,
                            color = mutedColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                PersonaSlantedDivider(
                    color = if (isDark) colors.onDark.copy(alpha = 0.24f) else colors.ink.copy(alpha = 0.22f),
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                weekRows.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        week.forEach { cellDate ->
                            if (cellDate == null) {
                                Spacer(modifier = Modifier.weight(1f).height(40.dp))
                            } else {
                                val enabled = isDateEnabled(cellDate, minDate, maxDate)
                                val isEndpoint = cellDate == selectedDate || cellDate == rangeEnd
                                val inRange = isDateInRange(cellDate, selectedDate, rangeEnd)
                                val isToday = cellDate == today
                                val isHighlighted = cellDate in highlightedDates

                                CalendarDayCell(
                                    date = cellDate,
                                    monthLabel = monthLabel,
                                    isDark = isDark,
                                    enabled = enabled,
                                    isSelected = isEndpoint,
                                    isInRange = inRange && !isEndpoint,
                                    isToday = isToday,
                                    isHighlighted = isHighlighted,
                                    onClick = { onSelectDate(cellDate) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarHeaderRow(
    monthLabel: String,
    yearLabel: String,
    isDark: Boolean,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    previousContentDescription: String,
    nextContentDescription: String,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val ribbonBg = if (isDark) colors.accentPrimary else colors.ink
    val ribbonContent = if (isDark) colors.onAccentPrimary else colors.onDark
    val ribbonBorder = if (isDark) colors.borderOnLight else colors.borderOnDark

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CalendarNavChevronButton(
            pointsLeft = true,
            isDark = isDark,
            enabled = canGoPrevious,
            contentDescription = previousContentDescription,
            onClick = onPreviousClick,
        )

        PersonaSurface(
            modifier = Modifier.weight(1f),
            shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
            backgroundColor = ribbonBg,
            contentColor = ribbonContent,
            borderStyle = PersonaBorderStyle.Uniform(PersonaTheme.borders.thin, ribbonBorder),
            shadow = PersonaShadowSpec.Subtle,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
            applySafeInsets = false,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PersonaText(
                    text = "$monthLabel $yearLabel",
                    style = typography.sectionRibbon,
                    color = ribbonContent,
                    tabularNumbers = true,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        CalendarNavChevronButton(
            pointsLeft = false,
            isDark = isDark,
            enabled = canGoNext,
            contentDescription = nextContentDescription,
            onClick = onNextClick,
        )
    }
}

@Composable
private fun CalendarNavChevronButton(
    pointsLeft: Boolean,
    isDark: Boolean,
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = PersonaTheme.colors
    val plateBg = if (isDark) colors.surfacePaper else colors.canvasElevated
    val glyphColor = if (isDark) colors.ink else colors.onDark
    val effectiveAlpha = if (enabled) 1f else 0.35f
    val interactionSource = remember { MutableInteractionSource() }

    PersonaSurface(
        modifier = Modifier
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
            .graphicsLayer { alpha = effectiveAlpha }
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        shape = ParallelogramShape(skewX = 5.dp),
        backgroundColor = plateBg,
        contentColor = glyphColor,
        borderStyle = PersonaBorderStyle.Uniform(PersonaTheme.borders.thin, colors.ink),
        shadow = PersonaShadowSpec.None,
        contentPadding = PaddingValues(0.dp),
        applySafeInsets = false,
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center,
        ) {
            Spacer(
                modifier = Modifier
                    .size(14.dp)
                    .drawWithCache {
                        val path = Path().apply {
                            val leftX = size.width * 0.30f
                            val rightX = size.width * 0.70f
                            val midY = size.height * 0.50f
                            val topY = size.height * 0.16f
                            val bottomY = size.height * 0.84f
                            if (pointsLeft) {
                                moveTo(rightX, topY)
                                lineTo(leftX, midY)
                                lineTo(rightX, bottomY)
                            } else {
                                moveTo(leftX, topY)
                                lineTo(rightX, midY)
                                lineTo(leftX, bottomY)
                            }
                        }
                        val stroke = Stroke(
                            width = 2.4.dp.toPx(),
                            cap = StrokeCap.Square,
                            join = StrokeJoin.Miter,
                        )
                        onDrawBehind {
                            drawPath(path = path, color = glyphColor, style = stroke)
                        }
                    },
            )
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: PersonaCalendarDate,
    monthLabel: String,
    isDark: Boolean,
    enabled: Boolean,
    isSelected: Boolean,
    isInRange: Boolean,
    isToday: Boolean,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val interactionSource = remember(date) { MutableInteractionSource() }

    val baseTextColor = when {
        isSelected -> colors.onAccentPrimary
        !enabled -> (if (isDark) colors.onDarkMuted else colors.onPaperMuted).copy(alpha = 0.35f)
        isToday -> if (isDark) colors.accentSecondary else colors.accentPrimary
        isDark -> colors.onDark
        else -> colors.ink
    }
    val rangeFillColor = if (isDark) {
        colors.accentSecondary.copy(alpha = 0.28f)
    } else {
        colors.accentSecondary.copy(alpha = 0.45f)
    }
    val todayOutlineColor = if (isDark) colors.accentSecondary else colors.accentPrimary
    val markerColor = when {
        isSelected -> colors.onAccentPrimary
        isDark -> colors.accentSecondary
        else -> colors.accentPrimary
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 36.dp, minHeight = 40.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$monthLabel ${date.day}, ${date.year}"
                selected = isSelected
            }
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .drawWithCache {
                val skew = 4.dp.toPx()
                val padX = 2.dp.toPx()
                val padY = 3.dp.toPx()
                val strokePx = 1.75.dp.toPx()
                val shadowOffsetPx = 2.dp.toPx()

                val bandPath = Path().apply {
                    moveTo(skew, padY)
                    lineTo(size.width, padY)
                    lineTo(size.width - skew, size.height - padY)
                    lineTo(0f, size.height - padY)
                    close()
                }
                val stampPath = Path().apply {
                    moveTo(padX + skew, padY)
                    lineTo(size.width - padX, padY)
                    lineTo(size.width - padX - skew, size.height - padY)
                    lineTo(padX, size.height - padY)
                    close()
                }
                val stampShadowPath = Path().apply {
                    moveTo(padX + skew + shadowOffsetPx, padY + shadowOffsetPx)
                    lineTo(size.width - padX + shadowOffsetPx, padY + shadowOffsetPx)
                    lineTo(size.width - padX - skew + shadowOffsetPx, size.height - padY + shadowOffsetPx)
                    lineTo(padX + shadowOffsetPx, size.height - padY + shadowOffsetPx)
                    close()
                }
                val outlineStroke = Stroke(width = strokePx, join = StrokeJoin.Miter)
                val dotRadius = 2.3.dp.toPx()
                val dotCenter = Offset(size.width / 2f, size.height - 6.dp.toPx())

                onDrawBehind {
                    if (isInRange) {
                        drawPath(path = bandPath, color = rangeFillColor)
                    }
                    if (isSelected) {
                        drawPath(path = stampShadowPath, color = colors.ink)
                        drawPath(path = stampPath, color = colors.accentPrimary)
                        drawPath(
                            path = stampPath,
                            color = if (isDark) colors.onDark else colors.ink,
                            style = outlineStroke,
                        )
                    } else if (isToday) {
                        drawPath(
                            path = stampPath,
                            color = todayOutlineColor,
                            style = outlineStroke,
                        )
                    }
                    if (isHighlighted) {
                        drawCircle(
                            color = markerColor,
                            radius = dotRadius,
                            center = dotCenter,
                        )
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        PersonaText(
            text = date.day.toString(),
            style = if (isSelected || isToday) typography.label else typography.body,
            color = baseTextColor,
            tabularNumbers = true,
            maxLines = 1,
            modifier = Modifier.padding(bottom = if (isHighlighted) 4.dp else 0.dp),
        )
    }
}
