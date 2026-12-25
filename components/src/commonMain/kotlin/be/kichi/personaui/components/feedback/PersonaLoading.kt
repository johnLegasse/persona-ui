package be.kichi.personaui.components.feedback

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/** Visual style variants for [PersonaLoadingIndicator]. */
@Immutable
public enum class PersonaLoaderStyle {
    /** Spinning 4-point comic starburst framed by a counter-rotating ink diamond. */
    KineticStar,

    /** Tilted comic bubble with 3 stepped dots cascading on/off (inspired by `persona-im`). */
    SteppedBubbles,
}

/**
 * Signature Persona indeterminate loader (zero Material circular spinner).
 *
 * Respects [PersonaTheme.reducedMotion] by freezing rotation/cadence into a crisp static mark.
 */
@Composable
public fun PersonaLoadingIndicator(
    modifier: Modifier = Modifier,
    style: PersonaLoaderStyle = PersonaLoaderStyle.KineticStar,
    size: Dp = 44.dp,
    accentColor: Color = PersonaTheme.colors.accentPrimary,
    contrastColor: Color = PersonaTheme.colors.surfacePaper,
    contentDescription: String = "Loading",
) {
    val reducedMotion = PersonaTheme.reducedMotion
    val semanticsModifier = modifier.semantics {
        this.contentDescription = contentDescription
    }

    when (style) {
        PersonaLoaderStyle.KineticStar -> KineticStarLoader(
            size = size,
            accentColor = accentColor,
            contrastColor = contrastColor,
            reducedMotion = reducedMotion,
            modifier = semanticsModifier,
        )

        PersonaLoaderStyle.SteppedBubbles -> SteppedBubblesLoader(
            size = size,
            accentColor = accentColor,
            contrastColor = contrastColor,
            reducedMotion = reducedMotion,
            modifier = semanticsModifier,
        )
    }
}

@Composable
private fun KineticStarLoader(
    size: Dp,
    accentColor: Color,
    contrastColor: Color,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val ink = PersonaTheme.colors.ink
    val angleState: State<Float>? = if (reducedMotion) {
        null
    } else {
        val transition = rememberInfiniteTransition(label = "PersonaStarLoader")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "PersonaStarAngle",
        )
    }

    Spacer(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val pivot = Offset(cx, cy)
                val outerR = this.size.minDimension * 0.44f
                val innerR = outerR * 0.34f
                val diamondR = this.size.minDimension * 0.38f

                val diamond = Path().apply {
                    moveTo(cx, cy - diamondR)
                    lineTo(cx + diamondR, cy)
                    lineTo(cx, cy + diamondR)
                    lineTo(cx - diamondR, cy)
                    close()
                }
                val star = Path().apply {
                    moveTo(cx, cy - outerR)
                    lineTo(cx + innerR, cy - innerR)
                    lineTo(cx + outerR, cy)
                    lineTo(cx + innerR, cy + innerR)
                    lineTo(cx, cy + outerR)
                    lineTo(cx - innerR, cy + innerR)
                    lineTo(cx - outerR, cy)
                    lineTo(cx - innerR, cy - innerR)
                    close()
                }
                val diamondStroke = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter)
                val starStroke = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Miter)

                onDrawBehind {
                    val angle = angleState?.value ?: 0f
                    rotate(degrees = -angle * 0.5f, pivot = pivot) {
                        drawPath(path = diamond, color = contrastColor, style = diamondStroke)
                    }
                    rotate(degrees = angle, pivot = pivot) {
                        drawPath(path = star, color = accentColor)
                        drawPath(path = star, color = ink, style = starStroke)
                    }
                }
            },
    )
}

@Composable
private fun SteppedBubblesLoader(
    size: Dp,
    accentColor: Color,
    contrastColor: Color,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val ink = PersonaTheme.colors.ink
    val stepState = remember { mutableIntStateOf(3) }

    if (!reducedMotion) {
        LaunchedEffect(Unit) {
            while (true) {
                stepState.intValue = 1
                delay(240.milliseconds)
                stepState.intValue = 2
                delay(240.milliseconds)
                stepState.intValue = 3
                delay(340.milliseconds)
                stepState.intValue = 0
                delay(180.milliseconds)
            }
        }
    }

    Spacer(
        modifier = modifier
            .size(width = size * 1.55f, height = size)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val skew = 6.dp.toPx()
                val bubble = Path().apply {
                    moveTo(skew, 3.dp.toPx())
                    lineTo(w, 0f)
                    lineTo(w - skew, h - 5.dp.toPx())
                    lineTo(w * 0.24f, h - 4.dp.toPx())
                    lineTo(w * 0.06f, h)
                    lineTo(w * 0.12f, h - 7.dp.toPx())
                    lineTo(0f, h - 8.dp.toPx())
                    close()
                }
                val bubbleStroke = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Miter)
                val dotR = (h * 0.11f).coerceAtLeast(3f)
                val dotY = h * 0.44f
                val dot1Center = Offset(w * 0.30f, dotY)
                val dot2Center = Offset(w * 0.50f, dotY - 1f)
                val dot3Center = Offset(w * 0.70f, dotY)

                onDrawBehind {
                    drawPath(path = bubble, color = contrastColor)
                    drawPath(path = bubble, color = ink, style = bubbleStroke)

                    val step = if (reducedMotion) 3 else stepState.intValue
                    if (step >= 1) drawCircle(color = accentColor, radius = dotR, center = dot1Center)
                    if (step >= 2) drawCircle(color = accentColor, radius = dotR * 1.08f, center = dot2Center)
                    if (step >= 3) drawCircle(color = accentColor, radius = dotR * 0.96f, center = dot3Center)
                }
            },
    )
}

/**
 * Diagonal ink-stripe loading placeholder clipped to any Persona [shape] / [CutoutSpec].
 */
@Composable
public fun PersonaSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
    baseColor: Color = PersonaTheme.colors.canvasElevated,
    highlightColor: Color = PersonaTheme.colors.surfacePaper.copy(alpha = 0.24f),
    borderColor: Color = PersonaTheme.colors.borderOnDark,
) {
    val reducedMotion = PersonaTheme.reducedMotion
    val shiftState: State<Float>? = if (reducedMotion) {
        null
    } else {
        val transition = rememberInfiniteTransition(label = "PersonaSkeletonShimmer")
        transition.animateFloat(
            initialValue = -0.5f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "PersonaSkeletonOffset",
        )
    }

    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .drawWithCache {
                val outline = shape.createOutline(size, layoutDirection, this)
                val stroke = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Miter)
                val stripeSize = 18.dp.toPx()
                val staticStripeBrush = Brush.linearGradient(
                    colors = listOf(
                        baseColor,
                        baseColor,
                        highlightColor.copy(alpha = highlightColor.alpha * 0.7f),
                        baseColor,
                    ),
                    start = Offset.Zero,
                    end = Offset(stripeSize, stripeSize),
                    tileMode = TileMode.Repeated,
                )
                val clipOutlinePath = if (!reducedMotion) {
                    Path().apply { addOutline(outline) }
                } else {
                    null
                }
                val bandW = (size.width * 0.55f).coerceAtLeast(1f)
                val shimmerBrush = if (!reducedMotion) {
                    Brush.linearGradient(
                        colors = listOf(baseColor, highlightColor, baseColor),
                        start = Offset.Zero,
                        end = Offset(bandW, size.height),
                    )
                } else {
                    null
                }

                onDrawBehind {
                    if (reducedMotion || clipOutlinePath == null || shimmerBrush == null) {
                        drawOutline(outline = outline, brush = staticStripeBrush)
                    } else {
                        val shift = shiftState?.value ?: 0.5f
                        val startX = size.width * shift - bandW
                        drawOutline(outline = outline, color = baseColor)
                        clipPath(clipOutlinePath) {
                            translate(left = startX) {
                                drawRect(
                                    brush = shimmerBrush,
                                    topLeft = Offset.Zero,
                                    size = Size(width = bandW, height = size.height),
                                )
                            }
                        }
                    }
                    if (borderColor.alpha > 0f) {
                        drawOutline(outline = outline, color = borderColor, style = stroke)
                    }
                }
            },
    )
}

/**
 * Convenience slanted skeleton placeholder card containing a skewed leading emblem block and
 * two bone lines with diagonal shimmer.
 */
@Composable
public fun PersonaSkeletonCard(
    modifier: Modifier = Modifier,
    cutoutSpec: CutoutSpec = PersonaCutouts.RisingSubtle,
    height: Dp = 84.dp,
) {
    val colors = PersonaTheme.colors
    val spacing = PersonaTheme.spacing

    PersonaSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = SlantedCutoutShape(cutoutSpec),
        backgroundColor = colors.surfaceDark,
        contentColor = colors.onDark,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.standard,
            color = colors.borderOnDark,
        ),
        shadow = PersonaShadowSpec.Standard,
        contentPadding = PaddingValues(horizontal = spacing.lg, vertical = spacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PersonaSkeleton(
                modifier = Modifier.size(36.dp),
                shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
                baseColor = colors.canvasElevated,
                highlightColor = colors.surfacePaper.copy(alpha = 0.28f),
                borderColor = Color.Transparent,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                PersonaSkeleton(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .height(14.dp),
                    shape = SlantedCutoutShape(CutoutSpec(topStartOffsetX = 4.dp, bottomEndOffsetX = 4.dp)),
                    baseColor = colors.canvasElevated,
                    highlightColor = colors.surfacePaper.copy(alpha = 0.30f),
                    borderColor = Color.Transparent,
                )
                PersonaSkeleton(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(10.dp),
                    shape = SlantedCutoutShape(CutoutSpec(topStartOffsetX = 3.dp, bottomEndOffsetX = 3.dp)),
                    baseColor = colors.canvasElevated,
                    highlightColor = colors.surfacePaper.copy(alpha = 0.20f),
                    borderColor = Color.Transparent,
                )
            }
        }
    }
}
