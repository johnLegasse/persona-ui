package be.kichi.personaui.components.badge

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Container shape styles for [PersonaIconBadge].
 */
@Immutable
public enum class PersonaIconBadgeShape {
    /** High-contrast colored circle with subtle ink ring (Ref Screen 1 *Recent Activity*). */
    Circular,

    /** Slanted comic sticker tile with crisp ink border (Ref Screen 3 *Categories*). */
    SkewedSticker,
}

/**
 * Color-blocked icon frame supporting circular activity badges and skewed category sticker tiles.
 */
@Composable
public fun PersonaIconBadge(
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    shape: PersonaIconBadgeShape = PersonaIconBadgeShape.Circular,
    size: Dp = 40.dp,
    borderColor: Color = PersonaTheme.colors.borderOnLight,
    icon: @Composable () -> Unit,
) {
    val borders = PersonaTheme.borders
    val shadowColor = PersonaTheme.colors.shadowColor
    val resolvedShape = when (shape) {
        PersonaIconBadgeShape.Circular -> CircleShape
        PersonaIconBadgeShape.SkewedSticker -> SlantedCutoutShape(PersonaCutouts.SectionRibbon)
    }
    val resolvedShadow = when (shape) {
        PersonaIconBadgeShape.Circular -> PersonaShadowSpec.None
        PersonaIconBadgeShape.SkewedSticker -> PersonaShadowSpec(offsetX = 2.dp, offsetY = 2.dp, color = shadowColor)
    }

    PersonaSurface(
        modifier = modifier.size(size),
        shape = resolvedShape,
        backgroundColor = containerColor,
        contentColor = contentColor,
        borderStyle = PersonaBorderStyle.Uniform(width = borders.thin, color = borderColor),
        shadow = resolvedShadow,
        contentPadding = PaddingValues(4.dp),
        applySafeInsets = false,
        contentAlignment = Alignment.Center,
    ) {
        icon()
    }
}

/** Arrow direction rendered inside [PersonaDeltaBadge]. */
@Immutable
public enum class PersonaDeltaDirection {
    Up,
    Down,
    Neutral,
}

/** Semantic color tone for [PersonaDeltaBadge], intentionally decoupled from [PersonaDeltaDirection]. */
@Immutable
public enum class PersonaDeltaTone {
    Positive,
    Danger,
    Neutral,
}

/**
 * Sharp triangular trend indicator (Ref Screen 1: `▲ +12.5%` positive, `▲ +6.1%` expense alert)
 * pairing a pure-Canvas triangle glyph with tabular [PersonaText].
 */
@Composable
public fun PersonaDeltaBadge(
    text: String,
    direction: PersonaDeltaDirection,
    tone: PersonaDeltaTone,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val resolvedColor = when (tone) {
        PersonaDeltaTone.Positive -> colors.positive
        PersonaDeltaTone.Danger -> colors.danger
        PersonaDeltaTone.Neutral -> colors.onPaperMuted
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Spacer(
            modifier = Modifier
                .size(width = 10.dp, height = 9.dp)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val trianglePath = when (direction) {
                        PersonaDeltaDirection.Up -> Path().apply {
                            moveTo(w / 2f, 0f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }

                        PersonaDeltaDirection.Down -> Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w, 0f)
                            lineTo(w / 2f, h)
                            close()
                        }

                        PersonaDeltaDirection.Neutral -> null
                    }
                    val neutralStrokePx = 2.dp.toPx()

                    onDrawBehind {
                        if (trianglePath != null) {
                            drawPath(path = trianglePath, color = resolvedColor)
                        } else {
                            drawLine(
                                color = resolvedColor,
                                start = Offset(0f, h / 2f),
                                end = Offset(w, h / 2f),
                                strokeWidth = neutralStrokePx,
                                cap = StrokeCap.Square,
                            )
                        }
                    }
                },
        )

        PersonaText(
            text = text,
            style = PersonaTheme.typography.label,
            color = resolvedColor,
            tabularNumbers = true,
            maxLines = 1,
        )
    }
}

/**
 * Bold comic warning triangle glyph (`▲!`, Ref Screen 3 over-budget indicator).
 */
@Composable
public fun PersonaWarningTriangle(
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    containerColor: Color = PersonaTheme.colors.danger,
    contentColor: Color = PersonaTheme.colors.onDanger,
) {
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics {
            this.contentDescription = contentDescription
            this.role = Role.Image
        }
    } else {
        Modifier
    }

    Spacer(
        modifier = modifier
            .size(size)
            .then(semanticsModifier)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val triangle = Path().apply {
                    moveTo(w * 0.5f, h * 0.06f)
                    lineTo(w * 0.96f, h * 0.92f)
                    lineTo(w * 0.04f, h * 0.92f)
                    close()
                }
                val borderStroke = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Miter)
                val barStart = Offset(w * 0.5f, h * 0.34f)
                val barEnd = Offset(w * 0.5f, h * 0.64f)
                val barStrokePx = (w * 0.13f).coerceAtLeast(2f)
                val dotRadius = (w * 0.075f).coerceAtLeast(1.5f)
                val dotCenter = Offset(w * 0.5f, h * 0.78f)

                onDrawBehind {
                    drawPath(path = triangle, color = containerColor)
                    drawPath(path = triangle, color = Color.Black, style = borderStroke)
                    drawLine(
                        color = contentColor,
                        start = barStart,
                        end = barEnd,
                        strokeWidth = barStrokePx,
                        cap = StrokeCap.Square,
                    )
                    drawCircle(
                        color = contentColor,
                        radius = dotRadius,
                        center = dotCenter,
                    )
                }
            },
    )
}

/** Semantic tone options for [PersonaStatusTag]. */
@Immutable
public enum class PersonaStatusTone {
    AccentPrimary,
    AccentSecondary,
    Positive,
    Danger,
    Dark,
}

/**
 * Compact slanted status/percentage pill (e.g., `104%`, `OVER`, `LIVE`) with tabular figures.
 */
@Composable
public fun PersonaStatusTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: PersonaStatusTone = PersonaStatusTone.Danger,
) {
    val colors = PersonaTheme.colors
    val (bg, fg, border) = when (tone) {
        PersonaStatusTone.AccentPrimary -> Triple(colors.accentPrimary, colors.onAccentPrimary, colors.borderOnDark)
        PersonaStatusTone.AccentSecondary -> Triple(colors.accentSecondary, colors.onAccentSecondary, colors.borderOnLight)
        PersonaStatusTone.Positive -> Triple(colors.positive, colors.onPositive, colors.borderOnLight)
        PersonaStatusTone.Danger -> Triple(colors.danger, colors.onDanger, colors.borderOnDark)
        PersonaStatusTone.Dark -> Triple(colors.surfaceDark, colors.onDark, colors.borderOnDark)
    }

    PersonaSurface(
        modifier = modifier,
        shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
        backgroundColor = bg,
        contentColor = fg,
        borderStyle = PersonaBorderStyle.Uniform(width = PersonaTheme.borders.thin, color = border),
        shadow = PersonaShadowSpec.None,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
    ) {
        PersonaText(
            text = text,
            style = PersonaTheme.typography.label,
            tabularNumbers = true,
            maxLines = 1,
        )
    }
}
