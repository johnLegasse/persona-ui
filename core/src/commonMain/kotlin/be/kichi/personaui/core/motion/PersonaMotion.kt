package be.kichi.personaui.core.motion

import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import kotlin.math.roundToInt

/**
 * Defensive [EaseOutBack] wrapper guarding against boundary fraction exceptions in Compose's
 * cubic bezier implementation.
 */
public val SafeEaseOutBack: Easing = Easing { fraction ->
    val clamped = fraction.coerceIn(0f, 1f)
    try {
        EaseOutBack.transform(clamped)
    } catch (_: IllegalArgumentException) {
        if (clamped <= 0f) 0f else 1f
    }
}

/**
 * Kinetic comic motion tokens for snappy Persona-style transitions, dual-axis pops, and chart reveals.
 *
 * Increase [durationScale] during development or previews to inspect choreographies in slow motion.
 */
@Immutable
public data class PersonaMotion(
    public val durationScale: Float = 1f,
    public val quickDurationMs: Int = 110,
    public val standardDurationMs: Int = 180,
    public val revealDurationMs: Int = 260,
    public val chartDrawDurationMs: Int = 450,
    public val snapDampingRatio: Float = 0.72f,
    public val snapStiffness: Float = Spring.StiffnessMediumLow,
) {
    public fun scaledDuration(baseDurationMs: Int): Int =
        (baseDurationMs * durationScale.coerceAtLeast(0f)).roundToInt().coerceAtLeast(0)

    public fun <T> snapSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = snapDampingRatio,
        stiffness = snapStiffness,
        visibilityThreshold = visibilityThreshold,
    )

    public fun <T> popTween(
        durationMs: Int = standardDurationMs,
        delayMillis: Int = 0,
    ): TweenSpec<T> = tween(
        durationMillis = scaledDuration(durationMs),
        delayMillis = scaledDuration(delayMillis),
        easing = SafeEaseOutBack,
    )

    public fun <T> fastTween(
        durationMs: Int = quickDurationMs,
        delayMillis: Int = 0,
    ): TweenSpec<T> = tween(
        durationMillis = scaledDuration(durationMs),
        delayMillis = scaledDuration(delayMillis),
        easing = FastOutSlowInEasing,
    )

    public companion object {
        public val Default: PersonaMotion = PersonaMotion()

        public val Reduced: PersonaMotion = PersonaMotion(
            durationScale = 0.5f,
            quickDurationMs = 60,
            standardDurationMs = 90,
            revealDurationMs = 110,
            chartDrawDurationMs = 120,
            snapDampingRatio = Spring.DampingRatioNoBouncy,
            snapStiffness = Spring.StiffnessHigh,
        )
    }
}
