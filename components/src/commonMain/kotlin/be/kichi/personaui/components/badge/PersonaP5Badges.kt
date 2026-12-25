package be.kichi.personaui.components.badge

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.ParallelogramShape
import be.kichi.personaui.core.shape.PersonaStarburstShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Distressed angled rubber-stamp badge inspired by Persona 5's `LEADER` status stamp.
 *
 * Draws a double ink frame with intentional stamp corner breaks in `drawWithCache` and bold
 * uppercase condensed typography rotated at [rotationDegrees].
 */
@Composable
public fun PersonaStampBadge(
    text: String,
    modifier: Modifier = Modifier,
    stampColor: Color = PersonaTheme.colors.accentPrimary,
    backingColor: Color = PersonaTheme.colors.surfaceDark.copy(alpha = 0.88f),
    rotationDegrees: Float = -7f,
) {
    val typography = PersonaTheme.typography

    Box(
        modifier = modifier
            .graphicsLayer { rotationZ = rotationDegrees }
            .drawWithCache {
                val outerStroke = 2.6.dp.toPx()
                val innerInset = 4.5.dp.toPx()
                val innerStroke = 1.2.dp.toPx()
                val w = size.width
                val h = size.height
                val gap = 7.dp.toPx().coerceAtMost(w * 0.14f)

                onDrawBehind {
                    drawRect(color = backingColor)

                    // Outer distressed stamp border with subtle ink-skip gaps
                    drawLine(stampColor, Offset(0f, 0f), Offset(w - gap, 0f), strokeWidth = outerStroke, cap = StrokeCap.Square)
                    drawLine(stampColor, Offset(w, gap * 0.5f), Offset(w, h), strokeWidth = outerStroke, cap = StrokeCap.Square)
                    drawLine(stampColor, Offset(w, h), Offset(gap, h), strokeWidth = outerStroke, cap = StrokeCap.Square)
                    drawLine(stampColor, Offset(0f, h - gap * 0.5f), Offset(0f, 0f), strokeWidth = outerStroke, cap = StrokeCap.Square)

                    // Inner tight stamp rule
                    drawRect(
                        color = stampColor.copy(alpha = 0.78f),
                        topLeft = Offset(innerInset, innerInset),
                        size = androidx.compose.ui.geometry.Size(
                            width = (w - innerInset * 2f).coerceAtLeast(0f),
                            height = (h - innerInset * 2f).coerceAtLeast(0f),
                        ),
                        style = Stroke(width = innerStroke, join = StrokeJoin.Miter),
                    )
                }
            }
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        PersonaText(
            text = text.uppercase(),
            style = typography.title.copy(fontWeight = FontWeight.Black),
            color = stampColor,
        )
    }
}

/**
 * Multi-point spiky comic explosion badge inspired by Persona 5's `Baton Pass RANK 3 MAX` emblem.
 */
@Composable
public fun PersonaStarburstBadge(
    value: String,
    modifier: Modifier = Modifier,
    topLabel: String? = null,
    bottomLabel: String? = null,
    points: Int = 14,
    size: Dp = 104.dp,
    containerColor: Color = PersonaTheme.colors.surfaceDark,
    borderColor: Color = PersonaTheme.colors.borderOnDark,
    accentColor: Color = PersonaTheme.colors.accentSecondary,
    valueColor: Color = PersonaTheme.colors.onDark,
    seed: Int = value.hashCode(),
) {
    val typography = PersonaTheme.typography
    val summary = listOfNotNull(topLabel, value, bottomLabel).joinToString(" ")

    PersonaSurface(
        modifier = modifier
            .size(width = size * 1.12f, height = size)
            .semantics(mergeDescendants = true) { contentDescription = summary },
        shape = PersonaStarburstShape(
            points = points,
            innerRadiusRatio = 0.67f,
            rotationDegrees = -10f,
            jitterFraction = 0.09f,
            seed = seed,
        ),
        backgroundColor = containerColor,
        contentColor = valueColor,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.standard,
            color = borderColor,
        ),
        shadow = PersonaShadowSpec.Standard,
        applySafeInsets = false,
        contentPadding = PaddingValues(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (!topLabel.isNullOrBlank()) {
                PersonaText(
                    text = topLabel.uppercase(),
                    style = typography.caption,
                    color = accentColor,
                )
            }
            PersonaText(
                text = value,
                style = typography.metricCard.copy(fontWeight = FontWeight.Black),
                color = valueColor,
                tabularNumbers = true,
            )
            if (!bottomLabel.isNullOrBlank()) {
                PersonaText(
                    text = bottomLabel.uppercase(),
                    style = typography.caption.copy(fontWeight = FontWeight.Black),
                    color = accentColor,
                )
            }
        }
    }
}

/**
 * Compact inline spiky starburst sticker pill (e.g., `NEW`, `RECENT`, `HOT`) sized for card
 * headers and inline status tags — a miniature companion to [PersonaStarburstBadge].
 */
@Composable
public fun PersonaStarburstSticker(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = PersonaTheme.colors.accentPrimary,
    contentColor: Color = PersonaTheme.colors.onAccentPrimary,
    borderColor: Color = PersonaTheme.colors.borderOnLight,
    rotationDegrees: Float = -4f,
    points: Int = 12,
    seed: Int = text.hashCode(),
) {
    PersonaSurface(
        modifier = modifier.graphicsLayer { rotationZ = rotationDegrees },
        shape = PersonaStarburstShape(
            points = points,
            innerRadiusRatio = 0.80f,
            rotationDegrees = -8f,
            jitterFraction = 0.07f,
            seed = seed,
        ),
        backgroundColor = containerColor,
        contentColor = contentColor,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.thin,
            color = borderColor,
        ),
        shadow = PersonaShadowSpec.None,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        applySafeInsets = false,
        contentAlignment = Alignment.Center,
    ) {
        PersonaText(
            text = text.uppercase(),
            style = PersonaTheme.typography.caption.copy(fontWeight = FontWeight.Black),
            color = contentColor,
            maxLines = 1,
        )
    }
}

/**
 * Sticker-cut white-outlined dark action hint pill (inspired by Persona 5's bottom-bar prompts
 * such as `L1 Analyze`, `R1 Assist`, `○ Back`, `✕ Confirm`).
 */
@Composable
public fun PersonaKeycapPrompt(
    keycap: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    accentColor: Color = PersonaTheme.colors.accentPrimary,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = if (onClick != null) {
        Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier.then(clickModifier),
        contentAlignment = Alignment.Center,
    ) {
        PersonaSurface(
            shape = ParallelogramShape(skewX = 7.dp),
            backgroundColor = colors.surfaceDark,
            contentColor = colors.onDark,
            borderStyle = PersonaBorderStyle.Uniform(
                width = PersonaTheme.borders.standard,
                color = colors.borderOnDark,
            ),
            shadow = PersonaShadowSpec.Subtle,
            applySafeInsets = false,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .drawWithCache {
                            val skew = 2.dp.toPx()
                            val path = Path().apply {
                                moveTo(skew, 0f)
                                lineTo(size.width, 0f)
                                lineTo(size.width - skew, size.height)
                                lineTo(0f, size.height)
                                close()
                            }
                            onDrawBehind {
                                drawPath(path = path, color = accentColor)
                            }
                        }
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PersonaText(
                        text = keycap,
                        style = typography.caption.copy(fontWeight = FontWeight.Black),
                        color = colors.onAccentPrimary,
                    )
                }

                PersonaText(
                    text = label,
                    style = typography.label,
                    color = colors.onDark,
                )
            }
        }
    }
}

/**
 * Horizontal wrapping footer bar arranging multiple [PersonaKeycapPrompt] hints.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun PersonaActionHintBar(
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 8.dp,
    verticalSpacing: Dp = 6.dp,
    content: @Composable () -> Unit,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
    ) {
        content()
    }
}

/** Semantic directional state for [PersonaModifierChip]. */
@Immutable
public enum class PersonaModifierDirection {
    Up,
    Down,
    Neutral,
}

/**
 * Angled buff/debuff directional status chip inspired by Persona 5's battle header (`ATK ↓`,
 * `DEF ↓`, `AGI ↓`) — ideal for KPI modifiers, rate changes, and risk indicators.
 */
@Composable
public fun PersonaModifierChip(
    code: String,
    direction: PersonaModifierDirection,
    modifier: Modifier = Modifier,
    positiveColor: Color = PersonaTheme.colors.positive,
    dangerColor: Color = PersonaTheme.colors.danger,
    neutralColor: Color = PersonaTheme.colors.accentSecondary,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val arrowColor = when (direction) {
        PersonaModifierDirection.Up -> positiveColor
        PersonaModifierDirection.Down -> dangerColor
        PersonaModifierDirection.Neutral -> neutralColor
    }
    val dirLabel = when (direction) {
        PersonaModifierDirection.Up -> "up"
        PersonaModifierDirection.Down -> "down"
        PersonaModifierDirection.Neutral -> "neutral"
    }

    PersonaSurface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$code $dirLabel"
        },
        shape = ParallelogramShape(skewX = 6.dp),
        backgroundColor = colors.surfaceDark,
        contentColor = colors.onDark,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.thin,
            color = colors.borderOnDark,
        ),
        shadow = PersonaShadowSpec.Subtle,
        applySafeInsets = false,
        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PersonaText(
                text = code.uppercase(),
                style = typography.caption.copy(fontWeight = FontWeight.Black),
                color = colors.onDark,
            )
            StackedModifierChevrons(
                direction = direction,
                color = arrowColor,
            )
        }
    }
}

@Composable
private fun StackedModifierChevrons(
    direction: PersonaModifierDirection,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .size(width = 12.dp, height = 14.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Square, join = StrokeJoin.Miter)
                val neutralStrokePx = 2.2.dp.toPx()
                val fadedColor = color.copy(alpha = 0.65f)

                val upperPath = when (direction) {
                    PersonaModifierDirection.Up -> Path().apply {
                        moveTo(1f, h * 0.52f)
                        lineTo(w / 2f, h * 0.14f)
                        lineTo(w - 1f, h * 0.52f)
                    }

                    PersonaModifierDirection.Down -> Path().apply {
                        moveTo(1f, h * 0.14f)
                        lineTo(w / 2f, h * 0.52f)
                        lineTo(w - 1f, h * 0.14f)
                    }

                    PersonaModifierDirection.Neutral -> null
                }

                val lowerPath = when (direction) {
                    PersonaModifierDirection.Up -> Path().apply {
                        moveTo(1f, h * 0.88f)
                        lineTo(w / 2f, h * 0.50f)
                        lineTo(w - 1f, h * 0.88f)
                    }

                    PersonaModifierDirection.Down -> Path().apply {
                        moveTo(1f, h * 0.50f)
                        lineTo(w / 2f, h * 0.88f)
                        lineTo(w - 1f, h * 0.50f)
                    }

                    PersonaModifierDirection.Neutral -> null
                }

                onDrawBehind {
                    when (direction) {
                        PersonaModifierDirection.Up -> {
                            upperPath?.let { drawPath(it, color = color, style = stroke) }
                            lowerPath?.let { drawPath(it, color = fadedColor, style = stroke) }
                        }

                        PersonaModifierDirection.Down -> {
                            upperPath?.let { drawPath(it, color = fadedColor, style = stroke) }
                            lowerPath?.let { drawPath(it, color = color, style = stroke) }
                        }

                        PersonaModifierDirection.Neutral -> {
                            drawLine(
                                color = color,
                                start = Offset(1f, h / 2f),
                                end = Offset(w - 1f, h / 2f),
                                strokeWidth = neutralStrokePx,
                                cap = StrokeCap.Square,
                            )
                        }
                    }
                }
            },
    )
}
