package be.kichi.personaui.components.list

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/**
 * Configuration for [Modifier.personaConnectingSpine], a pure-Compose KMP jagged ribbon linking
 * consecutive timeline, activity, or dialogue rows (inspired by `persona-im`).
 */
@Immutable
public data class PersonaSpineSpec(
    public val minWidth: Dp = 28.dp,
    public val maxWidth: Dp = 44.dp,
    public val maxHorizontalShift: Dp = 24.dp,
    public val anchorXFraction: Float = 0.16f,
    public val shadowOffsetX: Dp = 4.dp,
    public val shadowOffsetY: Dp = 6.dp,
)

/**
 * Draws a deterministic, alternating-shift jagged polygon spine behind an item connecting its
 * vertical midpoint down across [nextItemGap] to the next row.
 *
 * Read [progress] inside the draw phase so animating `0f -> 1f` triggers zero recompositions.
 */
public fun Modifier.personaConnectingSpine(
    index: Int,
    hasNext: Boolean,
    color: Color,
    shadowColor: Color = Color.Transparent,
    nextItemGap: Dp = 12.dp,
    spec: PersonaSpineSpec = PersonaSpineSpec(),
    seedKey: Any = index,
    progress: () -> Float = { 1f },
): Modifier {
    if (!hasNext) return this

    return drawWithCache {
        val quad = computeSpineQuad(
            widthPx = size.width,
            heightPx = size.height,
            gapPx = nextItemGap.toPx(),
            index = index,
            seedKey = seedKey,
            spec = spec,
            density = this,
        )
        val shadowOffsetXPx = spec.shadowOffsetX.toPx()
        val shadowOffsetYPx = spec.shadowOffsetY.toPx()
        val path = Path()

        onDrawBehind {
            val fraction = progress().coerceIn(0f, 1f)
            if (fraction <= 0f) return@onDrawBehind

            val currentBottomLeft = lerp(quad.topLeft, quad.bottomLeft, fraction)
            val currentBottomRight = lerp(quad.topRight, quad.bottomRight, fraction)

            path.rewind()
            path.moveTo(quad.topLeft.x, quad.topLeft.y)
            path.lineTo(quad.topRight.x, quad.topRight.y)
            path.lineTo(currentBottomRight.x, currentBottomRight.y)
            path.lineTo(currentBottomLeft.x, currentBottomLeft.y)
            path.close()

            if (shadowColor.alpha > 0f) {
                translate(left = shadowOffsetXPx, top = shadowOffsetYPx) {
                    drawPath(path = path, color = shadowColor)
                }
            }
            drawPath(path = path, color = color)
        }
    }
}

internal data class SpineQuad(
    val topLeft: Offset,
    val topRight: Offset,
    val bottomRight: Offset,
    val bottomLeft: Offset,
)

internal fun computeSpineQuad(
    widthPx: Float,
    heightPx: Float,
    gapPx: Float,
    index: Int,
    seedKey: Any,
    spec: PersonaSpineSpec,
    density: Density,
): SpineQuad = with(density) {
    val topRandom = Random(seedKey.hashCode())
    val bottomRandom = Random(seedKey.hashCode() * 31 + 17)

    val minW = spec.minWidth.toPx()
    val maxW = spec.maxWidth.toPx().coerceAtLeast(minW)
    val maxShift = spec.maxHorizontalShift.toPx()

    val topWidth = minW + topRandom.nextFloat() * (maxW - minW)
    val bottomWidth = minW + bottomRandom.nextFloat() * (maxW - minW)

    val baseCenterX = widthPx * spec.anchorXFraction.coerceIn(0.05f, 0.95f)
    val topDir = if (index % 2 == 0) 1f else -1f
    val bottomDir = -topDir

    val topShift = if (index == 0) 0f else (topRandom.nextFloat() * maxShift) * topDir
    val bottomShift = (bottomRandom.nextFloat() * maxShift) * bottomDir

    val topCenterX =
        (baseCenterX + topShift).coerceIn(topWidth / 2f, (widthPx - topWidth / 2f).coerceAtLeast(topWidth / 2f))
    val bottomCenterX =
        (baseCenterX + bottomShift).coerceIn(
            bottomWidth / 2f,
            (widthPx - bottomWidth / 2f).coerceAtLeast(bottomWidth / 2f),
        )

    val topY = heightPx * 0.5f
    val bottomY = heightPx + gapPx + (heightPx * 0.5f)

    SpineQuad(
        topLeft = Offset(topCenterX - topWidth / 2f, topY),
        topRight = Offset(topCenterX + topWidth / 2f, topY),
        bottomRight = Offset(bottomCenterX + bottomWidth / 2f, bottomY),
        bottomLeft = Offset(bottomCenterX - bottomWidth / 2f, bottomY),
    )
}
