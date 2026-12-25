package be.kichi.personaui.components.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.control.PersonaActionPlate
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * High-contrast color presets for [PersonaNumberStepper].
 */
@Immutable
public enum class PersonaNumberStepperStyle {
    /**
     * Dark minus plate, crisp paper value readout, and `accentPrimary` plus plate framed for dark
     * sheets and obsidian cards.
     */
    DarkSurface,

    /**
     * Dark minus/plus plates flanking a vivid `accentSecondary` value readout framed with ink
     * outlines for light paper cards.
     */
    AccentHighlight,

    /**
     * Dark minus/plus plates flanking a crisp paper value readout with light borders.
     */
    PaperNeutral,
}

/**
 * Computes the next stepped integer value using overflow-safe [Long] arithmetic, clamped within
 * `[minValue, maxValue]`.
 */
public fun stepNumberValue(
    current: Int,
    deltaSteps: Int,
    minValue: Int = 0,
    maxValue: Int = Int.MAX_VALUE,
    step: Int = 1,
): Int {
    val safeMin = minOf(minValue, maxValue)
    val safeMax = maxOf(minValue, maxValue)
    val safeStep = step.coerceAtLeast(1)
    val candidate = current.toLong() + (deltaSteps.toLong() * safeStep.toLong())
    return candidate.coerceIn(safeMin.toLong(), safeMax.toLong()).toInt()
}

/**
 * Tactile Persona slanted numeric stepper pairing compact `-` and `+` [PersonaActionPlate]s
 * around a slanted tabular value readout plate.
 *
 * When [onValueClick] is provided, the center readout plate becomes an interactive button (for
 * example, to launch a direct numeric entry dialog) and may display a subtle [valueTrailingIcon].
 * Decrement and increment glyphs are drawn directly with Foundation graphics so no Material Icon
 * dependency is required.
 */
@Composable
public fun PersonaNumberStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minValue: Int = 0,
    maxValue: Int = Int.MAX_VALUE,
    step: Int = 1,
    enabled: Boolean = true,
    style: PersonaNumberStepperStyle = PersonaNumberStepperStyle.DarkSurface,
    valueFormatter: (Int) -> String = Int::toString,
    onValueClick: (() -> Unit)? = null,
    valueTrailingIcon: (@Composable () -> Unit)? = null,
    decrementContentDescription: String = "Decrease",
    incrementContentDescription: String = "Increase",
    valueContentDescription: String? = null,
    plateSize: Dp = 36.dp,
    minValueWidth: Dp = 56.dp,
    spacing: Dp = 6.dp,
) {
    val colors = PersonaTheme.colors
    val feedback = PersonaTheme.feedback
    val palette = resolveStepperPalette(style)

    val safeMin = minOf(minValue, maxValue)
    val safeMax = maxOf(minValue, maxValue)
    val canDecrement = enabled && (value > safeMin)
    val canIncrement = enabled && (value < safeMax)
    val formattedValue = valueFormatter(value)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        PersonaActionPlate(
            onClick = {
                val next = stepNumberValue(
                    current = value,
                    deltaSteps = -1,
                    minValue = safeMin,
                    maxValue = safeMax,
                    step = step,
                )
                if (next != value) {
                    feedback.trigger(PersonaFeedbackEvent.Select)
                    onValueChange(next)
                }
            },
            contentDescription = decrementContentDescription,
            enabled = canDecrement,
            backgroundColor = palette.decrementBg,
            contentColor = palette.decrementFg,
            borderColor = palette.borderColor,
            minSize = plateSize,
        ) {
            StepperSymbolGlyph(
                isPlus = false,
                color = if (canDecrement) palette.decrementFg else colors.onDarkMuted,
            )
        }

        StepperValuePlate(
            formattedValue = formattedValue,
            enabled = enabled,
            palette = palette,
            minWidth = minValueWidth,
            minHeight = plateSize,
            contentDescription = valueContentDescription,
            onClick = onValueClick?.let { action ->
                {
                    feedback.trigger(PersonaFeedbackEvent.Select)
                    action()
                }
            },
            trailingIcon = valueTrailingIcon,
        )

        PersonaActionPlate(
            onClick = {
                val next = stepNumberValue(
                    current = value,
                    deltaSteps = 1,
                    minValue = safeMin,
                    maxValue = safeMax,
                    step = step,
                )
                if (next != value) {
                    feedback.trigger(PersonaFeedbackEvent.Select)
                    onValueChange(next)
                }
            },
            contentDescription = incrementContentDescription,
            enabled = canIncrement,
            backgroundColor = palette.incrementBg,
            contentColor = palette.incrementFg,
            borderColor = palette.borderColor,
            minSize = plateSize,
        ) {
            StepperSymbolGlyph(
                isPlus = true,
                color = if (canIncrement) palette.incrementFg else colors.onDarkMuted,
            )
        }
    }
}

@Composable
private fun StepperValuePlate(
    formattedValue: String,
    enabled: Boolean,
    palette: StepperPalette,
    minWidth: Dp,
    minHeight: Dp,
    contentDescription: String?,
    onClick: (() -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
) {
    val colors = PersonaTheme.colors
    val shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon)
    val bgColor = if (enabled) palette.valueBg else colors.canvasElevated
    val fgColor = if (enabled) palette.valueFg else colors.onDarkMuted
    val borderColor = if (enabled) palette.borderColor else colors.onDarkMuted.copy(alpha = 0.5f)
    val borderStyle = PersonaBorderStyle.Uniform(
        width = palette.valueBorderWidth,
        color = borderColor,
    )
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }
    val plateModifier = Modifier
        .defaultMinSize(minWidth = minWidth, minHeight = minHeight)
        .then(semanticsModifier)
    val padding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)

    val plateContent: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PersonaText(
                text = formattedValue,
                style = PersonaTheme.typography.title,
                color = fgColor,
                tabularNumbers = true,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            if (trailingIcon != null) {
                trailingIcon()
            }
        }
    }

    if (onClick != null) {
        PersonaSurface(
            onClick = onClick,
            modifier = plateModifier,
            enabled = enabled,
            shape = shape,
            backgroundColor = bgColor,
            contentColor = fgColor,
            borderStyle = borderStyle,
            shadow = PersonaShadowSpec.None,
            contentPadding = padding,
            applySafeInsets = false,
            contentAlignment = Alignment.Center,
            role = Role.Button,
            content = plateContent,
        )
    } else {
        PersonaSurface(
            modifier = plateModifier,
            shape = shape,
            backgroundColor = bgColor,
            contentColor = fgColor,
            borderStyle = borderStyle,
            shadow = PersonaShadowSpec.None,
            contentPadding = padding,
            applySafeInsets = false,
            contentAlignment = Alignment.Center,
            content = plateContent,
        )
    }
}

@Composable
private fun StepperSymbolGlyph(
    isPlus: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .size(16.dp)
            .drawWithCache {
                val strokeWidth = 2.25.dp.toPx()
                val inset = 2.5.dp.toPx()
                val cy = size.height / 2f
                val cx = size.width / 2f
                onDrawBehind {
                    drawLine(
                        color = color,
                        start = Offset(inset, cy),
                        end = Offset(size.width - inset, cy),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Square,
                    )
                    if (isPlus) {
                        drawLine(
                            color = color,
                            start = Offset(cx, inset),
                            end = Offset(cx, size.height - inset),
                            strokeWidth = strokeWidth,
                            cap = StrokeCap.Square,
                        )
                    }
                }
            },
    )
}

private data class StepperPalette(
    val decrementBg: Color,
    val decrementFg: Color,
    val incrementBg: Color,
    val incrementFg: Color,
    val valueBg: Color,
    val valueFg: Color,
    val borderColor: Color,
    val valueBorderWidth: Dp,
)

@Composable
private fun resolveStepperPalette(style: PersonaNumberStepperStyle): StepperPalette {
    val colors = PersonaTheme.colors
    val borders = PersonaTheme.borders
    return when (style) {
        PersonaNumberStepperStyle.DarkSurface -> StepperPalette(
            decrementBg = colors.surfaceDark,
            decrementFg = colors.onDark,
            incrementBg = colors.accentPrimary,
            incrementFg = colors.onAccentPrimary,
            valueBg = colors.surfacePaper,
            valueFg = colors.ink,
            borderColor = colors.borderOnDark,
            valueBorderWidth = borders.standard,
        )

        PersonaNumberStepperStyle.AccentHighlight -> StepperPalette(
            decrementBg = colors.surfaceDark,
            decrementFg = colors.onDark,
            incrementBg = colors.surfaceDark,
            incrementFg = colors.onDark,
            valueBg = colors.accentSecondary,
            valueFg = colors.onAccentSecondary,
            borderColor = colors.borderOnLight,
            valueBorderWidth = borders.thin,
        )

        PersonaNumberStepperStyle.PaperNeutral -> StepperPalette(
            decrementBg = colors.surfaceDark,
            decrementFg = colors.onDark,
            incrementBg = colors.surfaceDark,
            incrementFg = colors.onDark,
            valueBg = colors.surfacePaper,
            valueFg = colors.ink,
            borderColor = colors.borderOnDark,
            valueBorderWidth = borders.thin,
        )
    }
}
