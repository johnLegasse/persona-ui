package be.kichi.personaui.charts.pie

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
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Slice entry displayed by [PersonaPieChart] and [PersonaChartLegend].
 */
@Immutable
public data class PersonaPieSlice(
    public val id: String,
    public val label: String,
    public val value: Float,
    public val color: Color = Color.Unspecified,
)

/**
 * Bold comic-ink outlined pie (or optional donut) chart (Ref Screen 2 *Top Categories*).
 *
 * Features vivid solid slices from `PersonaTheme.colors.chartSeries`, thick comic ink outer &
 * divider strokes, animated sweep reveal, and tap-to-select slice pop-out hit-testing.
 */
@Composable
public fun PersonaPieChart(
    slices: ImmutableList<PersonaPieSlice>,
    modifier: Modifier = Modifier,
    selectedSliceId: String? = null,
    onSelectSlice: ((PersonaPieSlice) -> Unit)? = null,
    diameter: Dp = 132.dp,
    holeRadiusFraction: Float = 0f,
    popOutDistance: Dp = 6.dp,
    borderWidth: Dp = 2.5.dp,
    borderColor: Color = PersonaTheme.colors.ink,
    holeColor: Color = PersonaTheme.colors.surfacePaper,
    animate: Boolean = true,
) {
    val colors = PersonaTheme.colors
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val segments = remember(slices) { computePieSegments(slices) }
    val latestOnSelect by rememberUpdatedState(onSelectSlice)

    val reveal = remember(slices, animate, reducedMotion) {
        Animatable(if (animate && !reducedMotion) 0f else 1f)
    }
    if (animate && !reducedMotion) {
        LaunchedEffect(slices) {
            reveal.snapTo(0f)
            reveal.animateTo(1f, animationSpec = motion.fastTween(motion.chartDrawDurationMs))
        }
    }

    val safeHole = holeRadiusFraction.coerceIn(0f, 0.7f)

    Spacer(
        modifier = modifier
            .size(diameter)
            .pointerInput(segments, safeHole, latestOnSelect) {
                if (latestOnSelect == null || segments.isEmpty()) return@pointerInput
                detectTapGestures { offset ->
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val popPx = popOutDistance.toPx()
                    val minSide = minOf(size.width, size.height).toFloat()
                    val outerRadius = (minSide / 2f - popPx - borderWidth.toPx()).coerceAtLeast(1f)
                    val innerRadius = outerRadius * safeHole
                    val hitIdx = findPieSliceAtPoint(
                        point = offset,
                        center = center,
                        outerRadius = outerRadius,
                        innerRadius = innerRadius,
                        segments = segments,
                    )
                    if (hitIdx != null) {
                        latestOnSelect?.invoke(segments[hitIdx].slice)
                    }
                }
            }
            .drawWithCache {
                if (segments.isEmpty()) {
                    return@drawWithCache onDrawBehind {}
                }

                val strokePx = borderWidth.toPx()
                val popPx = popOutDistance.toPx()
                val outerRadius = (size.minDimension / 2f - popPx - strokePx).coerceAtLeast(1f)
                val innerRadius = outerRadius * safeHole
                val center = Offset(size.width / 2f, size.height / 2f)
                val arcTopLeft = Offset(center.x - outerRadius, center.y - outerRadius)
                val arcSize = Size(outerRadius * 2f, outerRadius * 2f)
                val borderStroke = Stroke(width = strokePx)
                val cachedSlices = List(segments.size) { index ->
                    val segment = segments[index]
                    val sliceColor = segment.slice.color.takeOrElse {
                        colors.chartSeries[index % colors.chartSeries.size]
                    }
                    val isSelected = segment.slice.id == selectedSliceId
                    val midAngleRad = (segment.startAngle + segment.sweepAngle / 2f) * (PI / 180.0)
                    CachedPieSliceDraw(
                        color = sliceColor,
                        startAngle = segment.startAngle,
                        sweepAngle = segment.sweepAngle,
                        dx = if (isSelected) (cos(midAngleRad) * popPx).toFloat() else 0f,
                        dy = if (isSelected) (sin(midAngleRad) * popPx).toFloat() else 0f,
                    )
                }

                onDrawBehind {
                    val revealScale = reveal.value.coerceIn(0f, 1f)
                    for (i in cachedSlices.indices) {
                        val slice = cachedSlices[i]
                        val sweep = slice.sweepAngle * revealScale
                        translate(left = slice.dx, top = slice.dy) {
                            drawArc(
                                color = slice.color,
                                startAngle = slice.startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = arcTopLeft,
                                size = arcSize,
                            )
                            drawArc(
                                color = borderColor,
                                startAngle = slice.startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = borderStroke,
                            )
                        }
                    }

                    if (innerRadius > 0f) {
                        drawCircle(color = holeColor, radius = innerRadius, center = center)
                        drawCircle(
                            color = borderColor,
                            radius = innerRadius,
                            center = center,
                            style = borderStroke,
                        )
                    }
                }
            },
    )
}

private class CachedPieSliceDraw(
    val color: Color,
    val startAngle: Float,
    val sweepAngle: Float,
    val dx: Float,
    val dy: Float,
)

/**
 * Paired category breakdown legend (Ref Screen 2 *Top Categories*): crisp colored circular dots,
 * bold category labels, and right-aligned tabular percentages synced with [PersonaPieChart].
 */
@Composable
public fun PersonaChartLegend(
    slices: ImmutableList<PersonaPieSlice>,
    modifier: Modifier = Modifier,
    selectedSliceId: String? = null,
    onSelectSlice: ((PersonaPieSlice) -> Unit)? = null,
    textColor: Color = PersonaTheme.colors.ink,
    percentageFormatter: (Int) -> String = { "$it%" },
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val segments = remember(slices) { computePieSegments(slices) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        segments.forEachIndexed { index, segment ->
            val dotColor = segment.slice.color.takeOrElse {
                colors.chartSeries[index % colors.chartSeries.size]
            }
            val isSelected = segment.slice.id == selectedSliceId
            val rowModifier = if (onSelectSlice != null) {
                val interactionSource = remember(segment.slice.id) { MutableInteractionSource() }
                Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 32.dp)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClick = { onSelectSlice(segment.slice) },
                    )
                    .padding(vertical = 2.dp)
            } else {
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            }

            Row(
                modifier = rowModifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(
                    modifier = Modifier
                        .size(if (isSelected) 12.dp else 10.dp)
                        .drawWithCache {
                            val stroke = Stroke(width = 1.dp.toPx())
                            onDrawBehind {
                                drawCircle(color = dotColor)
                                drawCircle(color = colors.ink, style = stroke)
                            }
                        },
                )

                Spacer(modifier = Modifier.width(8.dp))

                PersonaText(
                    text = segment.slice.label,
                    style = if (isSelected) typography.title else typography.body,
                    color = if (isSelected) colors.accentPrimary else textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(8.dp))

                PersonaText(
                    text = percentageFormatter(segment.percentage),
                    style = typography.label,
                    color = if (isSelected) colors.accentPrimary else textColor,
                    tabularNumbers = true,
                    maxLines = 1,
                )
            }
        }
    }
}

internal data class ComputedPieSegment(
    val slice: PersonaPieSlice,
    val startAngle: Float,
    val sweepAngle: Float,
    val fraction: Float,
    val percentage: Int,
)

/**
 * Pure sweep-angle normalization starting at `-90°` (12 o'clock) while safely filtering non-positive
 * or non-finite values.
 */
internal fun computePieSegments(slices: List<PersonaPieSlice>): List<ComputedPieSegment> {
    val valid = slices.filter { it.value.isFinite() && it.value > 0f }
    val total = valid.sumOf { it.value.toDouble() }
    if (valid.isEmpty() || total <= 0.0) return emptyList()

    var currentAngle = -90f
    return valid.map { slice ->
        val fraction = (slice.value.toDouble() / total).toFloat()
        val sweep = fraction * 360f
        val segment = ComputedPieSegment(
            slice = slice,
            startAngle = currentAngle,
            sweepAngle = sweep,
            fraction = fraction,
            percentage = (fraction * 100f).roundToInt(),
        )
        currentAngle += sweep
        segment
    }
}

/**
 * Pure polar hit-testing determining which slice in [segments] contains [point], respecting both
 * [innerRadius] (donut hole) and [outerRadius].
 */
internal fun findPieSliceAtPoint(
    point: Offset,
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    segments: List<ComputedPieSegment>,
): Int? {
    if (segments.isEmpty() || outerRadius <= 0f) return null
    val dx = point.x - center.x
    val dy = point.y - center.y
    val distance = hypot(dx, dy)
    if (distance < innerRadius || distance > outerRadius) return null

    // Convert atan2 (-180..180, 0 at 3 o'clock) into 0..360 starting from -90° (12 o'clock)
    val rawDegrees = (atan2(dy.toDouble(), dx.toDouble()) * (180.0 / PI)).toFloat()
    val angleFromTop = ((rawDegrees + 90f) % 360f + 360f) % 360f

    var accumulated = 0f
    for (i in segments.indices) {
        val next = accumulated + segments[i].sweepAngle
        if (angleFromTop >= accumulated && angleFromTop <= next) {
            return i
        }
        accumulated = next
    }
    return segments.lastIndex
}
