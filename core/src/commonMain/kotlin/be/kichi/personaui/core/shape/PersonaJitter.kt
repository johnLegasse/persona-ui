package be.kichi.personaui.core.shape

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/**
 * Seeded, deterministic micro-variation helpers producing authentic hand-cut Persona imperfections
 * without breaking Compose Preview stability or screenshot golden tests.
 */
public object PersonaJitter {

    /**
     * Deterministically jitters the corner offsets of [base] using [seedKey] within
     * `[-maxJitterY, +maxJitterY]` and `[-maxJitterX, +maxJitterX]`, clamped at `>= 0.dp`.
     */
    public fun jitterCutout(
        base: CutoutSpec,
        seedKey: Any,
        maxJitterY: Dp = 2.dp,
        maxJitterX: Dp = 2.dp,
    ): CutoutSpec {
        val random = Random(seedKey.hashCode())
        fun jitter(value: Dp, maxDelta: Dp): Dp {
            if (maxDelta <= 0.dp) return value
            val delta = ((random.nextFloat() * 2f) - 1f) * maxDelta.value
            return (value.value + delta).coerceAtLeast(0f).dp
        }
        return base.copy(
            topStartOffsetY = jitter(base.topStartOffsetY, maxJitterY),
            topEndOffsetY = jitter(base.topEndOffsetY, maxJitterY),
            bottomStartOffsetY = jitter(base.bottomStartOffsetY, maxJitterY),
            bottomEndOffsetY = jitter(base.bottomEndOffsetY, maxJitterY),
            topStartOffsetX = jitter(base.topStartOffsetX, maxJitterX),
            topEndOffsetX = jitter(base.topEndOffsetX, maxJitterX),
            bottomStartOffsetX = jitter(base.bottomStartOffsetX, maxJitterX),
            bottomEndOffsetX = jitter(base.bottomEndOffsetX, maxJitterX),
        )
    }

    /**
     * Returns a deterministic angle in degrees within `[minDegrees, maxDegrees]` for [seedKey].
     */
    public fun angleDegrees(
        seedKey: Any,
        minDegrees: Float = -3f,
        maxDegrees: Float = 3f,
    ): Float {
        require(maxDegrees >= minDegrees) { "maxDegrees must be >= minDegrees" }
        val random = Random(seedKey.hashCode())
        return minDegrees + random.nextFloat() * (maxDegrees - minDegrees)
    }
}
