package be.kichi.personaui.charts.line

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.NotchEdge
import be.kichi.personaui.core.shape.NotchedRibbonShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Data point displayed inside [PersonaLineChart].
 */
@Immutable
public data class PersonaLinePoint(
    public val value: Float,
    public val axisLabel: String = "",
    public val tooltipLabel: String? = null,
)

/**
 * Floating notched comic callout tag displaying the selected data value (Ref Screen 2 `"$142.30"`).
 */
@Composable
public fun PersonaChartTooltip(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    PersonaSurface(
        modifier = modifier,
        shape = NotchedRibbonShape(
            notchEdge = NotchEdge.Bottom,
            notchWidth = 10.dp,
            notchHeight = 6.dp,
        ),
        backgroundColor = colors.surfacePaper,
        contentColor = colors.ink,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.thin,
            color = colors.borderOnLight,
        ),
        shadow = PersonaShadowSpec.Subtle,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
    ) {
        PersonaText(
            text = text,
            style = PersonaTheme.typography.title,
            tabularNumbers = true,
            maxLines = 1,
        )
    }
}

/**
 * Interactive Persona line chart (Ref Screen 2 *Spending*):
 * - Dark canvas with subtle vertical gridlines and crisp Y/X tabular axis ticks
 * - Razor-sharp mitered white polyline + translucent dark area wash underneath
 * - Bold `accentPrimary` circular point markers with highlighted active ring
 * - Tap & horizontal drag scrubbing updating [selectedIndex] and floating [PersonaChartTooltip]
 */
@Composable
public fun PersonaLineChart(
    points: ImmutableList<PersonaLinePoint>,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onSelectPoint: ((Int) -> Unit)? = null,
    chartHeight: Dp = 216.dp,
    yTickCount: Int = 4,
    minY: Float? = null,
    maxY: Float? = null,
    yAxisLabelFormatter: (Float) -> String = { "$${it.roundToInt()}" },
    tooltipFormatter: (PersonaLinePoint) -> String = { it.tooltipLabel ?: yAxisLabelFormatter(it.value) },
    lineColor: Color = PersonaTheme.colors.onDark,
    nodeColor: Color = PersonaTheme.colors.accentPrimary,
    gridColor: Color = PersonaTheme.colors.onDark.copy(alpha = 0.14f),
    animate: Boolean = true,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion

    val values = remember(points) { points.map { it.value } }
    val bounds = remember(values, minY, maxY) { computeLineYBounds(values, minY, maxY) }
    val yTicks = remember(bounds, yTickCount) { computeYAxisTicks(bounds.min, bounds.max, yTickCount) }
    val xLabels = remember(points) { points.filter { it.axisLabel.isNotBlank() }.map { it.axisLabel } }

    val latestOnSelect by rememberUpdatedState(onSelectPoint)

    val reveal = remember(points, animate, reducedMotion) {
        Animatable(if (animate && !reducedMotion) 0f else 1f)
    }
    if (animate && !reducedMotion) {
        LaunchedEffect(points) {
            reveal.snapTo(0f)
            reveal.animateTo(1f, animationSpec = motion.fastTween(motion.chartDrawDurationMs))
        }
    }

    val topTooltipSpace = 44.dp
    val bottomAxisSpace = 24.dp
    val activeIndex = selectedIndex?.takeIf { it in points.indices }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
        ) {
            // Left Y-axis ticks aligned with the plot region
            Column(
                modifier = Modifier
                    .width(44.dp)
                    .fillMaxHeight()
                    .padding(top = topTooltipSpace, bottom = 6.dp),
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

            // Single-pass custom Layout anchoring the floating tooltip directly to measured plot bounds
            Layout(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 8.dp),
                content = {
                    Spacer(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(values, latestOnSelect) {
                                if (latestOnSelect == null || values.isEmpty()) return@pointerInput
                                val padH = 10.dp.toPx()
                                detectTapGestures { offset ->
                                    val idx = resolveNearestIndexForTouchX(
                                        touchX = offset.x,
                                        plotLeft = padH,
                                        plotWidth = (size.width - padH * 2f).coerceAtLeast(1f),
                                        count = values.size,
                                    )
                                    if (idx != null) latestOnSelect?.invoke(idx)
                                }
                            }
                            .pointerInput(values, latestOnSelect) {
                                if (latestOnSelect == null || values.isEmpty()) return@pointerInput
                                val padH = 10.dp.toPx()
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    val idx = resolveNearestIndexForTouchX(
                                        touchX = change.position.x,
                                        plotLeft = padH,
                                        plotWidth = (size.width - padH * 2f).coerceAtLeast(1f),
                                        count = values.size,
                                    )
                                    if (idx != null) latestOnSelect?.invoke(idx)
                                }
                            }
                            .drawWithCache {
                                val w = size.width
                                val h = size.height
                                val padH = 10.dp.toPx()
                                val padV = 10.dp.toPx()
                                val gridColumns = maxOf(xLabels.size, 4)
                                val gridStrokePx = 1.dp.toPx()
                                val baselineColor = gridColor.copy(alpha = 0.25f)
                                val projectedPoints = projectLinePoints(
                                    values = values,
                                    plotLeft = padH,
                                    plotTop = padV,
                                    plotWidth = (w - padH * 2f).coerceAtLeast(1f),
                                    plotHeight = (h - padV * 2f).coerceAtLeast(1f),
                                    minY = bounds.min,
                                    maxY = bounds.max,
                                )

                                val linePath = if (projectedPoints.size >= 2) {
                                    Path().apply {
                                        moveTo(projectedPoints[0].x, projectedPoints[0].y)
                                        for (i in 1 until projectedPoints.size) {
                                            lineTo(projectedPoints[i].x, projectedPoints[i].y)
                                        }
                                    }
                                } else {
                                    null
                                }
                                val areaPath = if (projectedPoints.size >= 2) {
                                    Path().apply {
                                        moveTo(projectedPoints[0].x, h)
                                        lineTo(projectedPoints[0].x, projectedPoints[0].y)
                                        for (i in 1 until projectedPoints.size) {
                                            lineTo(projectedPoints[i].x, projectedPoints[i].y)
                                        }
                                        lineTo(projectedPoints[projectedPoints.lastIndex].x, h)
                                        close()
                                    }
                                } else {
                                    null
                                }
                                val areaBrush = Brush.verticalGradient(
                                    colors = listOf(
                                        lineColor.copy(alpha = 0.20f),
                                        Color.Transparent,
                                    ),
                                )
                                val lineStroke = Stroke(
                                    width = 2.6.dp.toPx(),
                                    cap = StrokeCap.Square,
                                    join = StrokeJoin.Miter,
                                )
                                val normalRadius = 5.dp.toPx()
                                val normalBorderRadius = normalRadius + 1.dp.toPx()
                                val selectedRadius = 7.dp.toPx()
                                val selectedOuterRadius = selectedRadius + 2.dp.toPx()
                                val activeRingStroke = Stroke(width = 1.5.dp.toPx())

                                onDrawBehind {
                                    for (col in 0 until gridColumns) {
                                        val frac = if (gridColumns == 1) 0.5f else col.toFloat() / (gridColumns - 1)
                                        val gx = padH + (w - padH * 2f) * frac
                                        drawLine(
                                            color = gridColor,
                                            start = Offset(gx, 0f),
                                            end = Offset(gx, h),
                                            strokeWidth = gridStrokePx,
                                        )
                                    }

                                    drawLine(
                                        color = baselineColor,
                                        start = Offset(0f, h - 1f),
                                        end = Offset(w, h - 1f),
                                        strokeWidth = gridStrokePx,
                                    )

                                    if (projectedPoints.isEmpty()) return@onDrawBehind

                                    val clipRight = w * reveal.value.coerceIn(0f, 1f)
                                    clipRect(right = clipRight) {
                                        if (areaPath != null && linePath != null) {
                                            drawPath(path = areaPath, brush = areaBrush)
                                            drawPath(path = linePath, color = lineColor, style = lineStroke)
                                        }

                                        for (i in projectedPoints.indices) {
                                            val pt = projectedPoints[i]
                                            if (i == selectedIndex) {
                                                drawCircle(color = colors.ink, radius = selectedOuterRadius, center = pt)
                                                drawCircle(color = nodeColor, radius = selectedRadius, center = pt)
                                                drawCircle(
                                                    color = colors.onDark,
                                                    radius = selectedRadius,
                                                    center = pt,
                                                    style = activeRingStroke,
                                                )
                                            } else {
                                                drawCircle(color = colors.ink, radius = normalBorderRadius, center = pt)
                                                drawCircle(color = nodeColor, radius = normalRadius, center = pt)
                                            }
                                        }
                                    }
                                }
                            },
                    )

                    if (activeIndex != null) {
                        PersonaChartTooltip(
                            text = tooltipFormatter(points[activeIndex]),
                        )
                    }
                },
            ) { measurables, constraints ->
                val containerW = constraints.maxWidth
                val containerH = constraints.maxHeight
                val topSpacePx = topTooltipSpace.roundToPx()
                val plotH = (containerH - topSpacePx).coerceAtLeast(0)

                val plotPlaceable = measurables[0].measure(
                    Constraints.fixed(width = containerW, height = plotH),
                )
                val tooltipPlaceable = measurables.getOrNull(1)?.measure(
                    constraints.copy(minWidth = 0, minHeight = 0),
                )

                layout(containerW, containerH) {
                    plotPlaceable.placeRelative(x = 0, y = topSpacePx)

                    if (tooltipPlaceable != null && activeIndex != null && values.isNotEmpty() && plotH > 0) {
                        val padH = 10.dp.toPx()
                        val padV = 10.dp.toPx()
                        val plotW = (containerW - padH * 2f).coerceAtLeast(1f)
                        val usableH = (plotH - padV * 2f).coerceAtLeast(1f)
                        val spanY = (bounds.max - bounds.min).takeIf { it > 0f } ?: 1f

                        val anchorX = if (values.size == 1) {
                            padH + plotW / 2f
                        } else {
                            padH + activeIndex * (plotW / (values.size - 1))
                        }
                        val normY = ((values[activeIndex] - bounds.min) / spanY).coerceIn(0f, 1f)
                        val anchorY = padV + usableH * (1f - normY)

                        val gapPx = 10.dp.toPx()
                        val desiredX = (anchorX - tooltipPlaceable.width / 2f)
                            .coerceIn(0f, (containerW - tooltipPlaceable.width).coerceAtLeast(0).toFloat())
                        val desiredY = (topTooltipSpace.toPx() + anchorY - tooltipPlaceable.height - gapPx)
                            .coerceAtLeast(0f)

                        tooltipPlaceable.placeRelative(
                            x = desiredX.roundToInt(),
                            y = desiredY.roundToInt(),
                        )
                    }
                }
            }
        }

        // Bottom X-axis labels
        if (xLabels.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bottomAxisSpace)
                    .padding(start = 52.dp, end = 8.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                xLabels.forEach { label ->
                    PersonaText(
                        text = label,
                        style = typography.caption,
                        color = colors.onDarkMuted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private fun resolveNearestIndexForTouchX(
    touchX: Float,
    plotLeft: Float,
    plotWidth: Float,
    count: Int,
): Int? {
    if (count <= 0) return null
    if (count == 1) return 0
    val normalized = ((touchX - plotLeft) / plotWidth).coerceIn(0f, 1f)
    return (normalized * (count - 1)).roundToInt().coerceIn(0, count - 1)
}

internal data class LineYBounds(
    val min: Float,
    val max: Float,
)

internal fun computeLineYBounds(
    values: List<Float>,
    explicitMin: Float? = null,
    explicitMax: Float? = null,
): LineYBounds {
    val finite = values.filter { it.isFinite() }
    if (finite.isEmpty()) {
        val lo = explicitMin ?: 0f
        val hi = explicitMax?.takeIf { it > lo } ?: (lo + 100f)
        return LineYBounds(lo, hi)
    }

    val rawMin = explicitMin ?: minOf(0f, finite.min())
    val rawMax = explicitMax ?: finite.max()
    if (rawMax <= rawMin) {
        val pad = maxOf(abs(rawMin) * 0.25f, 10f)
        return LineYBounds(rawMin - pad, rawMin + pad)
    }

    val headroom = if (explicitMax != null) 0f else (rawMax - rawMin) * 0.12f
    return LineYBounds(
        min = floor(rawMin),
        max = ceil(rawMax + headroom),
    )
}

internal fun computeYAxisTicks(minY: Float, maxY: Float, count: Int): List<Float> {
    val safeCount = count.coerceAtLeast(2)
    val span = (maxY - minY).coerceAtLeast(0f)
    return List(safeCount) { index ->
        // Top-to-bottom descending ticks for Column rendering
        maxY - (span * index / (safeCount - 1))
    }
}

internal fun projectLinePoints(
    values: List<Float>,
    plotLeft: Float,
    plotTop: Float,
    plotWidth: Float,
    plotHeight: Float,
    minY: Float,
    maxY: Float,
): List<Offset> {
    if (values.isEmpty() || plotWidth <= 0f || plotHeight <= 0f) return emptyList()
    val spanY = (maxY - minY).takeIf { it > 0f } ?: 1f

    if (values.size == 1) {
        val norm = ((values.first() - minY) / spanY).coerceIn(0f, 1f)
        return listOf(
            Offset(
                x = plotLeft + plotWidth / 2f,
                y = plotTop + plotHeight * (1f - norm),
            ),
        )
    }

    val stepX = plotWidth / (values.size - 1)
    return values.mapIndexed { index, raw ->
        val x = plotLeft + index * stepX
        val norm = ((raw - minY) / spanY).coerceIn(0f, 1f)
        val y = plotTop + plotHeight * (1f - norm)
        Offset(x = x, y = y)
    }
}

internal fun findNearestLinePointIndex(
    touchX: Float,
    points: List<Offset>,
): Int? {
    if (points.isEmpty()) return null
    var bestIndex = 0
    var bestDist = abs(points[0].x - touchX)
    for (i in 1 until points.size) {
        val d = abs(points[i].x - touchX)
        if (d < bestDist) {
            bestDist = d
            bestIndex = i
        }
    }
    return bestIndex
}
