package be.kichi.personaui.core.color

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import androidx.compose.ui.graphics.lerp as lerpColor

/**
 * Semantic ink-and-paper color tokens powering the Persona UI design system.
 *
 * Components always consume semantic roles (e.g., [accentPrimary] + [onAccentPrimary]) rather
 * than hardcoded hues so switching palettes preserves WCAG AA contrast automatically.
 */
@Immutable
public data class PersonaColors(
    public val canvas: Color,
    public val canvasElevated: Color,
    public val surfacePaper: Color,
    public val surfaceDark: Color,
    public val ink: Color,
    public val onDark: Color,
    public val onDarkMuted: Color,
    public val onPaperMuted: Color,
    public val accentPrimary: Color,
    public val onAccentPrimary: Color,
    public val accentSecondary: Color,
    public val onAccentSecondary: Color,
    public val positive: Color,
    public val onPositive: Color,
    public val danger: Color,
    public val onDanger: Color,
    public val borderOnLight: Color,
    public val borderOnDark: Color,
    public val shadowColor: Color,
    public val halftoneOnAccent: Color,
    public val halftoneOnCanvas: Color,
    public val chartSeries: ImmutableList<Color>,
)

/**
 * Linearly interpolates between two [PersonaColors] palettes.
 */
public fun lerp(start: PersonaColors, stop: PersonaColors, fraction: Float): PersonaColors {
    val clamped = fraction.coerceIn(0f, 1f)
    if (clamped == 0f) return start
    if (clamped == 1f) return stop

    val seriesCount = maxOf(start.chartSeries.size, stop.chartSeries.size)
    val interpolatedSeries = List(seriesCount) { index ->
        val startColor = start.chartSeries[index % start.chartSeries.size]
        val stopColor = stop.chartSeries[index % stop.chartSeries.size]
        lerpColor(startColor, stopColor, clamped)
    }.toImmutableList()

    return PersonaColors(
        canvas = lerpColor(start.canvas, stop.canvas, clamped),
        canvasElevated = lerpColor(start.canvasElevated, stop.canvasElevated, clamped),
        surfacePaper = lerpColor(start.surfacePaper, stop.surfacePaper, clamped),
        surfaceDark = lerpColor(start.surfaceDark, stop.surfaceDark, clamped),
        ink = lerpColor(start.ink, stop.ink, clamped),
        onDark = lerpColor(start.onDark, stop.onDark, clamped),
        onDarkMuted = lerpColor(start.onDarkMuted, stop.onDarkMuted, clamped),
        onPaperMuted = lerpColor(start.onPaperMuted, stop.onPaperMuted, clamped),
        accentPrimary = lerpColor(start.accentPrimary, stop.accentPrimary, clamped),
        onAccentPrimary = lerpColor(start.onAccentPrimary, stop.onAccentPrimary, clamped),
        accentSecondary = lerpColor(start.accentSecondary, stop.accentSecondary, clamped),
        onAccentSecondary = lerpColor(start.onAccentSecondary, stop.onAccentSecondary, clamped),
        positive = lerpColor(start.positive, stop.positive, clamped),
        onPositive = lerpColor(start.onPositive, stop.onPositive, clamped),
        danger = lerpColor(start.danger, stop.danger, clamped),
        onDanger = lerpColor(start.onDanger, stop.onDanger, clamped),
        borderOnLight = lerpColor(start.borderOnLight, stop.borderOnLight, clamped),
        borderOnDark = lerpColor(start.borderOnDark, stop.borderOnDark, clamped),
        shadowColor = lerpColor(start.shadowColor, stop.shadowColor, clamped),
        halftoneOnAccent = lerpColor(start.halftoneOnAccent, stop.halftoneOnAccent, clamped),
        halftoneOnCanvas = lerpColor(start.halftoneOnCanvas, stop.halftoneOnCanvas, clamped),
        chartSeries = interpolatedSeries,
    )
}

/**
 * Opt-in helper to animate transitions between [PersonaColors] palettes.
 */
@Composable
public fun animatePersonaColorsAsState(
    targetColors: PersonaColors,
    animationSpec: AnimationSpec<Float> = tween(durationMillis = 280),
): State<PersonaColors> {
    val animatable = remember { Animatable(1f) }
    var fromColors by remember { mutableStateOf(targetColors) }
    var toColors by remember { mutableStateOf(targetColors) }
    val latestSpec by rememberUpdatedState(animationSpec)

    LaunchedEffect(targetColors) {
        if (targetColors != toColors) {
            fromColors = lerp(fromColors, toColors, animatable.value)
            toColors = targetColors
            animatable.snapTo(0f)
            animatable.animateTo(1f, animationSpec = latestSpec)
        }
    }

    return remember {
        derivedStateOf {
            lerp(fromColors, toColors, animatable.value)
        }
    }
}
