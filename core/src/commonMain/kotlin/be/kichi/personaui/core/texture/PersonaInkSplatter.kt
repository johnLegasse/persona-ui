package be.kichi.personaui.core.texture

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/** Placement zone bias for [personaInkSplatter]. */
@Immutable
public enum class PersonaSplatterZone {
    /** Concentrated clusters near top-start and bottom-end corners (classic P5R zine framing). */
    Corners,

    /** Scattered asymmetrically along the top edge. */
    TopEdge,

    /** Scattered asymmetrically along the bottom edge. */
    BottomEdge,
}

@Immutable
internal data class InkSplatterDot(
    val x: Float,
    val y: Float,
    val radius: Float,
    val isDiamondShard: Boolean,
)

/**
 * Pure deterministic splatter distribution helper for [personaInkSplatter].
 */
internal fun computeInkSplatterDots(
    width: Float,
    height: Float,
    count: Int,
    maxRadiusPx: Float,
    zone: PersonaSplatterZone,
    seed: Int,
): List<InkSplatterDot> {
    if (width <= 0f || height <= 0f || count <= 0 || maxRadiusPx <= 0f) return emptyList()
    val rng = Random(seed xor (zone.ordinal * 4999) xor count)
    val minR = (maxRadiusPx * 0.28f).coerceAtLeast(1f)

    return List(count) { idx ->
        val cluster = when (zone) {
            PersonaSplatterZone.Corners -> if (idx % 2 == 0) {
                Offset(
                    x = rng.nextFloat() * width * 0.26f,
                    y = rng.nextFloat() * height * 0.22f,
                )
            } else {
                Offset(
                    x = width * (0.74f + rng.nextFloat() * 0.26f),
                    y = height * (0.78f + rng.nextFloat() * 0.22f),
                )
            }

            PersonaSplatterZone.TopEdge -> Offset(
                x = rng.nextFloat() * width,
                y = rng.nextFloat() * height * 0.18f,
            )

            PersonaSplatterZone.BottomEdge -> Offset(
                x = rng.nextFloat() * width,
                y = height * (0.82f + rng.nextFloat() * 0.18f),
            )
        }
        InkSplatterDot(
            x = cluster.x.coerceIn(0f, width),
            y = cluster.y.coerceIn(0f, height),
            radius = minR + rng.nextFloat() * (maxRadiusPx - minR),
            isDiamondShard = idx % 3 == 0,
        )
    }
}

/**
 * Draws deterministic punk-zine ink-splatter dots and sharp micro-diamond flecks using
 * [drawWithCache] (zero per-frame allocations). Set [drawOnTop] to `true` when layering flecks
 * directly over a filled backdrop.
 */
public fun Modifier.personaInkSplatter(
    color: Color,
    seed: Int = 0,
    count: Int = 18,
    zone: PersonaSplatterZone = PersonaSplatterZone.Corners,
    maxRadius: Dp = 3.5.dp,
    drawOnTop: Boolean = false,
): Modifier = drawWithCache {
    val dots = computeInkSplatterDots(
        width = size.width,
        height = size.height,
        count = count,
        maxRadiusPx = maxRadius.toPx(),
        zone = zone,
        seed = seed,
    )
    val combinedShardsPath = Path()
    var hasShards = false
    val circleDots = ArrayList<InkSplatterDot>(dots.size)
    for (i in dots.indices) {
        val dot = dots[i]
        if (dot.isDiamondShard) {
            hasShards = true
            val rx = dot.radius * 1.45f
            val ry = dot.radius * 0.85f
            combinedShardsPath.moveTo(dot.x, dot.y - ry)
            combinedShardsPath.lineTo(dot.x + rx, dot.y)
            combinedShardsPath.lineTo(dot.x, dot.y + ry)
            combinedShardsPath.lineTo(dot.x - rx, dot.y)
            combinedShardsPath.close()
        } else {
            circleDots.add(dot)
        }
    }

    if (drawOnTop) {
        onDrawWithContent {
            drawContent()
            for (i in circleDots.indices) {
                val dot = circleDots[i]
                drawCircle(color = color, radius = dot.radius, center = Offset(dot.x, dot.y))
            }
            if (hasShards) {
                drawPath(path = combinedShardsPath, color = color)
            }
        }
    } else {
        onDrawBehind {
            for (i in circleDots.indices) {
                val dot = circleDots[i]
                drawCircle(color = color, radius = dot.radius, center = Offset(dot.x, dot.y))
            }
            if (hasShards) {
                drawPath(path = combinedShardsPath, color = color)
            }
        }
    }
}
