package be.kichi.personaui.core.shape

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max

/**
 * Fixed-[Dp] corner inset specification defining a responsive slanted quadrilateral cutout.
 *
 * Unlike degree-based rotation, fixed-[Dp] edge offsets keep visual energy consistent across
 * compact phones (`360dp`) and wide tablet/desktop windows (`900dp+`) while enabling exact,
 * mathematically derived safe content padding.
 *
 * Every offset moves **inward** from the bounding box edge and is clamped to
 * `[0, dimension * maxOffsetFraction]` during outline construction so degenerate or small
 * containers never self-intersect.
 */
@Immutable
public data class CutoutSpec(
    public val topStartOffsetY: Dp = 0.dp,
    public val topEndOffsetY: Dp = 0.dp,
    public val bottomStartOffsetY: Dp = 0.dp,
    public val bottomEndOffsetY: Dp = 0.dp,
    public val topStartOffsetX: Dp = 0.dp,
    public val topEndOffsetX: Dp = 0.dp,
    public val bottomStartOffsetX: Dp = 0.dp,
    public val bottomEndOffsetX: Dp = 0.dp,
    public val maxOffsetFraction: Float = DefaultMaxOffsetFraction,
) {
    init {
        require(topStartOffsetY >= 0.dp) { "topStartOffsetY must be >= 0.dp" }
        require(topEndOffsetY >= 0.dp) { "topEndOffsetY must be >= 0.dp" }
        require(bottomStartOffsetY >= 0.dp) { "bottomStartOffsetY must be >= 0.dp" }
        require(bottomEndOffsetY >= 0.dp) { "bottomEndOffsetY must be >= 0.dp" }
        require(topStartOffsetX >= 0.dp) { "topStartOffsetX must be >= 0.dp" }
        require(topEndOffsetX >= 0.dp) { "topEndOffsetX must be >= 0.dp" }
        require(bottomStartOffsetX >= 0.dp) { "bottomStartOffsetX must be >= 0.dp" }
        require(bottomEndOffsetX >= 0.dp) { "bottomEndOffsetX must be >= 0.dp" }
        require(maxOffsetFraction in 0f..0.45f) { "maxOffsetFraction must be in 0f..0.45f" }
    }

    /**
     * Minimum inscribed rectangular padding that guarantees child content never clips against
     * any slanted edge of this cutout.
     */
    public fun safeContentInsets(): PaddingValues = PaddingValues(
        start = max(topStartOffsetX, bottomStartOffsetX),
        top = max(topStartOffsetY, topEndOffsetY),
        end = max(topEndOffsetX, bottomEndOffsetX),
        bottom = max(bottomStartOffsetY, bottomEndOffsetY),
    )

    /**
     * Computes the 4 clockwise polygon vertices `[topLeft, topRight, bottomRight, bottomLeft]`
     * in pixels, honoring [layoutDirection] mirroring and clamping offsets against [size].
     */
    public fun toPolygonVertices(
        size: Size,
        density: Density,
        layoutDirection: LayoutDirection,
        insetStart: Dp = 0.dp,
        insetTop: Dp = 0.dp,
        insetEnd: Dp = 0.dp,
        insetBottom: Dp = 0.dp,
    ): List<Offset> = with(density) {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val insetLeftPx = (if (isRtl) insetEnd else insetStart).toPx().coerceAtLeast(0f)
        val insetRightPx = (if (isRtl) insetStart else insetEnd).toPx().coerceAtLeast(0f)
        val insetTopPx = insetTop.toPx().coerceAtLeast(0f)
        val insetBottomPx = insetBottom.toPx().coerceAtLeast(0f)

        val innerWidth = (size.width - insetLeftPx - insetRightPx).coerceAtLeast(0f)
        val innerHeight = (size.height - insetTopPx - insetBottomPx).coerceAtLeast(0f)

        val maxX = innerWidth * maxOffsetFraction
        val maxY = innerHeight * maxOffsetFraction

        val tlOffsetX = (if (isRtl) topEndOffsetX else topStartOffsetX).toPx().coerceIn(0f, maxX)
        val trOffsetX = (if (isRtl) topStartOffsetX else topEndOffsetX).toPx().coerceIn(0f, maxX)
        val brOffsetX = (if (isRtl) bottomStartOffsetX else bottomEndOffsetX).toPx().coerceIn(0f, maxX)
        val blOffsetX = (if (isRtl) bottomEndOffsetX else bottomStartOffsetX).toPx().coerceIn(0f, maxX)

        val tlOffsetY = (if (isRtl) topEndOffsetY else topStartOffsetY).toPx().coerceIn(0f, maxY)
        val trOffsetY = (if (isRtl) topStartOffsetY else topEndOffsetY).toPx().coerceIn(0f, maxY)
        val brOffsetY = (if (isRtl) bottomStartOffsetY else bottomEndOffsetY).toPx().coerceIn(0f, maxY)
        val blOffsetY = (if (isRtl) bottomEndOffsetY else bottomStartOffsetY).toPx().coerceIn(0f, maxY)

        val left = insetLeftPx
        val top = insetTopPx
        val right = insetLeftPx + innerWidth
        val bottom = insetTopPx + innerHeight

        listOf(
            Offset(left + tlOffsetX, top + tlOffsetY),
            Offset(right - trOffsetX, top + trOffsetY),
            Offset(right - brOffsetX, bottom - brOffsetY),
            Offset(left + blOffsetX, bottom - blOffsetY),
        )
    }

    /**
     * Builds a closed [Path] from [toPolygonVertices].
     */
    public fun toPath(
        size: Size,
        density: Density,
        layoutDirection: LayoutDirection,
        insetStart: Dp = 0.dp,
        insetTop: Dp = 0.dp,
        insetEnd: Dp = 0.dp,
        insetBottom: Dp = 0.dp,
    ): Path {
        val vertices = toPolygonVertices(
            size = size,
            density = density,
            layoutDirection = layoutDirection,
            insetStart = insetStart,
            insetTop = insetTop,
            insetEnd = insetEnd,
            insetBottom = insetBottom,
        )
        return Path().apply {
            moveTo(vertices[0].x, vertices[0].y)
            lineTo(vertices[1].x, vertices[1].y)
            lineTo(vertices[2].x, vertices[2].y)
            lineTo(vertices[3].x, vertices[3].y)
            close()
        }
    }

    public companion object {
        public const val DefaultMaxOffsetFraction: Float = 0.35f
    }
}
