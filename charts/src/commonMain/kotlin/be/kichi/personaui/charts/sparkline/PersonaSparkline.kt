package be.kichi.personaui.charts.sparkline

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList

/**
 * Sharp, intentionally angular jagged sparkline (Ref Screen 1 *Total Balance*) with a vertical
 * translucent wash fill and optional left-to-right animated trace reveal.
 *
 * Uses straight line segments with mitered corners (no soft Bezier curves) to match the crisp
 * Persona graphic language, with zero allocations inside the draw pass.
 */
@Composable
public fun PersonaSparkline(
    values: ImmutableList<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = PersonaTheme.colors.positive,
    fillAlpha: Float = 0.32f,
    strokeWidth: Dp = 2.5.dp,
    animate: Boolean = true,
) {
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val revealProgress = remember(values, animate, reducedMotion) {
        Animatable(if (animate && !reducedMotion) 0f else 1f)
    }

    if (animate && !reducedMotion) {
        LaunchedEffect(values) {
            revealProgress.snapTo(0f)
            revealProgress.animateTo(
                targetValue = 1f,
                animationSpec = motion.fastTween(motion.chartDrawDurationMs),
            )
        }
    }

    Spacer(
        modifier = modifier
            .size(width = 96.dp, height = 46.dp)
            .drawWithCache {
                val strokePx = strokeWidth.toPx()
                val pad = strokePx
                val points = computeSparklinePoints(
                    values = values,
                    width = size.width,
                    height = size.height,
                    padding = pad,
                )
                val linePath = Path()
                val fillPath = Path()
                if (points.size >= 2) {
                    linePath.moveTo(points.first().x, points.first().y)
                    fillPath.moveTo(points.first().x, size.height)
                    fillPath.lineTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        linePath.lineTo(points[i].x, points[i].y)
                        fillPath.lineTo(points[i].x, points[i].y)
                    }
                    fillPath.lineTo(points.last().x, size.height)
                    fillPath.close()
                }
                val strokeStyle = Stroke(
                    width = strokePx,
                    cap = StrokeCap.Square,
                    join = StrokeJoin.Miter,
                )
                val fillBrush = Brush.verticalGradient(
                    colors = listOf(
                        lineColor.copy(alpha = fillAlpha.coerceIn(0f, 1f)),
                        lineColor.copy(alpha = 0f),
                    ),
                )

                onDrawBehind {
                    if (points.isEmpty()) return@onDrawBehind
                    val clipRight = size.width * revealProgress.value.coerceIn(0f, 1f)
                    clipRect(right = clipRight) {
                        if (points.size == 1) {
                            drawCircle(
                                color = lineColor,
                                radius = strokePx,
                                center = points.first(),
                            )
                        } else {
                            drawPath(path = fillPath, brush = fillBrush)
                            drawPath(path = linePath, color = lineColor, style = strokeStyle)
                        }
                    }
                }
            },
    )
}

/**
 * Pure coordinate projection for [PersonaSparkline] supporting empty, single-point, flat,
 * and negative series cleanly.
 */
internal fun computeSparklinePoints(
    values: List<Float>,
    width: Float,
    height: Float,
    padding: Float = 0f,
): List<Offset> {
    if (values.isEmpty() || width <= 0f || height <= 0f) return emptyList()
    val usableW = (width - padding * 2f).coerceAtLeast(0f)
    val usableH = (height - padding * 2f).coerceAtLeast(0f)

    if (values.size == 1) {
        return listOf(Offset(width / 2f, height / 2f))
    }

    val minVal = values.min()
    val maxVal = values.max()
    val span = maxVal - minVal
    val stepX = usableW / (values.size - 1)

    return values.mapIndexed { index, raw ->
        val x = padding + index * stepX
        val normalizedY = if (span <= 0f) 0.5f else ((raw - minVal) / span).coerceIn(0f, 1f)
        val y = padding + usableH * (1f - normalizedY)
        Offset(x = x, y = y)
    }
}
