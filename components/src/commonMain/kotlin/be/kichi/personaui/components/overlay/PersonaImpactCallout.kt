package be.kichi.personaui.components.overlay

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.primitive.PersonaRansomStyle
import be.kichi.personaui.core.primitive.PersonaRansomText
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaStarburstShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.texture.HalftoneSpec
import be.kichi.personaui.core.texture.createHalftoneShaderBrush
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

/**
 * Theatrical Persona 5 impact celebration overlay (`1 MORE!`, `GOAL MET!`, `BUDGET SAVED!`)
 * pairing dual counter-rotated spiky starbursts, radiating comic speed lines, and oversized
 * [PersonaRansomStyle.Impact] typography.
 *
 * Emits [PersonaFeedbackEvent.Impact], auto-dismisses after [autoDismissMillis] (pass `0L` to
 * stay persistent until tapped), and snaps cleanly without overshoot under
 * `PersonaTheme.reducedMotion`.
 */
@Composable
public fun PersonaImpactCallout(
    visible: Boolean,
    text: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    autoDismissMillis: Long = 1600L,
    accentColor: Color = PersonaTheme.colors.accentPrimary,
    secondaryColor: Color = PersonaTheme.colors.accentSecondary,
) {
    if (!visible) return

    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val feedback = PersonaTheme.feedback
    val interactionSource = remember { MutableInteractionSource() }
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    val scaleAnim = remember(text) { Animatable(if (reducedMotion) 1f else 0.25f) }

    LaunchedEffect(visible, text, reducedMotion, autoDismissMillis) {
        feedback.trigger(PersonaFeedbackEvent.Impact)
        if (reducedMotion) {
            scaleAnim.snapTo(1f)
        } else {
            scaleAnim.snapTo(0.25f)
            scaleAnim.animateTo(1f, animationSpec = motion.popTween(motion.revealDurationMs))
        }
        if (autoDismissMillis > 0L) {
            delay(autoDismissMillis.milliseconds)
            latestOnDismiss()
        }
    }

    val announcement = if (subtitle.isNullOrBlank()) text else "$text. $subtitle"

    Box(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Assertive
                contentDescription = announcement
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onDismiss,
            )
            .graphicsLayer {
                val s = scaleAnim.value
                scaleX = s
                scaleY = s
                rotationZ = -6f
            },
        contentAlignment = Alignment.Center,
    ) {
        // Radiating comic speed-lines behind starburst (cached ray endpoints in primitive FloatArray)
        Spacer(
            modifier = Modifier
                .size(width = 300.dp, height = 180.dp)
                .drawWithCache {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val rayCount = 14
                    val innerR = size.minDimension * 0.34f
                    val evenOuterR = size.maxDimension * 0.56f
                    val oddOuterR = size.maxDimension * 0.44f
                    val rayCoords = FloatArray(rayCount * 4)
                    for (i in 0 until rayCount) {
                        val angle = (i * (360.0 / rayCount) - 8.0) * (PI / 180.0)
                        val cosA = cos(angle).toFloat()
                        val sinA = sin(angle).toFloat()
                        val outerR = if (i % 2 == 0) evenOuterR else oddOuterR
                        val base = i * 4
                        rayCoords[base] = cx + cosA * innerR
                        rayCoords[base + 1] = cy + sinA * innerR
                        rayCoords[base + 2] = cx + cosA * outerR
                        rayCoords[base + 3] = cy + sinA * outerR
                    }
                    val evenStrokeWidth = 3.dp.toPx()
                    val oddStrokeWidth = 1.8.dp.toPx()

                    onDrawBehind {
                        for (i in 0 until rayCount) {
                            val base = i * 4
                            val isEven = i % 2 == 0
                            drawLine(
                                color = if (isEven) secondaryColor else colors.surfacePaper,
                                start = Offset(rayCoords[base], rayCoords[base + 1]),
                                end = Offset(rayCoords[base + 2], rayCoords[base + 3]),
                                strokeWidth = if (isEven) evenStrokeWidth else oddStrokeWidth,
                                cap = StrokeCap.Square,
                            )
                        }
                    }
                },
        )

        // Outer accent starburst shadow/backing
        PersonaSurface(
            modifier = Modifier
                .size(width = 286.dp, height = 156.dp)
                .graphicsLayer { rotationZ = 6f },
            shape = PersonaStarburstShape(points = 16, innerRadiusRatio = 0.68f, seed = text.hashCode()),
            backgroundColor = accentColor,
            contentColor = colors.onAccentPrimary,
            borderStyle = PersonaBorderStyle.Uniform(
                width = PersonaTheme.borders.bold,
                color = colors.ink,
            ),
            shadow = PersonaShadowSpec.Bold,
            applySafeInsets = false,
            contentPadding = PaddingValues(0.dp),
        ) {}

        // Inner dark starburst framing the ransom callout
        PersonaSurface(
            modifier = Modifier.size(width = 258.dp, height = 132.dp),
            shape = PersonaStarburstShape(points = 14, innerRadiusRatio = 0.72f, seed = text.hashCode() + 7),
            backgroundColor = colors.surfaceDark,
            contentColor = colors.onDark,
            borderStyle = PersonaBorderStyle.Uniform(
                width = PersonaTheme.borders.standard,
                color = colors.borderOnDark,
            ),
            shadow = PersonaShadowSpec.None,
            applySafeInsets = false,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PersonaRansomText(
                    text = text,
                    style = PersonaRansomStyle.Impact,
                    textStyle = typography.displayRibbon,
                    letterSpacing = 2.dp,
                    seed = text.hashCode(),
                )
                if (!subtitle.isNullOrBlank()) {
                    PersonaText(
                        text = subtitle.uppercase(),
                        style = typography.caption,
                        color = secondaryColor,
                    )
                }
            }
        }
    }
}

/**
 * Dramatic horizontal diagonal eye-slash cut-in strip inspired by Persona 5's critical-hit
 * character cut-ins.
 *
 * Slices across full width with stark white & obsidian speed rails, Ben-Day halftone wash,
 * [PersonaRansomStyle.Headline] title, and an optional bleeding [portrait] slot.
 */
@Composable
public fun PersonaCutInBanner(
    visible: Boolean,
    headline: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    accentColor: Color = PersonaTheme.colors.accentPrimary,
    onDismiss: (() -> Unit)? = null,
    portrait: (@Composable BoxScope.() -> Unit)? = null,
) {
    if (!visible) return

    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val feedback = PersonaTheme.feedback
    val interactionSource = remember { MutableInteractionSource() }

    val slideProgress = remember(headline) { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(visible, headline, reducedMotion) {
        feedback.trigger(PersonaFeedbackEvent.TabSlash)
        if (reducedMotion) {
            slideProgress.snapTo(1f)
        } else {
            slideProgress.snapTo(0f)
            slideProgress.animateTo(1f, animationSpec = motion.snapSpring())
        }
    }

    val clickModifier = if (onDismiss != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onDismiss,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .graphicsLayer {
                translationX = -(1f - slideProgress.value) * size.width * 0.65f
            }
            .then(clickModifier)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val slantY = 12.dp.toPx().coerceAtMost(h * 0.24f)
                val railThick = 4.dp.toPx()
                val inkRailThick = 7.dp.toPx()

                val bandPath = Path().apply {
                    moveTo(0f, slantY)
                    lineTo(w, 0f)
                    lineTo(w, h - slantY)
                    lineTo(0f, h)
                    close()
                }
                val halftoneBrush = createHalftoneShaderBrush(
                    color = colors.halftoneOnAccent,
                    dotRadius = HalftoneSpec.Standard.dotRadius,
                    spacing = HalftoneSpec.Standard.spacing,
                    alpha = 0.26f,
                )

                onDrawBehind {
                    // Thick obsidian outer frame rails
                    drawLine(colors.ink, Offset(0f, slantY), Offset(w, 0f), strokeWidth = inkRailThick)
                    drawLine(colors.ink, Offset(0f, h), Offset(w, h - slantY), strokeWidth = inkRailThick)
                    // Main slanted accent slash + halftone wash
                    drawPath(path = bandPath, color = accentColor)
                    drawPath(path = bandPath, brush = halftoneBrush)
                    // Crisp stark-white top & bottom speed lines
                    drawLine(colors.surfacePaper, Offset(0f, slantY), Offset(w, 0f), strokeWidth = railThick)
                    drawLine(colors.surfacePaper, Offset(0f, h), Offset(w, h - slantY), strokeWidth = railThick)
                }
            }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PersonaRansomText(
                    text = headline,
                    style = PersonaRansomStyle.Headline,
                    textStyle = typography.title,
                    seed = headline.hashCode(),
                )
                if (!caption.isNullOrBlank()) {
                    PersonaText(
                        text = caption,
                        style = typography.label,
                        color = colors.onAccentPrimary,
                    )
                }
            }

            if (portrait != null) {
                Box(
                    modifier = Modifier.padding(start = 12.dp),
                    contentAlignment = Alignment.Center,
                    content = portrait,
                )
            }
        }
    }
}
