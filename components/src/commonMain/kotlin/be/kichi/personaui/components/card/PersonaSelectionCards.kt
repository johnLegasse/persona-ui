package be.kichi.personaui.components.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.chrome.PersonaTitleRibbon
import be.kichi.personaui.core.color.PersonaColors
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.motion.personaSelectionSlash
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.ParallelogramShape
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Tilted high-contrast header ribbon sized for modal bottom sheets and option drawers.
 */
@Composable
public fun PersonaSheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = PersonaTheme.colors.accentPrimary,
    contentColor: Color = PersonaTheme.colors.onAccentPrimary,
    rotationDegrees: Float = -2f,
) {
    PersonaTitleRibbon(
        title = title,
        rotationDegrees = rotationDegrees,
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.standard,
            color = PersonaTheme.colors.borderOnDark,
        ),
        textStyle = PersonaTheme.typography.title,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        modifier = modifier,
    )
}

/**
 * Slanted selectable option row for theme pickers, language pickers, and single-choice lists.
 *
 * When [isSelected] is `true`, flips to stark `surfacePaper` with a bold primary accent border,
 * optional animated [personaSelectionSlash] cursor behind the card, and a slanted checkmark badge.
 */
@Composable
public fun PersonaSelectableOptionCard(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showSelectionSlash: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val feedback = PersonaTheme.feedback
    val textColor = if (isSelected) colors.ink else colors.onDark

    PersonaCard(
        onClick = {
            feedback.trigger(if (isSelected) PersonaFeedbackEvent.Select else PersonaFeedbackEvent.Confirm)
            onClick()
        },
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (showSelectionSlash) {
                    Modifier.personaSelectionSlash(
                        active = isSelected,
                        overhang = 6.dp,
                    )
                } else {
                    Modifier
                },
            ),
        tone = if (isSelected) PersonaCardTone.Paper else PersonaCardTone.Dark,
        cutoutSpec = PersonaCutouts.RisingSubtle,
        borderStyle = if (isSelected) {
            PersonaBorderStyle.Uniform(width = PersonaTheme.borders.bold, color = colors.accentPrimary)
        } else {
            PersonaBorderStyle.Uniform(width = PersonaTheme.borders.thin, color = colors.borderOnDark)
        },
        shadow = if (isSelected) PersonaShadowSpec.Standard else PersonaShadowSpec.None,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PersonaText(
                text = title,
                style = PersonaTheme.typography.title,
                color = textColor,
                modifier = Modifier.weight(1f),
            )
            trailingContent?.invoke()
            if (isSelected) {
                PersonaSurface(
                    shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
                    backgroundColor = colors.accentPrimary,
                    contentColor = colors.onAccentPrimary,
                    borderStyle = PersonaBorderStyle.Uniform(
                        width = PersonaTheme.borders.thin,
                        color = colors.borderOnLight,
                    ),
                    shadow = PersonaShadowSpec.None,
                    contentPadding = PaddingValues(4.dp),
                    applySafeInsets = false,
                ) {
                    PersonaCheckmarkGlyph(
                        color = colors.onAccentPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

/**
 * Compact 3-chip slanted palette preview strip displaying a [PersonaColors] scheme's `canvas`,
 * `accentPrimary`, and `accentSecondary` swatches.
 */
@Composable
public fun PersonaPaletteSwatchStrip(
    paletteColors: PersonaColors,
    modifier: Modifier = Modifier,
    borderColor: Color = PersonaTheme.colors.borderOnLight,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PersonaPaletteSwatchChip(color = paletteColors.canvas, borderColor = borderColor)
        PersonaPaletteSwatchChip(color = paletteColors.accentPrimary, borderColor = borderColor)
        PersonaPaletteSwatchChip(color = paletteColors.accentSecondary, borderColor = borderColor)
    }
}

@Composable
private fun PersonaPaletteSwatchChip(color: Color, borderColor: Color) {
    PersonaSurface(
        modifier = Modifier.size(width = 18.dp, height = 22.dp),
        shape = ParallelogramShape(skewX = 4.dp),
        backgroundColor = color,
        contentColor = Color.Transparent,
        borderStyle = PersonaBorderStyle.Uniform(width = 1.5.dp, color = borderColor),
        shadow = PersonaShadowSpec.None,
        contentPadding = PaddingValues(0.dp),
        applySafeInsets = false,
    ) {}
}

@Composable
private fun PersonaCheckmarkGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val checkPath = Path().apply {
                moveTo(w * 0.16f, h * 0.52f)
                lineTo(w * 0.42f, h * 0.78f)
                lineTo(w * 0.86f, h * 0.24f)
            }
            val stroke = Stroke(
                width = (size.minDimension * 0.17f).coerceAtLeast(2f),
                cap = StrokeCap.Square,
                join = StrokeJoin.Miter,
            )
            onDrawBehind {
                drawPath(path = checkPath, color = color, style = stroke)
            }
        },
    )
}
