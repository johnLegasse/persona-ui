package be.kichi.personaui.components.input

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.NotchEdge
import be.kichi.personaui.core.shape.NotchedRibbonShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlin.math.roundToInt

/**
 * Skewed Persona slider with a sharp diamond thumb, keyboard Left/Right arrow support for
 * Desktop accessibility, and an optional notched comic value callout badge.
 */
@Composable
public fun PersonaSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    showValueTooltip: Boolean = false,
    valueLabel: (Float) -> String = { "${(it * 100f).roundToInt()}%" },
) {
    val colors = PersonaTheme.colors
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestValue by rememberUpdatedState(value)
    var isDragging by remember { mutableStateOf(false) }

    val fraction = computeSliderFraction(value = value, range = valueRange)
    val stepDelta = if (steps > 0) {
        (valueRange.endInclusive - valueRange.start) / (steps + 1)
    } else {
        (valueRange.endInclusive - valueRange.start) * 0.05f
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showValueTooltip || isDragging) {
            PersonaSurface(
                shape = NotchedRibbonShape(notchEdge = NotchEdge.Bottom),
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
                    text = valueLabel(value.coerceIn(valueRange.start, valueRange.endInclusive)),
                    style = PersonaTheme.typography.label,
                    tabularNumbers = true,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .focusable(enabled = enabled)
                .onKeyEvent { event ->
                    if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                    when (event.key) {
                        Key.DirectionLeft -> {
                            latestOnValueChange(snapSliderValue(latestValue - stepDelta, valueRange, steps))
                            true
                        }

                        Key.DirectionRight -> {
                            latestOnValueChange(snapSliderValue(latestValue + stepDelta, valueRange, steps))
                            true
                        }

                        else -> false
                    }
                }
                .semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = value.coerceIn(valueRange.start, valueRange.endInclusive),
                        range = valueRange,
                        steps = steps,
                    )
                    if (enabled) {
                        setProgress { target ->
                            latestOnValueChange(snapSliderValue(target, valueRange, steps))
                            true
                        }
                    }
                }
                .pointerInput(enabled, valueRange, steps) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset ->
                        val next = pointerXToSliderValue(offset.x, size.width.toFloat(), valueRange, steps)
                        latestOnValueChange(next)
                    }
                }
                .pointerInput(enabled, valueRange, steps) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val next = pointerXToSliderValue(change.position.x, size.width.toFloat(), valueRange, steps)
                            latestOnValueChange(next)
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            val activeColor = if (enabled) colors.accentPrimary else colors.onDarkMuted
            val thumbFillColor = if (enabled) colors.surfacePaper else colors.onDarkMuted
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .padding(horizontal = 12.dp)
                    .drawWithCache {
                        val w = size.width
                        val cy = size.height / 2f
                        val trackH = 10.dp.toPx()
                        val halfTrack = trackH / 2f
                        val skew = 6.dp.toPx()
                        val shadowShift = 2.dp.toPx()
                        val trackBorderStroke = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Miter)
                        val thumbBorderStroke = Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Miter)
                        val dragRadius = 12.dp.toPx()
                        val idleRadius = 10.dp.toPx()

                        val trackPath = Path().apply {
                            moveTo(skew, cy - halfTrack)
                            lineTo(w, cy - halfTrack)
                            lineTo(w - skew, cy + halfTrack)
                            lineTo(0f, cy + halfTrack)
                            close()
                        }
                        val activePath = Path()
                        val diamond = Path()

                        onDrawBehind {
                            drawPath(path = trackPath, color = colors.canvasElevated)

                            val thumbX = (w * fraction).coerceIn(0f, w)
                            if (thumbX > 1f) {
                                activePath.rewind()
                                activePath.moveTo(skew.coerceAtMost(thumbX), cy - halfTrack)
                                activePath.lineTo(thumbX, cy - halfTrack)
                                activePath.lineTo((thumbX - skew).coerceAtLeast(0f), cy + halfTrack)
                                activePath.lineTo(0f, cy + halfTrack)
                                activePath.close()
                                drawPath(path = activePath, color = activeColor)
                            }

                            drawPath(
                                path = trackPath,
                                color = colors.borderOnDark,
                                style = trackBorderStroke,
                            )

                            val thumbR = if (isDragging) dragRadius else idleRadius
                            diamond.rewind()
                            diamond.moveTo(thumbX, cy - thumbR)
                            diamond.lineTo(thumbX + thumbR, cy)
                            diamond.lineTo(thumbX, cy + thumbR)
                            diamond.lineTo(thumbX - thumbR, cy)
                            diamond.close()

                            translate(left = shadowShift, top = shadowShift) {
                                drawPath(path = diamond, color = colors.shadowColor)
                            }
                            drawPath(path = diamond, color = thumbFillColor)
                            drawPath(path = diamond, color = colors.ink, style = thumbBorderStroke)
                        }
                    },
            )
        }
    }
}

internal fun computeSliderFraction(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
): Float {
    val span = range.endInclusive - range.start
    if (span <= 0f) return 0f
    return ((value - range.start) / span).coerceIn(0f, 1f)
}

internal fun snapSliderValue(
    rawValue: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
): Float {
    val clamped = rawValue.coerceIn(range.start, range.endInclusive)
    if (steps <= 0) return clamped
    val span = range.endInclusive - range.start
    if (span <= 0f) return range.start
    val intervals = steps + 1
    val stepIndex = (((clamped - range.start) / span) * intervals).roundToInt().coerceIn(0, intervals)
    return range.start + (span * stepIndex / intervals)
}

internal fun pointerXToSliderValue(
    pointerX: Float,
    widthPx: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
): Float {
    if (widthPx <= 0f) return range.start
    val fraction = (pointerX / widthPx).coerceIn(0f, 1f)
    val raw = range.start + (range.endInclusive - range.start) * fraction
    return snapSliderValue(raw, range, steps)
}
