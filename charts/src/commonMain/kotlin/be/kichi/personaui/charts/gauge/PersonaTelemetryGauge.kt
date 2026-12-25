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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.theme.PersonaTheme

/** Default P5R electric cyan primary telemetry accent (`HP`). */
public val PersonaTelemetryCyan: Color = Color(0xFF38F2D6)

/** Default P5R hot magenta secondary telemetry accent (`SP`). */
public val PersonaTelemetryMagenta: Color = Color(0xFFFF4DA6)

/**
 * Splits a non-negative integer into `(leadingZeros, activeDigits)` padded to [minDigits]
 * (e.g., `68` with `minDigits = 3` -> `"0"` to `"68"`, `0` -> `"00"` to `"0"`).
 */
internal fun splitLeadingZeroDigits(
    value: Int,
    minDigits: Int = 3,
): Pair<String, String> {
    val clamped = value.coerceAtLeast(0)
    val digits = clamped.toString()
    val zeroCount = (minDigits - digits.length).coerceAtLeast(0)
    return "0".repeat(zeroCount) to digits
}

/**
 * Persona 5 RPG / HUD telemetry gauge (`HP 068 / 593`, `SP 030 / 359`) featuring slanted neon
 * typography, dimmed leading-zero ghost digits, and a razor-thin skewed parallelogram bar.
 */
@Composable
public fun PersonaTelemetryGauge(
    label: String,
    current: Int,
    maximum: Int,
    modifier: Modifier = Modifier,
    accentColor: Color = PersonaTelemetryCyan,
    trackColor: Color = PersonaTheme.colors.onDark.copy(alpha = 0.18f),
    minDigits: Int = 3,
    showMaximum: Boolean = true,
    barHeight: Dp = 6.dp,
    skewX: Dp = 5.dp,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val reducedMotion = PersonaTheme.reducedMotion
    val safeMax = maximum.coerceAtLeast(1)
    val targetFraction = (current.toFloat() / safeMax.toFloat()).coerceIn(0f, 1f)
    val animatedFraction: State<Float> = animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (reducedMotion) {
            PersonaTheme.motion.fastTween(0)
        } else {
            PersonaTheme.motion.fastTween(320)
        },
        label = "PersonaTelemetryFill",
    )
    val (ghostZeros, activeDigits) = splitLeadingZeroDigits(current, minDigits)
    val metricItalicStyle = typography.metricCard.copy(
        fontWeight = FontWeight.Black,
        fontStyle = FontStyle.Italic,
    )

    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$label $current of $maximum"
        },
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            PersonaText(
                text = label.uppercase(),
                style = typography.caption.copy(
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                ),
                color = accentColor,
            )
            Row(verticalAlignment = Alignment.Bottom) {
                if (ghostZeros.isNotEmpty()) {
                    PersonaText(
                        text = ghostZeros,
                        style = metricItalicStyle,
                        color = colors.onDarkMuted.copy(alpha = 0.34f),
                        tabularNumbers = true,
                    )
                }
                PersonaText(
                    text = activeDigits,
                    style = metricItalicStyle,
                    color = accentColor,
                    tabularNumbers = true,
                )
            }
            if (showMaximum) {
                PersonaText(
                    text = "/$maximum",
                    style = typography.caption.copy(
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                    ),
                    color = accentColor.copy(alpha = 0.78f),
                    tabularNumbers = true,
                )
            }
        }

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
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

                    onDrawBehind {
                        drawPath(path = trackPath, color = trackColor)

                        val fraction = animatedFraction.value
                        if (fraction > 0.001f) {
                            val fillRight = (skew + (w - skew) * fraction).coerceIn(skew, w)
                            fillPath.rewind()
                            fillPath.moveTo(skew, 0f)
                            fillPath.lineTo(fillRight, 0f)
                            fillPath.lineTo((fillRight - skew).coerceAtLeast(0f), h)
                            fillPath.lineTo(0f, h)
                            fillPath.close()
                            drawPath(path = fillPath, color = accentColor)
                        }
                    }
                },
        )
    }
}

/**
 * Convenience side-by-side dual telemetry strip pairing a primary cyan gauge and secondary
 * magenta gauge (matching Persona 5's compact `HP / SP` party readout).
 */
@Composable
public fun PersonaDualTelemetryStrip(
    primaryLabel: String,
    primaryCurrent: Int,
    primaryMax: Int,
    secondaryLabel: String,
    secondaryCurrent: Int,
    secondaryMax: Int,
    modifier: Modifier = Modifier,
    primaryColor: Color = PersonaTelemetryCyan,
    secondaryColor: Color = PersonaTelemetryMagenta,
    showMaximum: Boolean = true,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        PersonaTelemetryGauge(
            label = primaryLabel,
            current = primaryCurrent,
            maximum = primaryMax,
            accentColor = primaryColor,
            showMaximum = showMaximum,
            modifier = Modifier.weight(1f),
        )
        PersonaTelemetryGauge(
            label = secondaryLabel,
            current = secondaryCurrent,
            maximum = secondaryMax,
            accentColor = secondaryColor,
            showMaximum = showMaximum,
            modifier = Modifier.weight(1f),
        )
    }
}
