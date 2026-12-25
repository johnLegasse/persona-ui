package be.kichi.personaui.components.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.theme.PersonaTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Physical screen/tab wipe choreography presets for [PersonaTransitionHost].
 */
@Immutable
public enum class PersonaWipeStyle {
    /** Dual-layer crimson + obsidian diagonal blade slicing across the screen. */
    DiagonalSlashWipe,

    /** Spiky 5-point Persona star expanding from center to cover and collapsing to reveal. */
    StarBurstWipe,

    /** Asymmetric diagonal cut-in slide paired with a sharp accent veil. */
    PaperCutSlide,
}

/**
 * Pure wipe cover envelope mapping normalized transition progress (`0f..1f`) to cover intensity
 * (`0f` at endpoints, peaking at `1f` around midpoint `0.5f` where screen content swaps).
 */
internal fun computeWipeCoverIntensity(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0f || p >= 1f) return 0f
    return if (p <= 0.5f) {
        (p / 0.5f).coerceIn(0f, 1f)
    } else {
        ((1f - p) / 0.5f).coerceIn(0f, 1f)
    }
}

/**
 * Pure diagonal slash quad vertices for [PersonaWipeStyle.DiagonalSlashWipe].
 * Returns 4 vertices spanning the viewport as [progress] sweeps `0f -> 1f`.
 */
internal fun computeDiagonalSlashVertices(
    width: Float,
    height: Float,
    progress: Float,
    bladeSkewFraction: Float = 0.28f,
): List<Offset> {
    if (width <= 0f || height <= 0f) return emptyList()
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0f || p >= 1f) return emptyList()

    val skewX = width * bladeSkewFraction
    // Lead edge sweeps from left (-skewX) across to (width + skewX) during 0..0.5, holds at 0.5..1
    val leadT = (p / 0.5f).coerceIn(0f, 1f)
    // Trail edge stays at left during 0..0.5, then sweeps across during 0.5..1
    val trailT = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)

    val leadTopX = -skewX + (width + skewX * 2f) * leadT
    val leadBotX = leadTopX - skewX
    val trailTopX = -skewX + (width + skewX * 2f) * trailT
    val trailBotX = trailTopX - skewX

    return listOf(
        Offset(trailTopX, 0f),
        Offset(leadTopX, 0f),
        Offset(leadBotX, height),
        Offset(trailBotX, height),
    )
}

/**
 * Physical Persona 5 screen/tab transition host.
 *
 * Whenever [targetState] changes, animates a fast physical wipe ([wipeStyle]), swaps the active
 * content behind peak cover (`0.5f`), and emits [PersonaFeedbackEvent.TabSlash]. Under
 * `PersonaTheme.reducedMotion`, swaps instantly with zero full-screen motion.
 */
@Composable
public fun <T> PersonaTransitionHost(
    targetState: T,
    modifier: Modifier = Modifier,
    wipeStyle: PersonaWipeStyle = PersonaWipeStyle.DiagonalSlashWipe,
    durationMillis: Int = 260,
    primarySlashColor: Color = PersonaTheme.colors.accentPrimary,
    secondarySlashColor: Color = PersonaTheme.colors.canvas,
    emitFeedback: Boolean = true,
    content: @Composable (T) -> Unit,
) {
    val reducedMotion = PersonaTheme.reducedMotion
    val motion = PersonaTheme.motion
    val feedback = PersonaTheme.feedback

    var displayedState by remember { mutableStateOf(targetState) }
    val wipeProgress = remember { Animatable(0f) }

    LaunchedEffect(targetState) {
        if (targetState == displayedState) return@LaunchedEffect

        if (emitFeedback) {
            feedback.trigger(PersonaFeedbackEvent.TabSlash)
        }

        if (reducedMotion || durationMillis <= 0) {
            displayedState = targetState
            wipeProgress.snapTo(0f)
        } else {
            val coverMs = motion.scaledDuration((durationMillis * 0.45f).toInt()).coerceAtLeast(16)
            val revealMs = motion.scaledDuration((durationMillis * 0.55f).toInt()).coerceAtLeast(16)

            wipeProgress.snapTo(0f)
            wipeProgress.animateTo(
                targetValue = 0.5f,
                animationSpec = tween(durationMillis = coverMs, easing = FastOutLinearInEasing),
            )
            displayedState = targetState
            wipeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = revealMs, easing = LinearOutSlowInEasing),
            )
            wipeProgress.snapTo(0f)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (wipeStyle == PersonaWipeStyle.PaperCutSlide) {
                        val p = wipeProgress.value
                        if (p > 0.5f && p < 1f) {
                            val settle = 1f - ((p - 0.5f) / 0.5f)
                            translationX = settle * 36.dp.toPx()
                            translationY = settle * (-12).dp.toPx()
                        }
                    }
                },
        ) {
            content(displayedState)
        }

        PersonaWipeOverlay(
            progressProvider = { wipeProgress.value },
            wipeStyle = wipeStyle,
            primaryColor = primarySlashColor,
            secondaryColor = secondarySlashColor,
            borderColor = PersonaTheme.colors.surfacePaper,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/**
 * Stateless foreground wipe renderer driven by [progressProvider] (`0f..1f`), exposed for both
 * [PersonaTransitionHost] and deterministic visual previews/goldens of mid-slash frames.
 */
@Composable
public fun PersonaWipeOverlay(
    progressProvider: () -> Float,
    modifier: Modifier = Modifier,
    wipeStyle: PersonaWipeStyle = PersonaWipeStyle.DiagonalSlashWipe,
    primaryColor: Color = PersonaTheme.colors.accentPrimary,
    secondaryColor: Color = PersonaTheme.colors.canvas,
    borderColor: Color = PersonaTheme.colors.surfacePaper,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            val primaryPath = Path()
            val secondaryPath = Path()
            val borderStrokePx = 4.dp.toPx()
            val maxR = hypot(size.width, size.height) * 0.95f
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f

            onDrawBehind {
                val progress = progressProvider().coerceIn(0f, 1f)
                if (progress <= 0.001f || progress >= 0.999f) return@onDrawBehind

                when (wipeStyle) {
                    PersonaWipeStyle.DiagonalSlashWipe -> {
                        val leadTopX = populateDiagonalSlashPath(
                            path = primaryPath,
                            width = size.width,
                            height = size.height,
                            progress = progress,
                            bladeSkewFraction = 0.28f,
                        )
                        if (leadTopX != null) {
                            val leadSkew = size.width * 0.28f
                            drawPath(path = primaryPath, color = primaryColor)
                            drawLine(
                                color = borderColor,
                                start = Offset(leadTopX, 0f),
                                end = Offset(leadTopX - leadSkew, size.height),
                                strokeWidth = borderStrokePx,
                            )
                        }
                        val innerProgress = (progress - 0.05f).coerceIn(0f, 1f)
                        if (populateDiagonalSlashPath(
                                path = secondaryPath,
                                width = size.width,
                                height = size.height,
                                progress = innerProgress,
                                bladeSkewFraction = 0.22f,
                            ) != null
                        ) {
                            drawPath(path = secondaryPath, color = secondaryColor)
                        }
                    }

                    PersonaWipeStyle.StarBurstWipe -> {
                        val cover = computeWipeCoverIntensity(progress)
                        val outerR = maxR * cover
                        val innerR = outerR * 0.44f
                        val rotRad = (-18.0 + progress * 90.0) * (PI / 180.0)

                        populateStarWipePath(primaryPath, cx, cy, outerR * 1.12f, innerR * 1.12f, rotRad - 0.14)
                        populateStarWipePath(secondaryPath, cx, cy, outerR, innerR, rotRad)
                        drawPath(path = primaryPath, color = primaryColor)
                        drawPath(path = secondaryPath, color = secondaryColor)
                    }

                    PersonaWipeStyle.PaperCutSlide -> {
                        val cover = computeWipeCoverIntensity(progress)
                        val alpha = (cover * 0.85f).coerceIn(0f, 0.85f)
                        val bandW = size.width * 0.34f * cover
                        primaryPath.rewind()
                        primaryPath.moveTo(size.width - bandW, 0f)
                        primaryPath.lineTo(size.width, 0f)
                        primaryPath.lineTo(size.width, size.height)
                        primaryPath.lineTo(size.width - bandW * 1.6f, size.height)
                        primaryPath.close()
                        drawRect(color = secondaryColor.copy(alpha = alpha))
                        drawPath(path = primaryPath, color = primaryColor)
                    }
                }
            }
        },
    )
}

private fun populateDiagonalSlashPath(
    path: Path,
    width: Float,
    height: Float,
    progress: Float,
    bladeSkewFraction: Float,
): Float? {
    if (width <= 0f || height <= 0f) return null
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0f || p >= 1f) return null

    val skewX = width * bladeSkewFraction
    val leadT = (p / 0.5f).coerceIn(0f, 1f)
    val trailT = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)

    val leadTopX = -skewX + (width + skewX * 2f) * leadT
    val leadBotX = leadTopX - skewX
    val trailTopX = -skewX + (width + skewX * 2f) * trailT
    val trailBotX = trailTopX - skewX

    path.rewind()
    path.moveTo(trailTopX, 0f)
    path.lineTo(leadTopX, 0f)
    path.lineTo(leadBotX, height)
    path.lineTo(trailBotX, height)
    path.close()
    return leadTopX
}

private fun populateStarWipePath(
    path: Path,
    cx: Float,
    cy: Float,
    outerR: Float,
    innerR: Float,
    startAngleRad: Double,
) {
    path.rewind()
    val step = PI / 5.0
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val a = startAngleRad + i * step
        val x = cx + (cos(a) * r).toFloat()
        val y = cy + (sin(a) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
}
