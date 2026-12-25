package be.kichi.personaui.charts.gauge

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Skewed high-contrast Persona progress gauge (Ref Screen 3: full-width budget bar and inline
 * category progress gauges).
 *
 * Values strictly greater than `1f` trigger the **overflow / danger state** (shifting fill to
 * [overflowColor] at 100% width with a bold diagonal end notch and `"Over limit"` semantics).
 */
@Composable
public fun PersonaProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    skewX: Dp = 5.dp,
    fillColor: Color = PersonaTheme.colors.accentPrimary,
    overflowColor: Color = PersonaTheme.colors.danger,
    trackColor: Color = PersonaTheme.colors.onPaperMuted.copy(alpha = 0.22f),
    borderColor: Color = Color.Transparent,
    animate: Boolean = true,
) {
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val state = computeProgressBarState(progress)

    val animatedFill: State<Float> = animateFloatAsState(
        targetValue = state.visualFraction,
        animationSpec = if (!animate || reducedMotion) {
            motion.fastTween(0)
        } else {
            motion.fastTween(motion.chartDrawDurationMs)
        },
        label = "PersonaProgressFill",
    )

    val activeColor = if (state.isOverflow) overflowColor else fillColor

    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = state.visualFraction,
                    range = 0f..1f,
                )
                if (state.isOverflow) {
                    stateDescription = "Over limit (${state.percentRounded}%)"
                }
            }
            .drawWithCache {
                val w = size.width
                val h = size.height
                val skew = skewX.toPx().coerceAtMost(w * 0.25f)

                val trackPath = Path().apply {
                    moveTo(skew, 0f)
                    lineTo(w, 0f)
                    lineTo(w - skew, h)
                    lineTo(0f, h)
                    close()
                }
                val fillPath = Path()
                val borderStroke = if (borderColor.alpha > 0f) {
                    Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Miter)
                } else {
                    null
                }

                onDrawBehind {
                    drawPath(path = trackPath, color = trackColor)

                    val fraction = animatedFill.value.coerceIn(0f, 1f)
                    if (fraction > 0f) {
                        val fillRight = (w * fraction).coerceIn(0f, w)
                        fillPath.rewind()
                        fillPath.moveTo(skew.coerceAtMost(fillRight), 0f)
                        fillPath.lineTo(fillRight, 0f)
                        fillPath.lineTo((fillRight - skew).coerceAtLeast(0f), h)
                        fillPath.lineTo(0f, h)
                        fillPath.close()
                        drawPath(path = fillPath, color = activeColor)
                    }

                    borderStroke?.let { stroke ->
                        drawPath(path = trackPath, color = borderColor, style = stroke)
                    }
                }
            },
    )
}

/**
 * Full-width skewed hero progress gauge paired with leading spent readout and trailing bold
 * percentage readout (Ref Screen 3: `"$3,120.20 spent"` / `"104%"`).
 */
@Composable
public fun PersonaProgressBarWithSummary(
    progress: Float,
    leadingSummary: String,
    trailingSummary: String,
    modifier: Modifier = Modifier,
    barHeight: Dp = 14.dp,
    fillColor: Color = PersonaTheme.colors.accentPrimary,
    overflowColor: Color = PersonaTheme.colors.danger,
    trackColor: Color = PersonaTheme.colors.canvasElevated,
    leadingColor: Color = PersonaTheme.colors.onDark,
    trailingColor: Color = Color.Unspecified,
) {
    val colors = PersonaTheme.colors
    val state = computeProgressBarState(progress)
    val resolvedTrailingColor = when {
        trailingColor != Color.Unspecified -> trailingColor
        state.isOverflow -> overflowColor
        else -> colors.onDark
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PersonaProgressBar(
            progress = progress,
            height = barHeight,
            skewX = 6.dp,
            fillColor = fillColor,
            overflowColor = overflowColor,
            trackColor = trackColor,
            borderColor = colors.ink,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PersonaText(
                text = leadingSummary,
                style = PersonaTheme.typography.body,
                color = leadingColor,
                tabularNumbers = true,
            )
            PersonaText(
                text = trailingSummary,
                style = PersonaTheme.typography.title,
                color = resolvedTrailingColor,
                tabularNumbers = true,
            )
        }
    }
}

internal data class ProgressBarState(
    val visualFraction: Float,
    val isOverflow: Boolean,
    val percentRounded: Int,
)

internal fun computeProgressBarState(progress: Float): ProgressBarState {
    if (!progress.isFinite() || progress <= 0f) {
        return ProgressBarState(visualFraction = 0f, isOverflow = false, percentRounded = 0)
    }
    val isOverflow = progress > 1f
    val visual = progress.coerceIn(0f, 1f)
    val percent = kotlin.math.round(progress * 100f).toInt()
    return ProgressBarState(
        visualFraction = visual,
        isOverflow = isOverflow,
        percentRounded = percent,
    )
}
