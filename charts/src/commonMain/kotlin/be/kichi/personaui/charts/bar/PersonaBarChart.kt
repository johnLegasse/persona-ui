package be.kichi.personaui.charts.bar

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.charts.line.PersonaChartTooltip
import be.kichi.personaui.charts.line.computeYAxisTicks
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Orientation presets for [PersonaBarChart].
 */
@Immutable
public enum class PersonaBarOrientation {
    /** Vertical column bars rising from the bottom baseline with comic slanted tops. */
    Vertical,

    /** Horizontal ranked bars extending left-to-right with skewed ends and trailing readouts. */
    Horizontal,
}

/**
 * Series metadata for single or grouped [PersonaBarChart] datasets.
 */
@Immutable
public data class PersonaBarSeries(
    public val id: String,
    public val label: String,
    public val color: Color = Color.Unspecified,
)

/**
 * Category group displayed in [PersonaBarChart]. Each entry carries one value per series in
 * [values] (use [PersonaBarEntry.single] for single-series charts).
 */
@Immutable
public data class PersonaBarEntry(
    public val id: String,
    public val label: String,
    public val values: ImmutableList<Float>,
    public val tooltipLabel: String? = null,
) {
    public companion object {
        /** Convenience constructor for single-series bar entries. */
        public fun single(
            id: String,
            label: String,
            value: Float,
            tooltipLabel: String? = null,
        ): PersonaBarEntry = PersonaBarEntry(
            id = id,
            label = label,
            values = persistentListOf(value),
            tooltipLabel = tooltipLabel,
        )
    }
}

/**
 * Computes a clean non-zero upper scale bound for [entries], respecting [maxValueOverride] when
 * provided and adding a modest headroom step for readability.
 */
public fun computeBarMaxValue(
    entries: List<PersonaBarEntry>,
    maxValueOverride: Float? = null,
): Float {
    if (maxValueOverride != null && maxValueOverride > 0f) return maxValueOverride
    val rawMax = entries
        .flatMap { it.values }
        .maxOfOrNull { it.coerceAtLeast(0f) }
        ?: 0f
    if (rawMax <= 0f) return 100f
    val padded = rawMax * 1.12f
    val magnitude = when {
        padded >= 10_000f -> 1_000f
        padded >= 1_000f -> 100f
        padded >= 100f -> 10f
        padded >= 10f -> 5f
        else -> 1f
    }
    return (ceil(padded / magnitude) * magnitude).coerceAtLeast(1f)
}

/**
 * Maps a touch coordinate along the primary bar axis back to the tapped category index in
 * `[0, count - 1]`, or `null` when [count] is zero.
 */
public fun resolveBarGroupIndexForTouch(
    touchCoordinate: Float,
    plotStart: Float,
    plotSpan: Float,
    count: Int,
): Int? {
    if (count <= 0 || plotSpan <= 0f) return null
    val normalized = ((touchCoordinate - plotStart) / plotSpan).coerceIn(0f, 0.9999f)
    return (normalized * count).toInt().coerceIn(0, count - 1)
}

/**
 * Comic-outlined Persona bar chart supporting both [PersonaBarOrientation.Vertical] (single &
 * grouped columns with floating notched [PersonaChartTooltip]) and
 * [PersonaBarOrientation.Horizontal] (ranked skewed horizontal bars with trailing tabular values).
 */
@Composable
public fun PersonaBarChart(
    entries: ImmutableList<PersonaBarEntry>,
    modifier: Modifier = Modifier,
    series: ImmutableList<PersonaBarSeries> = persistentListOf(),
    orientation: PersonaBarOrientation = PersonaBarOrientation.Vertical,
    selectedIndex: Int? = null,
    onSelectEntry: ((Int) -> Unit)? = null,
    chartHeight: Dp = 204.dp,
    yTickCount: Int = 4,
    maxValue: Float? = null,
    yAxisLabelFormatter: (Float) -> String = { "${it.roundToInt()}" },
    tooltipFormatter: (PersonaBarEntry) -> String = { entry ->
        entry.tooltipLabel ?: entry.values.joinToString(" / ") { yAxisLabelFormatter(it) }
    },
    gridColor: Color = PersonaTheme.colors.onDark.copy(alpha = 0.14f),
    animate: Boolean = true,
) {
    if (entries.isEmpty()) return

    val colors = PersonaTheme.colors
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val resolvedMax = remember(entries, maxValue) { computeBarMaxValue(entries, maxValue) }

    val reveal = remember(entries, animate, reducedMotion) {
        Animatable(if (animate && !reducedMotion) 0f else 1f)
    }
    if (animate && !reducedMotion) {
        LaunchedEffect(entries) {
            reveal.snapTo(0f)
            reveal.animateTo(1f, animationSpec = motion.fastTween(motion.chartDrawDurationMs))
        }
    }

    val seriesCount = remember(entries, series) {
        maxOf(series.size, entries.maxOfOrNull { it.values.size } ?: 1).coerceAtLeast(1)
    }
    val resolvedSeriesColors = remember(series, seriesCount, colors.chartSeries) {
        List(seriesCount) { idx ->
            series.getOrNull(idx)?.color?.takeOrElse {
                colors.chartSeries[idx % colors.chartSeries.size]
            } ?: colors.chartSeries[idx % colors.chartSeries.size]
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (series.size > 1) {
            BarSeriesLegend(
                series = series,
                seriesColors = resolvedSeriesColors,
            )
        }

        when (orientation) {
            PersonaBarOrientation.Vertical -> VerticalBarChartBody(
                entries = entries,
                seriesColors = resolvedSeriesColors,
                selectedIndex = selectedIndex?.takeIf { it in entries.indices },
                onSelectEntry = onSelectEntry,
                chartHeight = chartHeight,
                yTickCount = yTickCount,
                maxValue = resolvedMax,
                yAxisLabelFormatter = yAxisLabelFormatter,
                tooltipFormatter = tooltipFormatter,
                gridColor = gridColor,
                revealProvider = { reveal.value },
            )

            PersonaBarOrientation.Horizontal -> HorizontalBarChartBody(
                entries = entries,
                seriesColors = resolvedSeriesColors,
                selectedIndex = selectedIndex?.takeIf { it in entries.indices },
                onSelectEntry = onSelectEntry,
                maxValue = resolvedMax,
                valueFormatter = yAxisLabelFormatter,
                revealProvider = { reveal.value },
            )
        }
    }
}

@Composable
private fun BarSeriesLegend(
    series: ImmutableList<PersonaBarSeries>,
    seriesColors: List<Color>,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        series.forEachIndexed { index, item ->
            val swatchColor = seriesColors[index % seriesColors.size]
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(
                    modifier = Modifier
                        .size(10.dp)
                        .drawWithCache {
                            val stroke = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Miter)
                            onDrawBehind {
                                drawRect(color = swatchColor)
                                drawRect(color = colors.borderOnDark, style = stroke)
                            }
                        },
                )
                PersonaText(
                    text = item.label,
                    style = PersonaTheme.typography.caption,
                    color = colors.onDarkMuted,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun VerticalBarChartBody(
    entries: ImmutableList<PersonaBarEntry>,
    seriesColors: List<Color>,
    selectedIndex: Int?,
    onSelectEntry: ((Int) -> Unit)?,
    chartHeight: Dp,
    yTickCount: Int,
    maxValue: Float,
    yAxisLabelFormatter: (Float) -> String,
    tooltipFormatter: (PersonaBarEntry) -> String,
    gridColor: Color,
    revealProvider: () -> Float,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val yTicks = remember(maxValue, yTickCount) { computeYAxisTicks(0f, maxValue, yTickCount) }
    val latestOnSelect by rememberUpdatedState(onSelectEntry)
    val topTooltipSpace = 42.dp

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
        ) {
            Column(
                modifier = Modifier
                    .width(44.dp)
                    .fillMaxHeight()
                    .padding(top = topTooltipSpace, bottom = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                yTicks.forEach { tick ->
                    PersonaText(
                        text = yAxisLabelFormatter(tick),
                        style = typography.caption,
                        color = colors.onDarkMuted,
                        tabularNumbers = true,
                        maxLines = 1,
                    )
                }
            }

            Layout(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 8.dp),
                content = {
                    Spacer(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(entries, latestOnSelect) {
                                if (latestOnSelect == null || entries.isEmpty()) return@pointerInput
                                val padH = 6.dp.toPx()
                                detectTapGestures { offset ->
                                    val idx = resolveBarGroupIndexForTouch(
                                        touchCoordinate = offset.x,
                                        plotStart = padH,
                                        plotSpan = (size.width - padH * 2f).coerceAtLeast(1f),
                                        count = entries.size,
                                    )
                                    if (idx != null) latestOnSelect?.invoke(idx)
                                }
                            }
                            .drawWithCache {
                                val w = size.width
                                val h = size.height
                                val padH = 6.dp.toPx()
                                val plotW = (w - padH * 2f).coerceAtLeast(1f)
                                val topInset = topTooltipSpace.toPx()
                                val plotH = (h - topInset - 2.dp.toPx()).coerceAtLeast(1f)
                                val baselineY = h - 1.dp.toPx()
                                val gridStrokePx = 1.dp.toPx()
                                val barOutlineStroke = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter)
                                val activeHaloStroke = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter)
                                val slantDropPx = 4.dp.toPx()
                                val groupSpan = plotW / entries.size.toFloat()
                                val groupInset = (groupSpan * 0.14f).coerceAtMost(10.dp.toPx())
                                val innerGap = 3.dp.toPx()
                                val barPath = Path()

                                onDrawBehind {
                                    for (tickIndex in yTicks.indices) {
                                        val frac = if (yTicks.size <= 1) {
                                            0f
                                        } else {
                                            tickIndex.toFloat() / (yTicks.size - 1).toFloat()
                                        }
                                        val gy = topInset + plotH * frac
                                        drawLine(
                                            color = gridColor,
                                            start = Offset(0f, gy),
                                            end = Offset(w, gy),
                                            strokeWidth = gridStrokePx,
                                        )
                                    }

                                    drawLine(
                                        color = gridColor.copy(alpha = 0.35f),
                                        start = Offset(0f, baselineY),
                                        end = Offset(w, baselineY),
                                        strokeWidth = gridStrokePx,
                                    )

                                    val reveal = revealProvider().coerceIn(0f, 1f)
                                    for (groupIdx in entries.indices) {
                                        val entry = entries[groupIdx]
                                        val count = entry.values.size.coerceAtLeast(1)
                                        val groupLeft = padH + (groupIdx * groupSpan) + groupInset
                                        val usableW = (groupSpan - groupInset * 2f).coerceAtLeast(4f)
                                        val singleBarW = ((usableW - innerGap * (count - 1)) / count.toFloat())
                                            .coerceAtLeast(3f)
                                        val isGroupSelected = groupIdx == selectedIndex
                                        val barAlpha = if (selectedIndex != null && !isGroupSelected) 0.62f else 1f

                                        for (sIdx in entry.values.indices) {
                                            val rawVal = entry.values[sIdx].coerceAtLeast(0f)
                                            val frac = (rawVal / maxValue).coerceIn(0f, 1f) * reveal
                                            val barH = plotH * frac
                                            if (barH <= 0.5f) continue

                                            val left = groupLeft + sIdx * (singleBarW + innerGap)
                                            val right = left + singleBarW
                                            val top = baselineY - barH
                                            val topSlant = slantDropPx.coerceAtMost(barH * 0.35f)

                                            barPath.rewind()
                                            barPath.moveTo(left, top + topSlant)
                                            barPath.lineTo(right, top)
                                            barPath.lineTo(right, baselineY)
                                            barPath.lineTo(left, baselineY)
                                            barPath.close()

                                            val fillColor =
                                                seriesColors[sIdx % seriesColors.size].copy(alpha = barAlpha)
                                            drawPath(path = barPath, color = fillColor)
                                            drawPath(
                                                path = barPath,
                                                color = if (isGroupSelected) colors.onDark else colors.ink,
                                                style = if (isGroupSelected) activeHaloStroke else barOutlineStroke,
                                            )
                                        }
                                    }
                                }
                            },
                    )

                    if (selectedIndex != null) {
                        PersonaChartTooltip(text = tooltipFormatter(entries[selectedIndex]))
                    }
                },
            ) { measurables, constraints ->
                val plotPlaceable = measurables[0].measure(
                    Constraints.fixed(constraints.maxWidth, constraints.maxHeight),
                )
                val tooltipPlaceable = measurables.getOrNull(1)?.measure(
                    Constraints(
                        minWidth = 0,
                        maxWidth = constraints.maxWidth,
                        minHeight = 0,
                        maxHeight = constraints.maxHeight,
                    ),
                )

                layout(constraints.maxWidth, constraints.maxHeight) {
                    plotPlaceable.placeRelative(0, 0)

                    if (tooltipPlaceable != null && selectedIndex != null) {
                        val padH = 6.dp.toPx()
                        val plotW = (constraints.maxWidth - padH * 2f).coerceAtLeast(1f)
                        val groupSpan = plotW / entries.size.toFloat()
                        val anchorCenterX = padH + ((selectedIndex + 0.5f) * groupSpan)
                        val maxBarVal = entries[selectedIndex].values.maxOrNull()?.coerceAtLeast(0f) ?: 0f
                        val topInset = topTooltipSpace.toPx()
                        val plotH = (constraints.maxHeight - topInset - 2.dp.toPx()).coerceAtLeast(1f)
                        val baselineY = constraints.maxHeight - 1.dp.toPx()
                        val topY = baselineY - (plotH * (maxBarVal / maxValue).coerceIn(0f, 1f))

                        val maxX = (constraints.maxWidth - tooltipPlaceable.width).coerceAtLeast(0)
                        val tx = (anchorCenterX - tooltipPlaceable.width / 2f).roundToInt().coerceIn(0, maxX)
                        val ty = (topY - tooltipPlaceable.height - 6.dp.toPx())
                            .roundToInt()
                            .coerceIn(0, (constraints.maxHeight - tooltipPlaceable.height).coerceAtLeast(0))
                        tooltipPlaceable.placeRelative(tx, ty)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 58.dp, end = 6.dp),
        ) {
            entries.forEachIndexed { index, entry ->
                val isSelected = index == selectedIndex
                PersonaText(
                    text = entry.label,
                    style = typography.caption,
                    color = if (isSelected) colors.onDark else colors.onDarkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HorizontalBarChartBody(
    entries: ImmutableList<PersonaBarEntry>,
    seriesColors: List<Color>,
    selectedIndex: Int?,
    onSelectEntry: ((Int) -> Unit)?,
    maxValue: Float,
    valueFormatter: (Float) -> String,
    revealProvider: () -> Float,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        entries.forEachIndexed { index, entry ->
            val value = entry.values.firstOrNull()?.coerceAtLeast(0f) ?: 0f
            val isSelected = index == selectedIndex
            val barColor = seriesColors[index % seriesColors.size]
            val interactionSource = remember(entry.id) { MutableInteractionSource() }

            val rowModifier = if (onSelectEntry != null) {
                Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 36.dp)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClick = { onSelectEntry(index) },
                    )
            } else {
                Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 32.dp)
            }

            Row(
                modifier = rowModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PersonaText(
                    text = entry.label,
                    style = if (isSelected) typography.label else typography.caption,
                    color = if (isSelected) colors.onDark else colors.onDarkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(76.dp),
                )

                Spacer(
                    modifier = Modifier
                        .weight(1f)
                        .height(16.dp)
                        .drawWithCache {
                            val skew = 5.dp.toPx().coerceAtMost(size.width * 0.2f)
                            val trackPath = Path().apply {
                                moveTo(skew, 0f)
                                lineTo(size.width, 0f)
                                lineTo(size.width - skew, size.height)
                                lineTo(0f, size.height)
                                close()
                            }
                            val fillPath = Path()
                            val stroke = Stroke(width = 1.75.dp.toPx(), join = StrokeJoin.Miter)
                            val trackColor = colors.canvasElevated
                            val borderColor = if (isSelected) colors.onDark else colors.ink

                            onDrawBehind {
                                drawPath(path = trackPath, color = trackColor)
                                val frac = ((value / maxValue).coerceIn(0f, 1f)) * revealProvider().coerceIn(0f, 1f)
                                val right = (size.width * frac).coerceIn(0f, size.width)
                                if (right > 1f) {
                                    fillPath.rewind()
                                    fillPath.moveTo(skew.coerceAtMost(right), 0f)
                                    fillPath.lineTo(right, 0f)
                                    fillPath.lineTo((right - skew).coerceAtLeast(0f), size.height)
                                    fillPath.lineTo(0f, size.height)
                                    fillPath.close()
                                    drawPath(path = fillPath, color = barColor)
                                    drawPath(path = fillPath, color = borderColor, style = stroke)
                                }
                            }
                        },
                )

                PersonaText(
                    text = entry.tooltipLabel ?: valueFormatter(value),
                    style = typography.caption,
                    color = if (isSelected) colors.accentSecondary else colors.onDark,
                    tabularNumbers = true,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier.width(56.dp),
                )
            }
        }
    }
}
